package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.QuoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class RegistrationController {
    @Autowired
    private QuoteService quoteService;
    private static final Logger log = LoggerFactory.getLogger(RegistrationController.class);

    private final UserRepository userRepository;
    private final Path uploadDir = Paths.get("src/main/resources/static/images");
    public RegistrationController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @GetMapping("/registration")
    public String regPage(Model model, Authentication authentication){
        List<String> audioFilePaths = getAudioFilePaths();
        model.addAttribute("audioFiles", audioFilePaths);

        model.addAttribute("dailyQuote", quoteService.getRandomQuote());

        if (authentication != null && authentication.isAuthenticated()) {
            String username;
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
            OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();
            username = (String) oidcUser.getAttributes().get("email");

            Optional<User> maybeUser = userRepository.findUserByUsername(username);

            if (maybeUser.isPresent()) {
                User user = maybeUser.get();
                model.addAttribute("firstName", user.getFirstName());
                model.addAttribute("lastName", user.getLastName());
                model.addAttribute("bio", user.getBio());
                model.addAttribute("picture", user.getPicture());
            }
        }
        String firstName = null;
        String picture = null;
        String lastName = null;
        String userBio = null;
        try {
            DefaultOidcUser principal = (DefaultOidcUser) SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getPrincipal();
            if (principal != null) {
                Object emailObj = principal.getAttributes().get("email");
                if (emailObj != null) {
                    String currentUsername = emailObj.toString();
                    User currentUser = userRepository.findUserByUsername(currentUsername).orElse(null);
                    if (currentUser != null && currentUser.getFirstName() != null && !currentUser.getFirstName().isBlank()) {
                        firstName = currentUser.getFirstName();
                    }
                    if (currentUser != null && currentUser.getPicture() != null && !currentUser.getPicture().isBlank()) {
                        picture = currentUser.getPicture();
                    }
                    if (currentUser != null && currentUser.getLastName() != null && !currentUser.getLastName().isBlank()) {
                        lastName = currentUser.getLastName();
                    }
                    if (currentUser != null && currentUser.getBio() != null && !currentUser.getBio().isBlank()) {
                        userBio = currentUser.getBio();
                    }
                    // compute days since join if available
                    if (currentUser != null && currentUser.getTimeOfJoin() != null) {
                        try {
                            Instant joinInstant = currentUser.getTimeOfJoin().toInstant();
                            LocalDate joinDate = joinInstant.atZone(ZoneId.systemDefault()).toLocalDate();
                            // Use Period to create a human-friendly duration (years/months/days)
                            java.time.Period period = java.time.Period.between(joinDate, LocalDate.now());
                            String memberDuration;
                            int years = period.getYears();
                            int months = period.getMonths();
                            int daysPart = period.getDays();
                            if (years > 0) {
                                memberDuration = years + "y" + (months > 0 ? " " + months + "m" : "");
                            } else if (months > 0) {
                                // show months and days if available, e.g. "3m 12d" or just "3m"
                                memberDuration = months + "m" + (daysPart > 0 ? " " + daysPart + "d" : "");
                            } else {
                                long simpleDays = ChronoUnit.DAYS.between(joinDate, LocalDate.now());
                                memberDuration = simpleDays + (simpleDays == 1 ? " day" : " days");
                            }
                            model.addAttribute("memberDuration", memberDuration);
                        } catch (Exception ex) {
                            // ignore and do not set daysSinceJoin
                        }
                    }
                }
            }
        } catch (Exception ignored) {
            // not authenticated or principal not available -> leave firstName null
        }
        model.addAttribute("firstName", firstName);
        model.addAttribute("lastName", lastName);
        model.addAttribute("bio", userBio);
        // Default to the app's default avatar when no picture is present
        if (picture == null || picture.isBlank()) {
            picture = "/images/default-avatar.svg";
        }
        model.addAttribute("picture", picture);

        return "registrationPage";
	}

    // when the register button is clicked use this logic

    @PostMapping("/register")
    public String handleRegistration(
            Authentication authentication,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam(name = "bio", required = false) String bio,
            @RequestParam(name = "profilePicture", required = false) MultipartFile profilePicture,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes
    ) throws IOException {
        // Require authenticated OAuth2 user
        if (authentication == null || !authentication.isAuthenticated() || !(authentication instanceof OAuth2AuthenticationToken)) {
            // Not authenticated - redirect to login page
            return "redirect:/login";
        }
        String username;
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();
        Object emailAttr = oidcUser.getAttributes().get("email");
        if (emailAttr == null) {
            return "redirect:/login";
        }
        username = emailAttr.toString();

        Optional<User> maybeUser = userRepository.findUserByUsername(username);

        User user;
        if (maybeUser.isEmpty()) {
            // Auto-create a new User record for this authenticated principal
            user = new User(username);
            user.setEmail(username);
            user.setTimeOfJoin(new Date());
            // save early to obtain an id if needed
            userRepository.save(user);
        } else {
            user = maybeUser.get();
        }

        user.setFirstName(firstName);
        user.setLastName(lastName);
        if (bio != null) {
            String trimmed = bio.trim();
            if (trimmed.length() > 1000) trimmed = trimmed.substring(0, 1000);
            user.setBio(trimmed);
        }

        boolean uploadSucceeded = true;
        final long MAX_BYTES = 5 * 1024 * 1024; // 5 MB max
        if (profilePicture != null && !profilePicture.isEmpty()) {
            // validate content type
            String contentType = profilePicture.getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                uploadSucceeded = false;
                log.warn("Rejected upload for user={} due to invalid content type: {}", user.getUsername(), contentType);
                redirectAttributes.addFlashAttribute("uploadError", "Uploaded file is not an image. Please choose a valid image file.");
            } else if (profilePicture.getSize() > MAX_BYTES) {
                uploadSucceeded = false;
                log.warn("Rejected upload for user={} due to size {} bytes (max {})", user.getUsername(), profilePicture.getSize(), MAX_BYTES);
                redirectAttributes.addFlashAttribute("uploadError", "Image too large. Please upload an image smaller than 5 MB.");
            } else {
                try {
                    // Choose effective upload directory: prefer project static folder if it exists (dev), otherwise use ./uploads/images
                    Path effectiveDir = uploadDir;
                    try {
                        if (!Files.exists(uploadDir) || !Files.isDirectory(uploadDir) || !Files.isWritable(uploadDir)) {
                            Path fallback = Paths.get(System.getProperty("user.dir"), "uploads", "images");
                            effectiveDir = fallback;
                        }
                    } catch (Exception ex) {
                        effectiveDir = Paths.get(System.getProperty("user.dir"), "uploads", "images");
                    }

                    Files.createDirectories(effectiveDir);
                    String original = profilePicture.getOriginalFilename();
                    String safeOriginal = (original == null) ? "upload" : java.nio.file.Paths.get(original).getFileName().toString();
                    String filename = System.currentTimeMillis() + "_" + safeOriginal;
                    Path dest = effectiveDir.resolve(filename).normalize();
                    profilePicture.transferTo(dest.toFile());

                    // Determine public path: if we wrote into src/main/resources/static/images, use /images/<filename>
                    String publicPath;
                    if (effectiveDir.equals(uploadDir)) {
                        publicPath = "/images/" + filename;
                    } else {
                        // If using external ./uploads/images, expose via /uploads/images/ - ensure static serving of /uploads is configured if needed
                        publicPath = "/uploads/images/" + filename;
                    }
                    user.setPicture(publicPath);
                    log.info("Saved profile picture for user={} to {} (public={})", user.getUsername(), dest.toString(), publicPath);
                } catch (Exception e) {
                    uploadSucceeded = false;
                    log.error("Failed to save profile picture for user={}: {}", user.getUsername(), e.getMessage(), e);
                    redirectAttributes.addFlashAttribute("uploadError", "Could not save uploaded image. Please try again (check file size/type).");
                }
            }
        }

        userRepository.save(user);

        if (!uploadSucceeded) {
            // Redirect back to registration so user can retry uploading
            return "redirect:/registration";
        }

        return "redirect:/posts";
    }

    private List<String> getAudioFilePaths() {
        List<String> filePaths = new ArrayList<>();
        try {
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            // Look for .mp3, .wav, or .ogg files in the static/music folder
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
