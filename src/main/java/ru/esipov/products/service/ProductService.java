package ru.esipov.products.service;

import ru.esipov.products.dto.ProductCreationRequest;
import ru.esipov.products.dto.ProductCreationResponse;
import ru.job4j.core.sagadto.Product;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    List<Product> findAll();
    Product reserve(Product desiredProduct, UUID orderId);
    void cancelReservation(Product productToCancel, UUID orderId);
    ProductCreationResponse save(ProductCreationRequest request);
}
