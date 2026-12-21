package com.example.demo700.Controllers.UserControllers;

import org.springframework.http.MediaType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.util.HashMap;

import com.example.demo700.DTOFiles.JwtResponse;
import com.example.demo700.DTOFiles.LoginRequest;
import com.example.demo700.Model.UserModels.User;
import com.example.demo700.Services.UserServices.UserService;
import com.example.demo700.Services.MFAService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class UserAuthenticationController {

	@Autowired
	private UserService userService;

	@Autowired
	private MFAService mfaService;

	@PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> addUser(@RequestPart("name") String name, @RequestPart("password") String password,
			@RequestPart("profileImageId") String profileImageId,
			@RequestPart(value = "file", required = false) MultipartFile file,
			@RequestPart(value = "FullName", required = false) String fullName, HttpServletRequest request) {

		String userAgent = request.getHeader("User-Agent");
		String clientHintPlatform = request.getHeader("Sec-CH-UA-Platform"); // e.g., "\"Android\"", "\"Windows\""
		String clientIp = extractClientIp(request);

		try {

			User user = null;

			if (fullName != null) {

				user = new User(name, fullName, password, profileImageId);

			} else {

				user = new User(name, password, profileImageId);

			}

			JwtResponse jwtResponse = userService.addUser(user, file, userAgent, clientHintPlatform, clientIp);

			if (jwtResponse == null) {
				return ResponseEntity.status(500).body("User could not be added.");
			}

			return ResponseEntity.status(201).body(jwtResponse);

		} catch (Exception e) {
			return ResponseEntity.status(400).body(e.getMessage());
		}
	}

	@PostMapping("/login")
	public ResponseEntity<?> logIn(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {

		try {

			String userAgent = request.getHeader("User-Agent");
			String clientHintPlatform = request.getHeader("Sec-CH-UA-Platform"); // e.g., "\"Android\"", "\"Windows\""
			String clientIp = extractClientIp(request);

			JwtResponse jwtResponse = userService.LogIn(loginRequest, userAgent, clientHintPlatform, clientIp);

			if (jwtResponse == null) {

				return ResponseEntity.status(500).body("failed to log in...");

			}

			return ResponseEntity.status(200).body(jwtResponse);

		} catch (Exception e) {

			return ResponseEntity.status(400).body(e.getMessage());

		}

	}

	private String extractClientIp(HttpServletRequest request) {
		// If behind Cloudflare/Nginx, prefer CF-Connecting-IP or X-Forwarded-For
		// (validated at proxy)
		String cfIp = request.getHeader("CF-Connecting-IP");
		if (cfIp != null && !cfIp.isBlank()) {
			return cfIp.trim();
		}
		String xff = request.getHeader("X-Forwarded-For");
		if (xff != null && !xff.isBlank()) {
			return xff.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

	@PostMapping("/login/email")
	public ResponseEntity<?> logInWithEmail(@RequestParam String password, @RequestParam String email,
			HttpServletRequest request) {

		try {

			String userAgent = request.getHeader("User-Agent");
			String clientHintPlatform = request.getHeader("Sec-CH-UA-Platform"); // e.g., "\"Android\"", "\"Windows\""
			String clientIp = extractClientIp(request);

			JwtResponse jwtResponse = userService.logInWithEmail(password, email, userAgent, clientHintPlatform,
					clientIp);

			if (jwtResponse == null) {

				return ResponseEntity.status(500).body("failed to log in...");

			}

			return ResponseEntity.status(200).body(jwtResponse);

		} catch (Exception e) {

			return ResponseEntity.status(400).body(e.getMessage());

		}

	}

	@PostMapping("/login/phone")
	public ResponseEntity<?> logInWithPhone(@RequestParam String password, @RequestParam String phone,
			HttpServletRequest request) {

		try {

			String userAgent = request.getHeader("User-Agent");
			String clientHintPlatform = request.getHeader("Sec-CH-UA-Platform"); // e.g., "\"Android\"", "\"Windows\""
			String clientIp = extractClientIp(request);

			JwtResponse jwtResponse = userService.longInWithPhone(password, phone, userAgent, clientHintPlatform,
					clientIp);

			if (jwtResponse == null) {

				return ResponseEntity.status(500).body("failed to log in...");

			}

			return ResponseEntity.status(200).body(jwtResponse);

		} catch (Exception e) {

			return ResponseEntity.status(400).body(e.getMessage());

		}

	}

	// UserAuthenticationController.java
@PostMapping("/2fa/verify")
public ResponseEntity<?> verify2FA(@RequestBody Map<String, String> body) {
    String challengeId = body.get("challengeId");
    String otp = body.get("otp");
    if (challengeId == null || challengeId.isBlank() || otp == null || otp.isBlank()) {
        return ResponseEntity.badRequest().body("challengeId and otp are required");
    }
    try {
        String userId = mfaService.verifyAndConsumes(challengeId, otp.trim());
        return ResponseEntity.ok(Map.of("userId", userId));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());   // wrong code / expired
    } catch (IllegalStateException e) {
        return ResponseEntity.status(429).body(e.getMessage());    // >5 attempts
    }
}

}
