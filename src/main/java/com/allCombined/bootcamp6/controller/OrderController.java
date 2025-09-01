package com.allCombined.bootcamp6.controller;


import com.allCombined.bootcamp6.dto.OrderRequest;
import com.allCombined.bootcamp6.model.Order;
import com.allCombined.bootcamp6.repository.OrderRepository;
import com.example.avro.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private static final String TOPIC = "orders";

    @Autowired
    private KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping
    public String createOrder(@RequestBody OrderRequest orderRequest) {
        String orderId = UUID.randomUUID().toString();
        double totalAmount = orderRequest.getPrice() * orderRequest.getQuantity();
        Instant now = Instant.now();

        // 1. Create and save the new Order entity to PostgreSQL
        Order order = new Order();
        order.setId(orderId);
        order.setCustomerId(orderRequest.getCustomerId());
        order.setAmount(totalAmount);
        order.setStatus("NEW");
        order.setOrderDate(now);
        orderRepository.save(order);
        logger.info("Order {} saved to the database.", orderId);


        // 2. Build the Avro event object
        OrderCreatedEvent event = OrderCreatedEvent.newBuilder()
                .setOrderId(orderId)
                .setCustomerId(orderRequest.getCustomerId())
                .setAmount(totalAmount)
                .setStatus("NEW")
                .setOrderDate(now)
                .build();

        logger.info("Publishing OrderCreatedEvent for orderId: {}", orderId);

        // 3. Use the KafkaTemplate to send the event
        kafkaTemplate.send(TOPIC, orderId, event);

        return "Order creation request received for ID: " + orderId;
    }
}

