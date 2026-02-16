package com.example.movie_web.models;

import java.time.LocalDate;
import java.util.List;

public class CheckoutSummary {
    private String message;
    private LocalDate saleDate;
    private Integer customerId;
    private List<Integer> saleIds;

    public CheckoutSummary() {}

    public CheckoutSummary(String message, LocalDate saleDate, Integer customerId, List<Integer> saleIds) {
        this.message = message;
        this.saleDate = saleDate;
        this.customerId = customerId;
        this.saleIds = saleIds;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public List<Integer> getSaleIds() { return saleIds; }
    public void setSaleIds(List<Integer> saleIds) { this.saleIds = saleIds; }
}
