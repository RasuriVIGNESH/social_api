package com.vignesh.social_api.DTO;

public class LikeRequest {
    private Long userId;

    public LikeRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}