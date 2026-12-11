package com.example.productos.dto;

public record DiscountResponse(
        Integer discountPercentage,
        Double finalPrice
) {
}