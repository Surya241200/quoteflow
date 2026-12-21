package com.surya.quoteflow.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.surya.quoteflow.domain.InvalidStatusTransitionException;
import com.surya.quoteflow.domain.Quote;
import com.surya.quoteflow.domain.QuoteItem;
import com.surya.quoteflow.domain.QuoteStatus;
import com.surya.quoteflow.dto.CreateQuoteRequest;
import com.surya.quoteflow.dto.QuoteItemRequest;
import com.surya.quoteflow.dto.UpdateStatusRequest;
import com.surya.quoteflow.service.QuoteNotFoundException;
import com.surya.quoteflow.service.QuoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuoteController.class)
class QuoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private QuoteService service;

    @Test
    void createReturns201WithCalculatedTotal() throws Exception {
        Quote quote = new Quote("Acme Traders", "buyer@acme.example");
        quote.addItem(new QuoteItem("Steel brackets", 2, new BigDecimal("250.00")));
        when(service.create(any(CreateQuoteRequest.class))).thenReturn(quote);

        CreateQuoteRequest request = new CreateQuoteRequest(
                "Acme Traders", "buyer@acme.example",
                List.of(new QuoteItemRequest("Steel brackets", 2, new BigDecimal("250.00"))));

        mockMvc.perform(post("/api/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Acme Traders"))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.total").value(500.00));
    }

    @Test
    void createWithNoItemsReturnsProblemDetail() throws Exception {
        CreateQuoteRequest request = new CreateQuoteRequest("Acme Traders", null, List.of());

        mockMvc.perform(post("/api/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.items").exists());
    }

    @Test
    void missingQuoteReturns404ProblemDetail() throws Exception {
        when(service.get(99L)).thenThrow(new QuoteNotFoundException(99L));

        mockMvc.perform(get("/api/quotes/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Quote not found"));
    }

    @Test
    void invalidTransitionReturns409WithAllowedTransitions() throws Exception {
        when(service.updateStatus(eq(1L), eq(QuoteStatus.APPROVED)))
                .thenThrow(new InvalidStatusTransitionException(QuoteStatus.DRAFT, QuoteStatus.APPROVED));

        mockMvc.perform(patch("/api/quotes/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateStatusRequest(QuoteStatus.APPROVED))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Invalid status transition"))
                .andExpect(jsonPath("$.allowedTransitions").isArray());
    }
}
