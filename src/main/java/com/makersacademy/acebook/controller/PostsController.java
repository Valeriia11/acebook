package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import com.makersacademy.acebook.service.QuoteService;
import java.time.LocalDateTime;
import java.util.List;


@Controller
public class PostsController {

    @Autowired
    PostRepository repository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    QuoteService quoteService;

    @GetMapping("/posts")
    public String index(Model model, @RequestParam(name = "user", required = false) String username) {

        List<Post> posts;
        if (username != null && !username.isBlank()) {
            posts = repository.findAllByUserUsernameOrderByTimeofpostDesc(username);
            model.addAttribute("viewingUser", username);
        } else {
            posts = repository.findAllByOrderByTimeofpostDesc();
            model.addAttribute("viewingUser", null);
        }

        model.addAttribute("posts", posts);
        model.addAttribute("post", new Post());

        // adding random quote and daili quote shouldnt break page in tests
        DailyQuote dailyQuote = null;
        try {
            dailyQuote = quoteService.getRandomQuote();
        } catch (Exception e) {
        }
            model.addAttribute("dailyQuote", dailyQuote);


        return "posts/index";
    }

    @PostMapping("/posts")
    public RedirectView create(@ModelAttribute Post post) {

        post.setTimeofpost(LocalDateTime.now());

        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();


        String username = (String) principal.getAttributes().get("email");

        User currentUser = userRepository.findUserByUsername(username).orElse(null); // Try to find user with ID 1
        if (currentUser == null) {
            // Handle case where no user exists (e.g., create a dummy user or throw an error)
            // For demonstration, let's create a new user if none exists
            currentUser = new User("defaultUser");
            userRepository.save(currentUser);
        }
        post.setUser(currentUser);

        repository.save(post);
        return new RedirectView("/posts");
    }
}
