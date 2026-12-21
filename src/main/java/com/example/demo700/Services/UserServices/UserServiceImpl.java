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

		DeviceInfo device = detectDevice(userAgent, clientHintPlatform, clientIp);

		MFAService.IssuedChallenge challenege = mfaService.createChallenge(user.getId(), device.channel());

		response.setChallengeId(challenege.challengeId());
		response.setOtp(challenege.otp());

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

			// ===== IMAGE UPDATE LOGIC =====
			if (file != null && !file.isEmpty()) {

				System.out.println("files find at here....");

				String contentType = file.getContentType();

				if (contentType == null || !contentType.startsWith("image/")) {
					throw new IllegalArgumentException("Only image files are allowed");
				}

				System.out.println("This is a valid image....");

				// user already has an image → update
				if (user.getProfileImageId() != null) {

					System.out.println("Updating profile image.....");

					String newImageId = imageService.update(user.getProfileImageId(), file);
					user.setProfileImageId(newImageId);

				}
				// user has no image → upload
				else {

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

			DeviceInfo device = detectDevice(userAgent, clientHintPlatform, clientIp);
			MFAService.IssuedChallenge challenge = mfaService.createChallenge(user.getId(), device.channel());

			response.setChallengeId(challenge.challengeId());
			response.setOtp(challenge.otp());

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

		DeviceInfo device = detectDevice(userAgent, clientHintPlatform, clientIp);
		MFAService.IssuedChallenge challenge = mfaService.createChallenge(user.getId(), device.channel());

		response.setChallengeId(challenge.challengeId());
		response.setOtp(challenge.otp());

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

		DeviceInfo device = detectDevice(userAgent, clientHintPlatform, clientIp);
		MFAService.IssuedChallenge challenge = mfaService.createChallenge(user.getId(), device.channel());

		response.setChallengeId(challenge.challengeId());
		response.setOtp(challenge.otp());

		return response;
	}

}
