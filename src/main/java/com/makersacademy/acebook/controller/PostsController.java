package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import com.makersacademy.acebook.service.QuoteService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;
import org.springframework.http.HttpStatus;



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

        List<String> audioFilePaths = getAudioFilePaths();
        model.addAttribute("audioFiles", audioFilePaths); // Pass them to the Thymeleaf template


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

    @DeleteMapping("/posts/{id}")
    @ResponseBody // Indicates that the return value should be bound to the web response body
    public ResponseEntity<String> deletePost(@PathVariable Long id) {
//        // Optional: Add security check here to ensure the current user is authorized to delete this post
//        DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
//                .getContext()
//                .getAuthentication()
//                .getPrincipal();
//        String currentUsername = (String) principal.getAttributes().get("email");
//        Optional<User> currentUserOptional = userRepository.findUserByUsername(currentUsername);
//
//        if (currentUserOptional.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated or found.");
//        }
//        User currentUser = currentUserOptional.get();
//
//        // 2. Find the post to be deleted
//        Optional<Post> postToDeleteOptional = repository.findById(id);
//
//        if (postToDeleteOptional.isEmpty()) {
//            return ResponseEntity.notFound().build(); // Post not found
//        }
//        Post postToDelete = postToDeleteOptional.get();
//
//        // 3. Implement security check: Only the owner of the post can delete it
//        if (!postToDelete.getUser().getId().equals(currentUser.getId())) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not authorized to delete this post.");
//        }

        try {
            repository.deleteById(id); // Delete the post from the database
            return ResponseEntity.ok().body("Post deleted successfully."); // Return a success response
        } catch (Exception e) {
            // Log the exception for debugging
            System.err.println("Error deleting post with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(500).body("Error deleting post."); // Return an error response
        }
    }

    private List<String> getAudioFilePaths() {
        List<String> filePaths = new ArrayList<>();
        try {
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            // Look for .mp3, .wav, or .ogg files in the static/audio folder
            Resource[] resources = resolver.getResources("classpath:/static/music/*.{mp3,wav,ogg}");

            filePaths = Arrays.stream(resources)
                    .map(resource -> {
                        // Convert resource to its web-accessible path
                        return "/music/" + resource.getFilename();
                    })
                    .filter(path -> path != null) // Remove any null entries
                    .collect(Collectors.toList());

        } catch (IOException e) {
            System.err.println("Error reading audio files from static/music directory: " + e.getMessage());
        }
        return filePaths;
    }

}
