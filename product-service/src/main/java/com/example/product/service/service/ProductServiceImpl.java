package com.example.product.service.service;

import com.example.common.dto.ProductRequest;
import com.example.common.dto.ProductResponse;
import com.example.common.logging.dto.LogMessage;
import com.example.common.logging.publisher.LogPublisher;
import com.example.product.service.business.ProductValidator;
import com.example.product.service.entity.Product;
import com.example.product.service.exception.InsufficientStockException;
import com.example.product.service.exception.ProductNotFoundException;
import com.example.product.service.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductValidator validator;
    private final LogPublisher logPublisher;
    private final String serviceName;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository,
                              ProductValidator validator,
                              LogPublisher logPublisher,
                              @Value("${spring.application.name}") String serviceName) {
        this.productRepository = productRepository;
        this.validator = validator;
        this.logPublisher = logPublisher;
        this.serviceName = serviceName;
    }


    @Override
    public ProductResponse findById(Long id) {
        log.debug("Finding product by id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        log.debug("Found product id={} name={}", product.getId(), product.getName());
        return mapProductToResponse(product);
    }

    @Override
    public ProductResponse createProduct(ProductRequest req) {
        log.debug("Creating product name={}", req.getName());
        validator.validateForCreate(req);

        Product saved = productRepository.save(mapRequestToEntity(req, new Product()));

        String logText = "Product created successfully. ID: " + saved.getId() + ", Name: " + saved.getName();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return mapProductToResponse(saved);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest req) {
        log.debug("Updating product id={} newName={}", id, req.getName());
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        validator.validateForUpdate(req, existing.getName());

        Product saved = productRepository.save(mapRequestToEntity(req, existing));

        String logText = "Product updated successfully. ID: " + saved.getId();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return mapProductToResponse(saved);
    }

    @Override
    public void deleteProduct(Long id) {
        log.debug("Deleting product id={}", id);
        if (!productRepository.existsById(id)) {
            log.warn("Delete failed: product not found id={}", id);
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);

        String logText = "Product deleted successfully. ID: " + id;
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
    }

    @Override
    public List<ProductResponse> findAll() {
        List<ProductResponse> list = productRepository.findAll()
                .stream()
                .map(this::mapProductToResponse)
                .toList();
        log.debug("Listed products count={}", list.size());
        return list;
    }

    @Override
    public int getStock(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        return product.getStock();
    }

    @Override
    public void increaseStock(Long id, int qty) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        product.setStock(product.getStock() + qty);
        productRepository.save(product);

        String logText = "Stock increased for Product ID: " + id + ". Added: " + qty + ", New Stock: " + product.getStock();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
    }

    @Override
    public void decreaseStock(Long id, int qty) {
        Product product = productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));

        // Stok kontrolü (OrderService de yapıyor ama burada da olması iyi)
        if (product.getStock() < qty) {
            throw new InsufficientStockException(id);
        }

        product.setStock(product.getStock() - qty);
        productRepository.save(product);

        String logText = "Stock decreased for Product ID: " + id + ". Removed: " + qty + ", New Stock: " + product.getStock();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
    }

    // request -> entity
    private Product mapRequestToEntity(ProductRequest req, Product product) {
        product.setName(req.getName());
        product.setDescription(req.getDescription());
        product.setPrice(req.getPrice());
        product.setStock(req.getStock());
        return product;
    }

    // entity -> response
    private ProductResponse mapProductToResponse(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getStock()
        );
    }
}