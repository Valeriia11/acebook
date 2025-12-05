package com.makersacademy.acebook.controller;
import com.makersacademy.acebook.model.TeamMember;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller

public class TeamController {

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
        return "team";
    }


}
