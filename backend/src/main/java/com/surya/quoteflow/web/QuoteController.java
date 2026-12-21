package com.surya.quoteflow.web;

import com.surya.quoteflow.domain.QuoteStatus;
import com.surya.quoteflow.dto.CreateQuoteRequest;
import com.surya.quoteflow.dto.QuoteResponse;
import com.surya.quoteflow.dto.UpdateStatusRequest;
import com.surya.quoteflow.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quotes")
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {
        QuoteResponse created = QuoteResponse.from(service.create(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<QuoteResponse> list(@RequestParam(required = false) QuoteStatus status) {
        return service.list(status).stream().map(QuoteResponse::from).toList();
    }

    @GetMapping("/{id}")
    public QuoteResponse get(@PathVariable Long id) {
        return QuoteResponse.from(service.get(id));
    }

    @PatchMapping("/{id}/status")
    public QuoteResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody UpdateStatusRequest request) {
        return QuoteResponse.from(service.updateStatus(id, request.status()));
    }
}
