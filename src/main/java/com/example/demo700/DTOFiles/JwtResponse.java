package com.example.demo700.DTOFiles;

import java.io.Serializable;

import lombok.Data;

@Data
public class JwtResponse implements Serializable {

	private static final long serialVersionUID = 10L;

	private String token;
	private String type = "Bearer";
	private String userId;
	private String challengeId;
	private String otp;

	// New 2FA fields
	private Boolean mfaRequired;
	private String channel;
	private String target;

	public JwtResponse(String token, String userId) {
		super();
		this.token = token;
		this.userId = userId;
	}

	public JwtResponse() {
		super();
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getChallengeId() {
		return challengeId;
	}

	public void setChallengeId(String challengeId) {
		this.challengeId = challengeId;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public Boolean getMfaRequired() {
		return mfaRequired;
	}

	public void setMfaRequired(Boolean mfaRequired) {
		this.mfaRequired = mfaRequired;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getTarget() {
		return target;
	}

	public void setTarget(String target) {
		this.target = target;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}
}
