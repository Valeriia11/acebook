package com.makersacademy.acebook.service;
import com.makersacademy.acebook.model.DailyQuote;
import com.makersacademy.acebook.repository.QuoteRepository;
import org.springframework.stereotype.Service;

@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;

    public QuoteService(QuoteRepository quoteRepository) {

        this.quoteRepository = quoteRepository;
    }

    public DailyQuote getRandomQuote() {

        return quoteRepository.findRandomQuote();
    }
}