package com.surya.quoteflow.service;

public class QuoteNotFoundException extends RuntimeException {

    public QuoteNotFoundException(Long id) {
        super("Quote " + id + " was not found");
    }
}
