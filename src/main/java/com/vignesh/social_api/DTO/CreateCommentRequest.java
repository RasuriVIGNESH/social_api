package com.vignesh.social_api.DTO;

import com.vignesh.social_api.entity.Author;

public class CreateCommentRequest {
    private Long authorId;
    private Author authorType;    // "USER" or "BOT"
    private String content;
    private int depthLevel;
    private Long humanOwnerId;    // ID of the human who owns the post (used for Phase 2 cooldown)

    public CreateCommentRequest() {}

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public Author getAuthorType() { return authorType; }
    public void setAuthorType(Author authorType) { this.authorType = authorType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getDepthLevel() { return depthLevel; }
    public void setDepthLevel(int depthLevel) { this.depthLevel = depthLevel; }

    public Long getHumanOwnerId() { return humanOwnerId; }
    public void setHumanOwnerId(Long humanOwnerId) { this.humanOwnerId = humanOwnerId; }
}