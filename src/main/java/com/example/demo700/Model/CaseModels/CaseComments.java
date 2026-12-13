package com.example.demo700.Model.CaseModels;

import java.io.Serializable;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "CaseComments")
public class CaseComments implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 347570L;

	@Id
	private String id;

	@Indexed
	private String caseId;

	@Indexed
	private String comment;

	@Indexed
	private String userId;

	@Indexed
	private Instant sendingTime = Instant.now();

	public CaseComments(String caseId, String comment, String userId, Instant sendingTime) {
		super();
		this.caseId = caseId;
		this.comment = comment;
		this.userId = userId;
		this.sendingTime = sendingTime;
	}

	public CaseComments() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public Instant getSendingTime() {
		return sendingTime;
	}

	public void setSendingTime(Instant sendingTime) {
		this.sendingTime = sendingTime;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	@Override
	public String toString() {
		return "CaseComments [id=" + id + ", caseId=" + caseId + ", comment=" + comment + ", userId=" + userId
				+ ", sendingTime=" + sendingTime + "]";
	}

}
