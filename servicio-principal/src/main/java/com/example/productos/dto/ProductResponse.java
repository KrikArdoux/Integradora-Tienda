package com.example.productos.dto;

import com.example.productos.model.Product;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductResponse(

        Long id,
        String name,
        Double price,
        int stock,
        Long categoryId,
        String categoryName,
        Integer discountPercentage,
        Double finalPrice

) {

    public static ProductResponse from(
            Product product,
            DiscountResponse discount) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                discount != null ? discount.discountPercentage() : null,
                discount != null ? discount.finalPrice() : null
        );
    }
}