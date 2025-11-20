package com.example.product.service.controller;

import com.example.common.dto.ProductRequest;
import com.example.common.dto.ProductResponse;
import com.example.product.service.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min; // Bu import gereksiz görünüyor, kaldırılabilir
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // <-- Gerekli import eklendi
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // Bu import gereksiz görünüyor, kaldırılabilir
import java.util.NoSuchElementException; // Bu import gereksiz görünüyor, kaldırılabilir

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(@RequestBody @Valid ProductRequest req) {
        return productService.createProduct(req);
    }

    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse update(@PathVariable Long id, @RequestBody @Valid ProductRequest req) {
        return productService.updateProduct(id, req);
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<ProductResponse> getProducts() {
        return productService.findAll();
    }

    @GetMapping("list/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ProductResponse getProduct(@PathVariable Long id) {
        return productService.findById(id);
    }

    @GetMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public int getStock(@PathVariable Long id) {
        return productService.getStock(id);
    }

    @PatchMapping("/{id}/stock/increase")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> increase(@PathVariable Long id,
                                         @RequestParam int qty) {
        productService.increaseStock(id, qty);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock/decrease")
    //order-service kullanıyor.
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> decrease(@PathVariable Long id,
                                         @RequestParam int qty) {
        productService.decreaseStock(id, qty);
        return ResponseEntity.noContent().build();
    }

}