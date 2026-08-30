package com.warehouseflow.service;

import com.warehouseflow.dto.ProductRequest;
import com.warehouseflow.entity.Product;
import com.warehouseflow.exception.ProductAlreadyExistsException;
import com.warehouseflow.repository.ProductRepository;
import org.springframework.stereotype.Service;
import com.warehouseflow.exception.ProductNotFoundException;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(ProductRequest request) {

        if (productRepository.existsByCode(request.getCode())) {
            throw new ProductAlreadyExistsException(
                    "Product with code '" + request.getCode() + "' already exists"
            );
        }

        Product product = new Product();

        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setUnitPrice(request.getUnitPrice());

        return productRepository.save(product);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product with id '" + id + "' not found"
                        )
                );
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product with id '" + id + "' not found"
                        )
                );

        if (productRepository.existsByCode(request.getCode())
                && !product.getCode().equals(request.getCode())) {

            throw new ProductAlreadyExistsException(
                    "Product with code '" + request.getCode()
                            + "' already exists"
            );
        }

        product.setCode(request.getCode());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setUnitPrice(request.getUnitPrice());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product with id '" + id + "' not found"
                        )
                );

        productRepository.delete(product);
    }
}