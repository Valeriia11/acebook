package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@Controller
public class RegistrationController {

    private final UserRepository userRepository;
    private final Path uploadDir = Paths.get("src/main/resources/static/images");

    public RegistrationController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @GetMapping("/registration")
    public String regPage(){
        return "registrationPage";
	}

    // when the register button is clicked use this logic

    @PostMapping("/register")
    public String handleRegistration(
            Authentication authentication,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam(name = "profilePicture", required = false) MultipartFile profilePicture
    ) throws IOException {
        String username;
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();
        username = (String) oidcUser.getAttributes().get("email");

        Optional<User> maybeUser = userRepository.findUserByUsername(username);

        if (maybeUser.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not registered");
        }

        User user = maybeUser.get();
        user.setFirstName(firstName);
        user.setLastName(lastName);

        if (profilePicture != null && !profilePicture.isEmpty()) {
            Files.createDirectories(uploadDir);
            String filename = System.currentTimeMillis() + "_" + profilePicture.getOriginalFilename();
            Path dest = uploadDir.resolve(filename).normalize();
            profilePicture.transferTo(dest.toFile());
            user.setPicture("/images/" + filename);
        }

        userRepository.save(user);

        return "redirect:/posts";
    }
}
