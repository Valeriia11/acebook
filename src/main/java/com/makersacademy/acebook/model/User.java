package com.makersacademy.acebook.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.List;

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
    // Short user biography / about me
    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts;

    public User() {
        this.enabled = TRUE;
        this.bio = null;
    }

    public User(String username) {
        this.username = username;
        this.enabled = TRUE;
        this.bio = null;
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
        this.bio = null;
    }

    public User(String username, boolean enabled) {
        this.username = username;
        this.enabled = enabled;
        this.bio = null;
    }
}
