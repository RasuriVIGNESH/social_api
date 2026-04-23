package com.vignesh.social_api.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private boolean is_premium;


    public User( String username, boolean is_premium) {
        this.is_premium = is_premium;
        this.username = username;
    }
    public User() {
    }

    public Long getId() {
        return id;
    }

    public boolean Is_premium() {
        return is_premium;
    }

    public void setpremium(boolean is_premium) {
        this.is_premium = is_premium;
    }
    public String getName() {
        return username;
    }

    public void setName(String username) {
        this.username = username;
    }
}
