package ru.esipov.products.service.handler;

import ru.esipov.products.mapper.ProductsMapper;
import ru.esipov.products.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import ru.job4j.core.command.CancelProductReservationCommand;
import ru.job4j.core.command.ReserveProductCommand;
import ru.job4j.core.events.ProductReservationCancelledEvent;
import ru.job4j.core.events.ProductReservationFailedEvent;
import ru.job4j.core.events.ProductReservedEvent;
import ru.job4j.core.sagadto.Product;

@Component
@KafkaListener(topics = "${products.commands.topic.name}")
@Slf4j
public class ProductCommandsHandler {

    private final ProductService productService;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String productsEventsTopicName;
    private final ProductsMapper productsMapper;


    public ProductCommandsHandler(ProductService productService,
                                  KafkaTemplate<String, Object> kafkaTemplate,
                                  @Value("${products.events.topic.name}") String productsEventsTopicName, ProductsMapper productsMapper) {
        this.productService = productService;
        this.kafkaTemplate = kafkaTemplate;
        this.productsEventsTopicName = productsEventsTopicName;
        this.productsMapper = productsMapper;
    }

    @KafkaHandler
    public void handleCommand(@Payload ReserveProductCommand command) {
        try {
            Product desiredProduct = new Product(command.productId(), command.productQuantity());
            Product reservedProduct = productService.reserve(desiredProduct, command.orderId());
            ProductReservedEvent productReservedEvent = new ProductReservedEvent(
                    command.orderId(),
                    command.productId(),
                    reservedProduct.getPrice(),
                    command.productQuantity()
            );
            kafkaTemplate.send(productsEventsTopicName, productReservedEvent);
        } catch (Exception e) {
            log.error((e.getLocalizedMessage()), e);
            ProductReservationFailedEvent productReservationFailedEvent = productsMapper.reserveCommandToFailedReserveEvent(command);
            kafkaTemplate.send(productsEventsTopicName, productReservationFailedEvent);
        }
    }

    @KafkaHandler
    public void handleCommand(@Payload CancelProductReservationCommand command) {
        Product productToCancel = new Product(command.productId(), command.productQuantity());
        productService.cancelReservation(productToCancel, command.orderId());
        ProductReservationCancelledEvent productReservationCancelledEvent =
                productsMapper.cancelReservCommandToCancelReservEvent(command);
        kafkaTemplate.send(productsEventsTopicName, productReservationCancelledEvent);
    }
}
