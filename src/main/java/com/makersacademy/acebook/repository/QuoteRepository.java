package com.makersacademy.acebook.repository;
import com.makersacademy.acebook.model.DailyQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface QuoteRepository extends JpaRepository<DailyQuote, Long> {

    // Вернуть случайную цитату
    @Query(value = "SELECT * FROM daily_quotes ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    DailyQuote findRandomQuote();
}
