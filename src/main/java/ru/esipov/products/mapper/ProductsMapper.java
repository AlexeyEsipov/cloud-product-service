package ru.esipov.products.mapper;

import ru.esipov.products.dao.entity.ProductEntity;
import ru.esipov.products.dto.ProductCreationRequest;
import ru.esipov.products.dto.ProductCreationResponse;
import org.mapstruct.Mapper;
import ru.job4j.core.command.CancelProductReservationCommand;
import ru.job4j.core.command.ReserveProductCommand;
import ru.job4j.core.events.ProductReservationCancelledEvent;
import ru.job4j.core.events.ProductReservationFailedEvent;
import ru.job4j.core.sagadto.Product;

@Mapper(componentModel = "spring")
public interface ProductsMapper {
    Product requestToProduct(ProductCreationRequest request);
    ProductEntity requestToProductEntity(ProductCreationRequest request);
    ProductCreationResponse entityToResponse(ProductEntity entity);
    ProductReservationFailedEvent reserveCommandToFailedReserveEvent(ReserveProductCommand command);
    ProductReservationCancelledEvent cancelReservCommandToCancelReservEvent(CancelProductReservationCommand command);
    Product entityToProduct(ProductEntity entity);
}
