package com.surya.quoteflow.service;

import com.surya.quoteflow.domain.InvalidStatusTransitionException;
import com.surya.quoteflow.domain.Quote;
import com.surya.quoteflow.domain.QuoteItem;
import com.surya.quoteflow.domain.QuoteStatus;
import com.surya.quoteflow.dto.CreateQuoteRequest;
import com.surya.quoteflow.dto.QuoteItemRequest;
import com.surya.quoteflow.event.QuoteEventPublisher;
import com.surya.quoteflow.event.QuoteStatusChangedEvent;
import com.surya.quoteflow.repository.QuoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private QuoteRepository repository;

    @Mock
    private QuoteEventPublisher eventPublisher;

    private QuoteService service;

    @BeforeEach
    void setUp() {
        service = new QuoteService(repository, eventPublisher);
    }

    @Test
    void createCalculatesTotalServerSide() {
        CreateQuoteRequest request = new CreateQuoteRequest(
                "Acme Traders", "buyer@acme.example",
                List.of(
                        new QuoteItemRequest("Steel brackets", 10, new BigDecimal("250.00")),
                        new QuoteItemRequest("Installation", 1, new BigDecimal("4999.50"))
                ));
        when(repository.save(any(Quote.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Quote created = service.create(request);

        assertThat(created.getStatus()).isEqualTo(QuoteStatus.DRAFT);
        assertThat(created.getItems()).hasSize(2);
        // 10 * 250.00 + 1 * 4999.50
        assertThat(created.total()).isEqualByComparingTo("7499.50");
    }

    @Test
    void lineTotalsRoundToTwoDecimals() {
        QuoteItem item = new QuoteItem("Cable (per metre)", 3, new BigDecimal("33.335"));
        assertThat(item.lineTotal()).isEqualByComparingTo("100.01");
    }

    @Test
    void validTransitionPublishesEvent() {
        Quote quote = quoteWithStatus(QuoteStatus.DRAFT);
        when(repository.findById(1L)).thenReturn(Optional.of(quote));
        when(repository.save(any(Quote.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Quote updated = service.updateStatus(1L, QuoteStatus.SENT);

        assertThat(updated.getStatus()).isEqualTo(QuoteStatus.SENT);
        ArgumentCaptor<QuoteStatusChangedEvent> captor =
                ArgumentCaptor.forClass(QuoteStatusChangedEvent.class);
        verify(eventPublisher).publishStatusChanged(captor.capture());
        assertThat(captor.getValue().fromStatus()).isEqualTo(QuoteStatus.DRAFT);
        assertThat(captor.getValue().toStatus()).isEqualTo(QuoteStatus.SENT);
    }

    @Test
    void invalidTransitionIsRejectedAndPublishesNothing() {
        Quote quote = quoteWithStatus(QuoteStatus.DRAFT);
        when(repository.findById(1L)).thenReturn(Optional.of(quote));

        // A quote must be SENT before it can be APPROVED.
        assertThatThrownBy(() -> service.updateStatus(1L, QuoteStatus.APPROVED))
                .isInstanceOf(InvalidStatusTransitionException.class);
        verify(eventPublisher, never()).publishStatusChanged(any());
    }

    @Test
    void terminalStatesCannotMove() {
        Quote quote = quoteWithStatus(QuoteStatus.APPROVED);
        when(repository.findById(1L)).thenReturn(Optional.of(quote));

        assertThatThrownBy(() -> service.updateStatus(1L, QuoteStatus.SENT))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void missingQuoteThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(QuoteNotFoundException.class);
    }

    private Quote quoteWithStatus(QuoteStatus target) {
        Quote quote = new Quote("Acme Traders", "buyer@acme.example");
        quote.addItem(new QuoteItem("Widget", 1, new BigDecimal("100.00")));
        // Walk the workflow legally to the requested state.
        switch (target) {
            case DRAFT -> {
            }
            case SENT -> quote.transitionTo(QuoteStatus.SENT);
            case APPROVED -> {
                quote.transitionTo(QuoteStatus.SENT);
                quote.transitionTo(QuoteStatus.APPROVED);
            }
            case REJECTED -> {
                quote.transitionTo(QuoteStatus.SENT);
                quote.transitionTo(QuoteStatus.REJECTED);
            }
            case EXPIRED -> quote.transitionTo(QuoteStatus.EXPIRED);
        }
        return quote;
    }
}
