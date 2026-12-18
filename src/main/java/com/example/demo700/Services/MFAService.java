package com.example.demo700.Services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class MFAService {

	private static final Duration OTP_TTL = Duration.ofMinutes(5);
	private static final int MAX_ATTEMPTS = 5;
	private final StringRedisTemplate redis;
	private final SecureRandom secureRandom = new SecureRandom();

	public MFAService(StringRedisTemplate redis) {
		super();
		this.redis = redis;
	}

	public record IssuedChallenge(String challengeId, String otp) {
	}

	public IssuedChallenge createChallenge(String userId, String channel) {

		String challengeId = UUID.randomUUID().toString();
		String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
		String key = key(challengeId);

		String payload = userId + "|" + channel + "|" + sha256(otp) + "|0";

		redis.opsForValue().set(key, payload, OTP_TTL);

		return new IssuedChallenge(challengeId, otp);

	}

	public String verifyAndConsumes(String challengeId, String submittedOTP) {

		String key = key(challengeId);

		String payload = redis.opsForValue().get(key);

		if (payload == null) {
			throw new IllegalArgumentException("Invalid or expired 2FA challenge");
		}

		String[] parts = payload.split("\\|", 4);
		String userId = parts[0];
		String channel = parts[1];
		String expectedHash = parts[2];
		int attempts = Integer.parseInt(parts[3]);

		if (attempts >= MAX_ATTEMPTS) {
			redis.delete(key);
			throw new IllegalStateException("Too many failed 2FA attempts");
		}

		boolean matches = MessageDigest.isEqual(expectedHash.getBytes(StandardCharsets.UTF_8),
				sha256(submittedOTP).getBytes(StandardCharsets.UTF_8));

		if (!matches) {

			Long remainingSeconds = redis.getExpire(key);

			Duration ttl = (remainingSeconds != null && remainingSeconds > 0) ? Duration.ofSeconds(remainingSeconds)
					: OTP_TTL;
			String updated = userId + "|" + channel + "|" + expectedHash + "|" + (attempts + 1);
			redis.opsForValue().set(key, updated, ttl);
			throw new IllegalArgumentException("Invalid verification code");

		}

		redis.delete(key);

		return userId;

	}

	private String key(String key) {

		return "2fa:challenge:" + key;

	}

	private String sha256(String value) {

		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte hash[] = digest.digest(value.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			throw new IllegalStateException("Hashing failed", e);
		}

	}

}
