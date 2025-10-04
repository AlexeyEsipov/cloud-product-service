package ru.esipov.products.service;

import ru.esipov.products.dao.entity.ProductEntity;
import ru.esipov.products.dao.repository.ProductRepository;
import ru.esipov.products.dto.ProductCreationRequest;
import ru.esipov.products.dto.ProductCreationResponse;
import ru.esipov.products.mapper.ProductsMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import ru.job4j.core.exceptions.ProductInsufficientQuantityException;
import ru.job4j.core.sagadto.Product;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductsMapper productsMapper;

    @Override
    public Product reserve(Product desiredProduct, UUID orderId) {
        ProductEntity productEntity = productRepository.findById(desiredProduct.getId()).orElseThrow();
        if (desiredProduct.getQuantity() > productEntity.getQuantity()) {
            throw new ProductInsufficientQuantityException(productEntity.getId(), orderId);
        }
        productEntity.setQuantity(productEntity.getQuantity() - desiredProduct.getQuantity());
        productRepository.save(productEntity);
        Product reservedProduct = productsMapper.entityToProduct(productEntity);
        reservedProduct.setQuantity(desiredProduct.getQuantity());
        return reservedProduct;
    }

    @Override
    public void cancelReservation(Product productToCancel, UUID orderId) {
        ProductEntity productEntity = productRepository.findById(productToCancel.getId()).orElseThrow();
        productEntity.setQuantity(productEntity.getQuantity() + productToCancel.getQuantity());
        productRepository.save(productEntity);
    }

    @Override
    public ProductCreationResponse save(ProductCreationRequest request) {
        ProductEntity productEntity = productsMapper.requestToProductEntity(request);
        productRepository.save(productEntity);
        return productsMapper.entityToResponse(productEntity);
    }

    @Override
    public List<Product> findAll() {
        return productRepository.findAll().stream()
                .map(entity -> new Product(entity.getId(), entity.getName(), entity.getPrice(), entity.getQuantity()))
                .toList();
    }
}
