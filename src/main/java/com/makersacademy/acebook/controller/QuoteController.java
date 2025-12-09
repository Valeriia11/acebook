package com.makersacademy.acebook.controller;

import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.model.Post;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.service.QuoteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class QuoteController {

    private final QuoteService quoteService;
    private final PostRepository repository;

    public QuoteController(QuoteService quoteService, PostRepository repository) {
        this.quoteService = quoteService;
        this.repository = repository;
    }

    @GetMapping("/posts/quote")
    public String showPostsPage(Model model) {

        DailyQuote quote = quoteService.getRandomQuote();

        model.addAttribute("dailyQuote", quote);
        model.addAttribute("posts", repository.findAll());
        model.addAttribute("post", new Post());

        return "posts/index";
    }
}