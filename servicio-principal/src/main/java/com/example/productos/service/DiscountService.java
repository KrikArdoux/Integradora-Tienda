package com.example.productos.service;

import com.example.productos.dto.DiscountResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class DiscountService {

    private final RestClient restClient;

    public DiscountService(
            @Value("${discount.service.url}") String url) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.restClient = RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }

    public DiscountResponse getDiscount(
            Double price, String category) {

        try {

            return restClient.get()
                    .uri("/discount?price={price}&category={category}",
                            price, category)
                    .retrieve()
                    .body(DiscountResponse.class);

        } catch (RestClientException e) {

            System.out.println(
                    "Servicio de descuentos no disponible"
            );

            return null;
        }
    }
}