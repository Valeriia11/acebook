package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.TeamMember;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.UserRepository;
import com.makersacademy.acebook.service.QuoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller

public class TeamController {
@Autowired
    private QuoteService quoteService;
    @Autowired
    UserRepository userRepository;
    @GetMapping("/team")
    public String teamPage(Model model) {
        List<TeamMember> members = List.of(
                new TeamMember(
                        "Valeriia",
                        "Frontend / UI",
                        "/images/valeriia.jpg",
                        "Passionate about creating intuitive and beautiful experiences."
                ),
                new TeamMember(
                        "Hemalata",
                        "Full-Stack Developer / Post Features",
                        "/images/hemalata.jpg",
                        "Focused on building robust post functionality and creating a seamless user experiences."
                ),
                new TeamMember(
                        "Rebekah",
                        "Backend / Database",
                        "/images/rebekah.jpg",
                        "Focused on performance, stability, and clear architecture."
                ),
                new TeamMember(
                        "Cam",
                        "Infrastructure / DevOps",
                        "/images/cam.jpg",
                        "Keeping deployments smooth and systems reliable."
                ),
                new TeamMember(
                        "Pete",
                        "Registration / Auth",
                        "/images/pete.jpg",
                        "Ensuring secure and seamless user onboarding."
                )
        );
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

        model.addAttribute("members", members);

        List<String> audioFilePaths = getAudioFilePaths();
        model.addAttribute("audioFiles", audioFilePaths);

        model.addAttribute("dailyQuote", quoteService.getRandomQuote());
        return "team";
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
