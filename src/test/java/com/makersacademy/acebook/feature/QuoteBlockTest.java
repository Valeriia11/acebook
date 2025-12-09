package com.makersacademy.acebook.feature;

import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.repository.PostRepository;
import com.makersacademy.acebook.repository.QuoteRepository;
import com.makersacademy.acebook.service.QuoteService;
import com.makersacademy.acebook.controller.QuoteController;
import com.makersacademy.acebook.model.Post;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class QuoteBlockTest {

    // ------------------------------
//  1. SIMPLE SERVICE TEST
// ------------------------------
    @Test
    void getRandomQuote_returnsMockQuote() {
        QuoteRepository repo = mock(QuoteRepository.class);

        DailyQuote q = new DailyQuote("Mock test quote");
        when(repo.findRandomQuote()).thenReturn(q);

        QuoteService service = new QuoteService(repo);
        DailyQuote result = service.getRandomQuote();

        assertThat(result.getText()).isEqualTo("Mock test quote");
    }


    // ------------------------------
// 2. SIMPLE CONTROLLER TEST
// ------------------------------
    @Test
    void showPostsPage_addsQuoteAndPostsToModel() {

        QuoteService quoteService = mock(QuoteService.class);
        PostRepository postRepository = mock(PostRepository.class);
        Model model = mock(Model.class);

        DailyQuote q = new DailyQuote("Mock Controller Quote");
        when(quoteService.getRandomQuote()).thenReturn(q);
        when(postRepository.findAll()).thenReturn(List.of(new Post()));

        QuoteController controller = new QuoteController(quoteService, postRepository);

        String view = controller.showPostsPage(model);

        verify(model).addAttribute("dailyQuote", q);
        verify(model).addAttribute(eq("posts"), any());

        assertThat(view).isEqualTo("posts/index");
    }


    // ------------------------------
//  3. SIMPLE REPOSITORY TEST
// ------------------------------
    @Test
    void repositoryMockTest() {

        QuoteRepository repo = mock(QuoteRepository.class);
        DailyQuote q = new DailyQuote("Repo quote");

        when(repo.findRandomQuote()).thenReturn(q);

        assertThat(repo.findRandomQuote().getText())
                .isEqualTo("Repo quote");
    }
}