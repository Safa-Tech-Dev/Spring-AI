package com.safa.travelai.model;

public record Hotel(
        String name,
        String city,
        int pricePerNightINR,
        double rating
) {
}
