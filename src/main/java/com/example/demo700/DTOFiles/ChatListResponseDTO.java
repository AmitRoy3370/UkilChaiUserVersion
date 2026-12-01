package com.example.demo700.DTOFiles;

import java.io.Serializable;
import java.time.Instant;

public class ChatListResponseDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 247671L;

	private String id;
	private String title;
	private String otherUserIdOrGroupId;

	private String lastMessage;
	private Instant timeStamp;
	private String type;
	private boolean read;

	public ChatListResponseDTO(String id, String title, String lastMessage, Instant timeStamp, String type,
			boolean read) {
		super();
		this.id = id;
		this.title = title;
		this.lastMessage = lastMessage;
		this.timeStamp = timeStamp;
		this.type = type;
		this.read = read;
	}

	public ChatListResponseDTO() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getLastMessage() {
		return lastMessage;
	}

	public void setLastMessage(String lastMessage) {
		this.lastMessage = lastMessage;
	}

	public Instant getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(Instant timeStamp) {
		this.timeStamp = timeStamp;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public boolean isRead() {
		return read;
	}

	public void setRead(boolean read) {
		this.read = read;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String getOtherUserIdOrGroupId() {
		return otherUserIdOrGroupId;
	}

	public void setOtherUserIdOrGroupId(String otherUserIdOrGroupId) {
		this.otherUserIdOrGroupId = otherUserIdOrGroupId;
	}

	@Override
	public String toString() {
		return "ChatListResponseDTO [id=" + id + ", title=" + title + ", otherUserIdOrGroupId=" + otherUserIdOrGroupId
				+ ", lastMessage=" + lastMessage + ", timeStamp=" + timeStamp + ", type=" + type + ", read=" + read
				+ "]";
	}

}
