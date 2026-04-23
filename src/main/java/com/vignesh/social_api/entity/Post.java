package com.vignesh.social_api.entity;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_type", nullable = false)
    private Author author_type;

    @Column(name = "author_id", nullable = false)
    private Long author_id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date created_at;

    @Column(name = "likes")
    private int likes = 0;

    @PrePersist
    protected void onCreate() {
        created_at = new Date();
    }

    public Post() {}

    public Post(Author author_type, Long author_id, String content) {
        this.author_type = author_type;
        this.author_id = author_id;
        this.content = content;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Author getAuthor_type() { return author_type; }
    public void setAuthor_type(Author author_type) { this.author_type = author_type; }

    public Long getAuthor_id() { return author_id; }
    public void setAuthor_id(Long author_id) { this.author_id = author_id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Date getCreated_at() { return created_at; }
    public void setCreated_at(Date created_at) { this.created_at = created_at; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
}