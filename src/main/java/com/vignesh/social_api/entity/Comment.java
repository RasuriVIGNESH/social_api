package com.vignesh.social_api.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "post_id", nullable = false)
    private Long post_id;

    @Column(name = "author_id", nullable = false)
    private Long author_id;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_type", nullable = false)
    private Author author_type;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "depth_level")
    private int depth_level;

    @Column(name = "created_at")
    private Date created_at;

    @PrePersist
    protected void onCreate() {
        created_at = new Date();
    }

    public Comment() {}

    public Comment(Long post_id, Long author_id, Author author_type, String content, int depth_level) {
        this.post_id = post_id;
        this.author_id = author_id;
        this.author_type = author_type;
        this.content = content;
        this.depth_level = depth_level;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPost_id() { return post_id; }
    public void setPost_id(Long post_id) { this.post_id = post_id; }

    public Long getAuthor_id() { return author_id; }
    public void setAuthor_id(Long author_id) { this.author_id = author_id; }

    public Author getAuthor_type() { return author_type; }
    public void setAuthor_type(Author author_type) { this.author_type = author_type; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public int getDepth_level() { return depth_level; }
    public void setDepth_level(int depth_level) { this.depth_level = depth_level; }

    public Date getCreated_at() { return created_at; }
    public void setCreated_at(Date created_at) { this.created_at = created_at; }
}