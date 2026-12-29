package com.example.demo700.Services.UserServices;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.example.demo700.DTOFiles.JwtResponse;
import com.example.demo700.CyclicCleaner.Cleaner;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Model.UserModels.UserContactInfo;
import com.example.demo700.Repositories.UserRepositories.UserContactInfoRepository;
import com.example.demo700.Repositories.UserRepositories.UserRepository;
import com.example.demo700.Validators.EmailValidator;
import com.example.demo700.Validators.PhoneValidator;
import com.example.demo700.Services.MFAService;
import com.example.demo700.Services.UserServices.OtpDeliveryService;
import com.example.demo700.Security.JwtUtil;

@Service
public class UserContactInfoServiceImpl implements UserContactInfoService {

	@Autowired
	private UserContactInfoRepository userContactInfoRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private Cleaner cleaner;

	private PhoneValidator phoneValidator;

	private EmailValidator emailValidator;

	@Autowired
	private MFAService mfaService;

	@Autowired
	private OtpDeliveryService otpDelivery;

	@Autowired
	private JwtUtil jwtUtil;

	private static final String cacheValue = "UserContactInfo";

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
	            UserContactInfo info = userContactInfoRepository.findByUserId(user.getId());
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
	public UserContactInfo addUserContactInfo(UserContactInfo userContactInfo, String userId) {

		if (userContactInfo == null || userId == null || userContactInfo.getUserId() == null) {

			throw new NullPointerException("False request...");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!userContactInfo.getUserId().equals(user.getId())) {

				throw new ArithmeticException("Only you can add your contact information, not the others....");

			}

		} catch (ArithmeticException e) {

			throw new NullPointerException(e.getMessage());

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		if (userContactInfo.getEmail() == null && userContactInfo.getPhone() == null) {

			throw new NullPointerException(
					"Have to put all the data perfectly at here to take registration in contact info section...");

		}

		if (userContactInfo.getPhone() != null) {

			phoneValidator = new PhoneValidator(userContactInfo.getPhone());

			if (!phoneValidator.isValid()) {

				throw new ArithmeticException("Phone number is not valid...");

			}

		}

		if (userContactInfo.getEmail() != null) {

			emailValidator = new EmailValidator();

			if (!emailValidator.isValidEmail(userContactInfo.getEmail())) {

				throw new ArithmeticException("Email adress is not valid...");

			}

		}

		try {

			if (userContactInfo.getEmail() != null) {

				UserContactInfo _userContactInfo = userContactInfoRepository.findByEmail(userContactInfo.getEmail());

				if (_userContactInfo != null) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Email adress already exist at here...");

		} catch (Exception e) {

		}

		try {

			if (userContactInfo.getPhone() != null) {

				UserContactInfo _userContactInfo = userContactInfoRepository.findByPhone(userContactInfo.getPhone());

				if (_userContactInfo != null) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Phone adress already exist at here...");

		} catch (Exception e) {

		}

		try {

			User user1 = userRepository.findById(userId).get();

			if (user1 == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such exist at here...");

		}

		try {

			UserContactInfo _userContactInfo = userContactInfoRepository.findByUserId(userContactInfo.getUserId());

			if (_userContactInfo != null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("This user is already add in the contact info");

		}

		userContactInfo = userContactInfoRepository.save(userContactInfo);

		String token = jwtUtil.generateToken(user.getName());
		JwtResponse response = new JwtResponse(token, user.getId());

		// Send 2FA OTP via email/phone (looks up contact info by userId)
		issueAndDeliverOtp(user, null, null, response);

		return userContactInfo;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<UserContactInfo> seeAllUserContactInfo() {

		List<UserContactInfo> list = userContactInfoRepository.findAll();

		if (list.isEmpty()) {

			throw new NoSuchElementException("No such user contact info exist at here...");

		}

		return list;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByEmail_' + #email")
	public UserContactInfo searchByEmail(String email) {

		if (email == null) {

			throw new NullPointerException("False request...");

		}

		UserContactInfo userContactInfo = userContactInfoRepository.findByEmail(email);

		if (userContactInfo == null) {

			throw new NoSuchElementException("No such user exiat at here...");

		}

		return userContactInfo;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByPhone_' + #phone")
	public UserContactInfo searchByPhone(String phone) {

		if (phone == null) {

			throw new NullPointerException("False request...");

		}

		System.out.println("searching phone :- " + phone);

		UserContactInfo userContactInfo = userContactInfoRepository.findByPhone(phone);

		if (userContactInfo == null) {

			throw new NoSuchElementException("No such user exiat at here...");

		}

		return userContactInfo;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByUserId_' + #userId")
	public UserContactInfo searchByUserId(String userId) {

		if (userId == null) {

			throw new NullPointerException("False request...");

		}

		UserContactInfo userContactInfo = userContactInfoRepository.findByUserId(userId);

		if (userContactInfo == null) {

			throw new NoSuchElementException("No such user exiat at here...");

		}

		return userContactInfo;
	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public UserContactInfo updateUserContactInfo(String userContactInfoId, String userId,
			UserContactInfo userContactInfo) {

		if (userContactInfo == null || userId == null || userContactInfo.getUserId() == null) {

			throw new NullPointerException("False request...");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

			if (!userContactInfo.getUserId().equals(user.getId())) {

				throw new ArithmeticException("Only you can add your contact information, not the others....");

			}

		} catch (ArithmeticException e) {

			throw new NullPointerException(e.getMessage());

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		if (userContactInfo.getEmail() == null && userContactInfo.getPhone() == null) {

			throw new NullPointerException("Have to put all the data perfectly at here...");

		}

		try {

			UserContactInfo _userContactInfo = userContactInfoRepository.findById(userContactInfoId).get();

			if (_userContactInfo == null) {

				throw new Exception();

			}

			if (!_userContactInfo.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user conatct info exiat at here...");

		}

		if (userContactInfo.getPhone() != null) {

			phoneValidator = new PhoneValidator(userContactInfo.getPhone());

			if (!phoneValidator.isValid()) {

				throw new ArithmeticException("Phone number is not valid...");

			}

		}

		if (userContactInfo.getEmail() != null) {

			emailValidator = new EmailValidator();

			if (!emailValidator.isValidEmail(userContactInfo.getEmail())) {

				throw new ArithmeticException("Email adress is not valid...");

			}

		}

		try {

			if (userContactInfo.getEmail() != null) {

				UserContactInfo _userContactInfo = userContactInfoRepository.findByEmail(userContactInfo.getEmail());

				if (_userContactInfo != null) {

					if (!_userContactInfo.getId().equals(userContactInfoId)) {

						throw new ArithmeticException();

					}

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You can only update yourself......");

		} catch (Exception e) {

		}

		try {

			if (userContactInfo.getPhone() != null) {

				UserContactInfo _userContactInfo = userContactInfoRepository.findByPhone(userContactInfo.getPhone());

				if (_userContactInfo != null) {

					System.out.println(_userContactInfo.toString());

					if (!_userContactInfo.getId().equals(userContactInfoId)) {

						throw new ArithmeticException();

					}

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("You can only update yourself.....");

		} catch (Exception e) {

		}

		try {

			User user1 = userRepository.findById(userId).get();

			if (user1 == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such exist at here...");

		}

		try {

			UserContactInfo _userContactInfo = userContactInfoRepository.findByUserId(userId);

			if (_userContactInfo == null) {

				throw new Exception();

			}

			if (!_userContactInfo.getId().equals(userContactInfoId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("You can only update yourself...");

		}

		userContactInfo.setId(userContactInfoId);

		userContactInfo = userContactInfoRepository.save(userContactInfo);

		String token = jwtUtil.generateToken(user.getName());
		JwtResponse response = new JwtResponse(token, user.getId());

		// Send 2FA OTP via email/phone (looks up contact info by userId)
		issueAndDeliverOtp(user, null, null, response);

		return userContactInfo;

	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public boolean deleteUserContactInfo(String userContactInfoId, String userId) {

		if (userContactInfoId == null || userId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			UserContactInfo userContactInfo = userContactInfoRepository.findById(userContactInfoId).get();

			if (userContactInfo == null) {

				throw new Exception();

			}

			if (!userContactInfo.getUserId().equals(userId)) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("In valid credintial...");

		}

		long count = userContactInfoRepository.count();

		cleaner.removeUserContactInfo(userContactInfoId);

		return count != userContactInfoRepository.count();
	}

}
