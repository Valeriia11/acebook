package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

import java.util.List;

import java.util.Date;

import static java.lang.Boolean.TRUE;

@Data
@Entity
@Table(name = "USERS")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private boolean enabled;
    private String email;
    private Date timeOfJoin;
    private String password;
    private boolean isTeam;
    private String firstName;
    private String lastName;
    private String picture;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts;

    public User() {
        this.enabled = TRUE;
    }

    public User(String username) {
        this.username = username;
        this.enabled = TRUE;
    }

    public User(String username, String email, String password, boolean isTeam, String firstName, String lastName, String picture) {
        this.username = username;
        this.enabled = TRUE;
        this.email = email;
        this.password = password;
        this.isTeam = isTeam;
        this.firstName = firstName;
        this.lastName = lastName;
        this.picture = picture;
    }

    public User(String username, boolean enabled) {
        this.username = username;
        this.enabled = enabled;
    }
}
