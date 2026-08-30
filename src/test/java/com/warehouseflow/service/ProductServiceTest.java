package com.warehouseflow.service;

import com.warehouseflow.dto.ProductRequest;
import com.warehouseflow.entity.Product;
import com.warehouseflow.exception.ProductAlreadyExistsException;
import com.warehouseflow.exception.ProductNotFoundException;
import com.warehouseflow.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequest request;

    @BeforeEach
    void setUp() {

        request = new ProductRequest();

        request.setCode("PROD01");
        request.setName("Laptop");
        request.setDescription("Business Laptop");
        request.setUnitPrice(new BigDecimal("50000"));
    }

    @Test
    void testCreateProductSuccessfully() {

        when(productRepository.existsByCode("PROD01"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result =
                productService.createProduct(request);

        assertNotNull(result);
        assertEquals("PROD01", result.getCode());
        assertEquals("Laptop", result.getName());
        assertEquals("Business Laptop", result.getDescription());
        assertEquals(
                new BigDecimal("50000"),
                result.getUnitPrice()
        );

        verify(productRepository)
                .existsByCode("PROD01");

        verify(productRepository)
                .save(any(Product.class));
    }

    @Test
    void testCreateProductWhenCodeAlreadyExists() {

        when(productRepository.existsByCode("PROD01"))
                .thenReturn(true);

        ProductAlreadyExistsException exception =
                assertThrows(
                        ProductAlreadyExistsException.class,
                        () -> productService.createProduct(request)
                );

        assertEquals(
                "Product with code 'PROD01' already exists",
                exception.getMessage()
        );

        verify(productRepository)
                .existsByCode("PROD01");

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void testGetProductById() {

        Product product = new Product();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result =
                productService.getProductById(1L);

        assertNotNull(result);
        assertSame(product, result);

        verify(productRepository)
                .findById(1L);
    }

    @Test
    void testGetProductByIdWhenNotFound() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception =
                assertThrows(
                        ProductNotFoundException.class,
                        () -> productService.getProductById(999L)
                );

        assertEquals(
                "Product with id '999' not found",
                exception.getMessage()
        );

        verify(productRepository)
                .findById(999L);
    }

    @Test
    void testGetAllProducts() {

        Product product = new Product();

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<Product> result =
                productService.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(product, result.get(0));

        verify(productRepository)
                .findAll();
    }

    @Test
    void testUpdateProductSuccessfully() {

        Product product = new Product();

        product.setCode("OLD01");
        product.setName("Old Product");
        product.setDescription("Old Description");
        product.setUnitPrice(new BigDecimal("40000"));

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsByCode("PROD01"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result =
                productService.updateProduct(1L, request);

        assertNotNull(result);

        assertEquals("PROD01", result.getCode());
        assertEquals("Laptop", result.getName());
        assertEquals("Business Laptop", result.getDescription());
        assertEquals(
                new BigDecimal("50000"),
                result.getUnitPrice()
        );

        verify(productRepository)
                .findById(1L);

        verify(productRepository)
                .existsByCode("PROD01");

        verify(productRepository)
                .save(product);
    }

    @Test
    void testUpdateProductWhenCodeAlreadyExists() {

        Product product = new Product();

        product.setCode("OLD01");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.existsByCode("PROD01"))
                .thenReturn(true);

        ProductAlreadyExistsException exception =
                assertThrows(
                        ProductAlreadyExistsException.class,
                        () -> productService.updateProduct(1L, request)
                );

        assertEquals(
                "Product with code 'PROD01' already exists",
                exception.getMessage()
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void testDeleteProductSuccessfully() {

        Product product = new Product();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository)
                .findById(1L);

        verify(productRepository)
                .delete(product);
    }

    @Test
    void testDeleteProductWhenNotFound() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception =
                assertThrows(
                        ProductNotFoundException.class,
                        () -> productService.deleteProduct(999L)
                );

        assertEquals(
                "Product with id '999' not found",
                exception.getMessage()
        );

        verify(productRepository)
                .findById(999L);

        verify(productRepository, never())
                .delete(any(Product.class));
    }
}