package com.surya.quoteflow.service;

import com.surya.quoteflow.domain.Quote;
import com.surya.quoteflow.domain.QuoteItem;
import com.surya.quoteflow.domain.QuoteStatus;
import com.surya.quoteflow.dto.CreateQuoteRequest;
import com.surya.quoteflow.event.QuoteEventPublisher;
import com.surya.quoteflow.event.QuoteStatusChangedEvent;
import com.surya.quoteflow.repository.QuoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuoteService {

    private final QuoteRepository repository;
    private final QuoteEventPublisher eventPublisher;

    public QuoteService(QuoteRepository repository, QuoteEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Quote create(CreateQuoteRequest request) {
        Quote quote = new Quote(request.customerName().trim(), request.customerEmail());
        request.items().forEach(item ->
                quote.addItem(new QuoteItem(item.description().trim(), item.quantity(), item.unitPrice())));
        return repository.save(quote);
    }

    public List<Quote> list(QuoteStatus statusFilter) {
        if (statusFilter == null) {
            return repository.findAllByOrderByCreatedAtDesc();
        }
        return repository.findByStatusOrderByCreatedAtDesc(statusFilter);
    }

    public Quote get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new QuoteNotFoundException(id));
    }

    /**
     * Moves a quote through its workflow. Invalid transitions
     * (e.g. DRAFT -> APPROVED, or anything out of a terminal state)
     * are rejected by the domain object.
     */
    @Transactional
    public Quote updateStatus(Long id, QuoteStatus target) {
        Quote quote = get(id);
        QuoteStatus from = quote.getStatus();
        quote.transitionTo(target);
        Quote saved = repository.save(quote);
        eventPublisher.publishStatusChanged(
                new QuoteStatusChangedEvent(saved.getId(), from, target, Instant.now()));
        return saved;
    }
}
