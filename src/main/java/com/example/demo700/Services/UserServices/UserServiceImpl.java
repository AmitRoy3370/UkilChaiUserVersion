package com.example.demo700.Services.UserServices;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.DTOFiles.JwtResponse;
import com.example.demo700.DTOFiles.LoginRequest;
import com.example.demo700.Model.AdminModels.CenterAdmin;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Model.UserModels.UserContactInfo;
import com.example.demo700.Repositories.AdminRepositories.CenterAdminRepository;
import com.example.demo700.Repositories.UserRepositories.UserContactInfoRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Security.JwtUtil;
import com.example.demo700.Services.MFAService;
import com.example.demo700.Services.UserServices.OtpDeliveryService;
import com.example.demo700.Services.RedisService;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	UserRepository userRepository;

	@Autowired
	private UserContactInfoRepository contactRepository;

	@Autowired
	private CenterAdminRepository centerAdminRepository;

	@Autowired
	private JwtUtil jwtUtil;

	private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@Autowired
	private Cleaner userCleaner;

	@Autowired
	private ImageService imageService;

	@Autowired
	private MFAService mfaService;

	@Autowired
	private OtpDeliveryService otpDelivery;

	@Autowired
	private RedisService redisService;

	private static final String cacheValue = "User";

	public record DeviceInfo(String channel, String os, String client, String ip) {}

	private DeviceInfo detectDevice(String userAgent, String secChPlatform, String ip) {
	    String ua = userAgent == null ? "" : userAgent.toLowerCase();

	    String os = "UNKNOWN";
	    if (secChPlatform != null && !secChPlatform.isBlank()) {
	        os = secChPlatform.replace("\"", "").trim();
	    } else if (ua.contains("android")) {
	        os = "Android";
	    } else if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ios")) {
	        os = "iOS";
	    } else if (ua.contains("windows")) {
	        os = "Windows";
	    } else if (ua.contains("mac os") || ua.contains("macintosh")) {
	        os = "macOS";
	    } else if (ua.contains("linux")) {
	        os = "Linux";
	    }

	    String channel;
	    if (ua.contains("dart") || ua.contains("flutter") || ua.contains("okhttp") || ua.contains("android") || ua.contains("iphone")) {
	        channel = "MOBILE";
	    } else {
	        channel = "WEB";
	    }

	    return new DeviceInfo(channel, os, userAgent == null ? "unknown" : userAgent, ip);
	}

	// ============================================================
	// 2FA helper: pick channel, create challenge, SEND OTP, fill response
	// ============================================================
	private void issueAndDeliverOtp(User user,
	                                String preferredEmail,
	                                String preferredPhone,
	                                JwtResponse response) {

	    String email = preferredEmail;
	    String phone = preferredPhone;

	    // If login was by username (no email/phone passed), look up contact info by userId
	    if ((email == null || email.isBlank()) && (phone == null || phone.isBlank())) {
	        try {
	            UserContactInfo info = contactRepository.findByUserId(user.getId());
	            if (info != null) {
	                email = info.getEmail();
	                phone = info.getPhone();
	            }
	        } catch (Exception e) {
	            System.out.println("Contact lookup failed: " + e.getMessage());
	        }
	    }

	    String channel;
	    String target;
	    String destination;

	    if (email != null && !email.isBlank()) {
	        destination = email;
	        channel = "EMAIL";
	        target = maskEmail(email);
	    } else if (phone != null && !phone.isBlank()) {
	        destination = phone;
	        channel = "SMS";
	        target = maskPhone(phone);
	    } else {
	        // No email AND no phone → skip 2FA
	        response.setMfaRequired(false);
	        response.setChallengeId(null);
	        response.setChannel(null);
	        response.setTarget(null);
	        response.setOtp(null);
	        return;
	    }

	    // Create challenge in Redis
	    MFAService.IssuedChallenge ch = mfaService.createChallenge(user.getId(), channel + ":" + destination);

	    // Send the OTP via Email or SMS — include challengeId
	    boolean sent;
	    if ("EMAIL".equals(channel)) {
	        sent = otpDelivery.sendEmail(destination, ch.challengeId(), ch.otp());
	    } else {

	        return;

	        //sent = otpDelivery.sendSms(destination, ch.challengeId(), ch.otp());
	    }

	    if (!sent) {
	        throw new IllegalStateException("Could not deliver 2FA code via " + channel);
	    }

	    // Do NOT expose plain OTP in the response
	    response.setMfaRequired(true);
	    response.setChallengeId(ch.challengeId());
	    response.setChannel(channel);
	    response.setTarget(target);
	    response.setOtp(null);
	}

	private String maskEmail(String e) {
	    int at = e.indexOf('@');
	    if (at <= 1) return "***" + (at >= 0 ? e.substring(at) : "");
	    return e.charAt(0) + "***" + e.substring(at);
	}

	private String maskPhone(String p) {
	    if (p.length() <= 4) return "****";
	    return "****" + p.substring(p.length() - 4);
	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public JwtResponse addUser(User user, MultipartFile file, String userAgent, String clientHintPlatform, String clientIp) {

		if (user == null) {
			throw new NullPointerException("False request...");
		}

		if (user.getName().isEmpty() || user.getPassword().isEmpty()) {
			throw new NullPointerException("Have to put all the data perfectly at here...");
		}

		try {
			User _user = userRepository.findByNameIgnoreCase(user.getName().trim());
			if (_user != null) {
				throw new ArithmeticException();
			}
		} catch (ArithmeticException e) {
			throw new ArithmeticException("This username is already exist at here...");
		} catch (Exception e) {
		}

		try {
			if (file == null || file.isEmpty()) {
				throw new Exception();
			}
			String contentType = file.getContentType();
			if (contentType != null && contentType.startsWith("image/")) {
				String hexCode = imageService.upload(file);
				if (hexCode != null) {
					user.setProfileImageId(hexCode);
				}
			}
		} catch (Exception e) {
		}

		System.out.println("before encrypted :- " + user.getPassword());
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		System.out.println("after encrypted :- " + user.getPassword());
		user.setName(user.getName().trim());

		user = userRepository.save(user);
		if (user == null) {
			return null;
		}

		String token = jwtUtil.generateToken(user.getName());
		JwtResponse response = new JwtResponse(token, user.getId());

		// Send 2FA OTP via email/phone (looks up contact info by userId)
		issueAndDeliverOtp(user, null, null, response);

		return response;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<User> seeAllUsers() {
		List<User> list = userRepository.findAll();
		if (list.isEmpty()) {
			throw new NoSuchElementException("No such user exist at here...");
		}
		return list;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByFullName_' + #fullNamePartial")
	public List<User> findByFullNamePartial(String fullNamePartial) {
		if (fullNamePartial == null) {
			throw new NullPointerException("False request...");
		}
		try {
			List<User> list = userRepository.findByFullNameContainingIgnoreCase(fullNamePartial);
			if (list == null || list.isEmpty()) {
				throw new NoSuchElementException();
			}
			return list;
		} catch (Exception e) {
			throw new NoSuchElementException(e.getMessage());
		}
	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public User updateUser(User user, String userId, MultipartFile file) {

		if (user == null || userId == null) {
			throw new NullPointerException("False request...");
		}

		if (user.getName().isEmpty() || user.getPassword().isEmpty()) {
			throw new NullPointerException("Have to put all the data perfectly at here...");
		}

		user.setName(user.getName().trim());

		try {
			User _user = userRepository.findById(userId).get();
			if (_user == null) {
				throw new Exception();
			}
		} catch (Exception e) {
			throw new NoSuchElementException("There is no such user exist at here...");
		}

		try {
			User _user = userRepository.findByNameIgnoreCase(user.getName().trim());
			if (_user != null) {
				if (!_user.getId().equals(userId)) {
					throw new ArithmeticException();
				}
			}
		} catch (ArithmeticException e) {
			throw new ArithmeticException("You can only update yourself....");
		} catch (Exception e) {
		}

		try {
			if (file != null && !file.isEmpty()) {
				System.out.println("files find at here....");
				String contentType = file.getContentType();
				if (contentType == null || !contentType.startsWith("image/")) {
					throw new IllegalArgumentException("Only image files are allowed");
				}
				System.out.println("This is a valid image....");
				if (user.getProfileImageId() != null) {
					System.out.println("Updating profile image.....");
					String newImageId = imageService.update(user.getProfileImageId(), file);
					user.setProfileImageId(newImageId);
				} else {
					System.out.println("Uploading profile image....");
					String newImageId = imageService.upload(file);
					user.setProfileImageId(newImageId);
				}
			}
		} catch (Exception e) {
			System.out.println("error message :- " + e.getMessage());
		}

		user.setId(userId);
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		user = userRepository.save(user);

		return user;
	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public boolean deleteUser(String userId, String tryingToDelete) {

		if (userId == null || tryingToDelete == null) {
			throw new NullPointerException("False request...");
		}

		try {
			CenterAdmin centerAdmin = centerAdminRepository.findByUserId(tryingToDelete);
			if (centerAdmin != null) {
				long count = userRepository.count();
				userCleaner.removeUser(userId);
				return count != userRepository.count();
			}
		} catch (Exception e) {
		}

		if (!userId.equals(tryingToDelete)) {
			throw new ArithmeticException("You can only delete yourself....");
		}

		long count = userRepository.count();
		userCleaner.removeUser(userId);

		if (count != userRepository.count()) {
			redisService.clearAllCaches();
		}

		return count != userRepository.count();
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByName_' + #name")
	public User findByName(String name) {
		if (name == null) {
			throw new NullPointerException("False request...");
		}
		try {
			User user = userRepository.findByNameIgnoreCase(name.trim());
			if (user == null) {
				throw new Exception();
			}
			return user;
		} catch (Exception e) {
			throw new NoSuchElementException("No user with this name exist at here...");
		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByProfileImageId_' + #profileImageId")
	public List<User> findByProfileImageId(String profileImageId) {
		if (profileImageId == null) {
			throw new NullPointerException("False request...");
		}
		try {
			List<User> list = userRepository.findByProfileImageId(profileImageId);
			if (list.isEmpty()) {
				throw new Exception();
			}
			return list;
		} catch (Exception e) {
			throw new NoSuchElementException("No such user At here..");
		}
	}

	@Override
	public JwtResponse LogIn(LoginRequest loginRequest, String userAgent, String clientHintPlatform, String clientIp) {

		if (loginRequest == null || loginRequest.getUserName() == null || loginRequest.getPassword() == null) {
			throw new NullPointerException("False request...");
		}

		String userName = loginRequest.getUserName();
		String password = loginRequest.getPassword();

		try {
			User user = userRepository.findByNameIgnoreCase(userName.trim());
			if (user == null) {
				throw new Exception();
			}

			System.out.println("existing user password :- " + user.getPassword() + " password :- "
					+ passwordEncoder.encode(password));

			if (!passwordEncoder.matches(password, user.getPassword())) {
				System.out.println("Exception thrown from here...");
				throw new RuntimeException("Invalid credentials");
			}

			String token = jwtUtil.generateToken(user.getName());
			JwtResponse response = new JwtResponse(token, user.getId());

			// Send 2FA OTP via email/phone (looks up contact info by userId)
			issueAndDeliverOtp(user, null, null, response);

			return response;

		} catch (Exception e) {
			throw new NoSuchElementException(e.getMessage());
		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUserId_' + #userId")
	public User searchUser(String userId) {
		if (userId == null) {
			throw new NullPointerException("False request...");
		}
		try {
			User user = userRepository.findById(userId).get();
			if (user == null) {
				throw new Exception();
			}
			return user;
		} catch (Exception e) {
			throw new NoSuchElementException("No such user exist at here...");
		}
	}

	@Override
	public JwtResponse logInWithEmail(String password, String email, String userAgent, String clientHintPlatform,
			String clientIp) {

		if (password == null || email == null) {
			throw new NullPointerException("False request...");
		}

		String userId = null;

		try {
			UserContactInfo contactInfo = contactRepository.findByEmail(email);
			if (contactInfo == null) {
				throw new Exception();
			}
			userId = contactInfo.getUserId();
		} catch (Exception e) {
			throw new NoSuchElementException("No such user with that email found at here...");
		}

		User user = null;

		try {
			user = userRepository.findById(userId).get();
			if (user == null) {
				throw new Exception();
			}
		} catch (Exception e) {
			throw new NoSuchElementException("No such user find at here...");
		}

		try {
			if (!passwordEncoder.matches(password, user.getPassword())) {
				System.out.println("Exception thrown from here...");
				throw new RuntimeException("Invalid credentials");
			}
		} catch (Exception e) {
			throw new NoSuchElementException(e.getMessage());
		}

		String token = jwtUtil.generateToken(user.getName());
		JwtResponse response = new JwtResponse(token, user.getId());

		// Send 2FA OTP to the email the user logged in with
		issueAndDeliverOtp(user, email, null, response);

		return response;
	}

	@Override
	public JwtResponse longInWithPhone(String password, String phone, String userAgent, String clientHintPlatform,
			String clientIp) {

		if (password == null || phone == null) {
			throw new NullPointerException("False request...");
		}

		String userId = null;

		try {
			UserContactInfo contactInfo = contactRepository.findByPhone(phone);
			if (contactInfo == null) {
				throw new Exception();
			}
			userId = contactInfo.getUserId();
		} catch (Exception e) {
			throw new NoSuchElementException("No such user with that email found at here...");
		}

		User user = null;

		try {
			user = userRepository.findById(userId).get();
			if (user == null) {
				throw new Exception();
			}
		} catch (Exception e) {
			throw new NoSuchElementException("No such user find at here...");
		}

		try {
			if (!passwordEncoder.matches(password, user.getPassword())) {
				System.out.println("Exception thrown from here...");
				throw new RuntimeException("Invalid credentials");
			}
		} catch (Exception e) {
			throw new NoSuchElementException(e.getMessage());
		}

		String token = jwtUtil.generateToken(user.getName());
		JwtResponse response = new JwtResponse(token, user.getId());

		// Send 2FA OTP to the phone the user logged in with
		//issueAndDeliverOtp(user, null, phone, response);

		return response;
	}
}
