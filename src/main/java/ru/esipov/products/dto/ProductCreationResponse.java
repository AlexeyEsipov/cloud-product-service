package ru.esipov.products.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductCreationResponse(UUID id, String name, BigDecimal price, Integer quantity) {
}
