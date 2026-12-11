package com.example.productos.controller;

import com.example.productos.dto.CategoryRequest;
import com.example.productos.dto.CategoryResponse;
import com.example.productos.dto.ProductResponse;
import com.example.productos.model.Category;
import com.example.productos.model.Product;
import com.example.productos.service.CategoryService;
import com.example.productos.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.example.productos.dto.DiscountResponse;
import com.example.productos.service.DiscountService;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService service;
    private final ProductService productService;
    private final DiscountService discountService;

    public CategoryController(CategoryService service,
                              ProductService productService,
                              DiscountService discountService) {

        this.service = service;
        this.productService = productService;
        this.discountService = discountService;
    }

    @GetMapping()
    public ResponseEntity<List<CategoryResponse>> findAll() {

        List<CategoryResponse> listResponse = new ArrayList<>();

        for (Category c : service.getAll()) {
            listResponse.add(toResponse(c));
        }

        return ResponseEntity.ok(listResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getById(
            @PathVariable Long id) {

        Optional<Category> category = service.findById(id);

        if (category.isPresent()) {
            return ResponseEntity.ok(toResponse(category.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/products")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(
            @PathVariable Long id) {

        List<Product> products = productService.getByCategoryId(id);

        List<ProductResponse> response = new ArrayList<>();

        for (Product p : products) {

            DiscountResponse discount = discountService.getDiscount(
                    p.getPrice(),
                    p.getCategory().getName()
            );

            response.add(ProductResponse.from(p, discount));
        }

        return ResponseEntity.ok(response);
    }   

    @PostMapping()
    public ResponseEntity<CategoryResponse> save(
            @Valid @RequestBody CategoryRequest category) {

        Category categorySaved = service.save(toEntity(category));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(categorySaved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        boolean deleted = service.delete(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest category) {

        Optional<Category> optional = service.update(
                id,
                toEntity(category)
        );

        if (optional.isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(toResponse(optional.get()));
        }

        return ResponseEntity.notFound().build();
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
    private Category toEntity(CategoryRequest request) {

        Category category = new Category();
        category.setName(request.name());

        return category;
    }
}