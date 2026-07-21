package com.example.inventoryservice.service;

import com.example.inventoryservice.dto.OrderPlacedEvent;
import com.example.inventoryservice.model.Inventory;
import com.example.inventoryservice.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    @KafkaListener(topics = "order-placed", groupId = "${spring.kafka.consumer.group-id}")
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent: orderId={}, productName={}, quantity={}",
                event.getOrderId(), event.getProductName(), event.getQuantity());

        Inventory inventory = inventoryRepository.findByProductName(event.getProductName())
                .orElseThrow(() -> new RuntimeException(
                        "Product not found in inventory: " + event.getProductName()));

        if (inventory.getAvailableQuantity() < event.getQuantity()) {
            log.warn("Insufficient inventory for product: {}. Available: {}, Required: {}",
                    event.getProductName(), inventory.getAvailableQuantity(), event.getQuantity());
            throw new RuntimeException(
                    "Insufficient inventory for product: " + event.getProductName());
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() + event.getQuantity());
        inventoryRepository.save(inventory);

        log.info("Inventory updated for product: {}. Reserved: {}",
                event.getProductName(), inventory.getReservedQuantity());
    }

    @Transactional
    public Inventory addProduct(String productName, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductName(productName)
                .orElse(new Inventory(productName, 0));

        inventory.setQuantity(inventory.getQuantity() + quantity);
        return inventoryRepository.save(inventory);
    }

    public Inventory getInventory(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory not found with id: " + id));
    }

    public Inventory getInventoryByProductName(String productName) {
        return inventoryRepository.findByProductName(productName)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productName));
    }
}