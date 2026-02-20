package com.iset.DTO;

public class NotificationDTO {
    private Long id;
    private String description;
    private Long userId;
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public Long getUserId() {
		return userId;
	}
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	public NotificationDTO(Long id, String description, Long userId) {
		super();
		this.id = id;
		this.description = description;
		this.userId = userId;
	}
	public NotificationDTO() {
		super();
	}

}
