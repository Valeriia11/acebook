package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.TeamMember;
import com.makersacademy.acebook.service.QuoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller

public class TeamController {
@Autowired
    private QuoteService quoteService;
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
