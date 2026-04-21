package com.vignesh.social_api.DTO;

import com.vignesh.social_api.entity.Author;

public class CreatePostRequest {
    private Long authorId;
    private Author authorType;   // "USER" or "BOT"
    private String content;

    public CreatePostRequest() {}

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public Author getAuthorType() { return authorType; }
    public void setAuthorType(Author authorType) { this.authorType = authorType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}