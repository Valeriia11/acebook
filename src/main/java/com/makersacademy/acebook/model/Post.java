package com.makersacademy.acebook.model;

import jakarta.persistence.*;

import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "POSTS")
public class Post {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String content;

    //HK : annotation for one to many mapping in user and post table relation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userid", nullable = false)
    private User user; // Reference to the User entity

    private LocalDateTime timeofpost;


    public Post() {}

    public Post(String content,LocalDateTime timeofpost, User user ) {

        this.content = content;
        this.timeofpost = timeofpost;
        this.user = user;
    }

}
