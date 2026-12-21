package com.surya.quoteflow.repository;

import com.surya.quoteflow.domain.Quote;
import com.surya.quoteflow.domain.QuoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuoteRepository extends JpaRepository<Quote, Long> {

    List<Quote> findByStatusOrderByCreatedAtDesc(QuoteStatus status);

    List<Quote> findAllByOrderByCreatedAtDesc();
}
