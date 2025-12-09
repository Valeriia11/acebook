package com.makersacademy.acebook.repository;

import com.makersacademy.acebook.model.Post;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PostRepository extends CrudRepository<Post, Long> {

    List<Post> findAllByOrderByTimeofpostDesc();

    // New: find posts for a specific user's username (ordered newest first)
    List<Post> findAllByUserUsernameOrderByTimeofpostDesc(String username);
}
