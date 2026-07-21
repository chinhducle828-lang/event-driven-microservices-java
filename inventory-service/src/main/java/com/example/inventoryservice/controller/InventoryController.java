package com.example.inventoryservice.controller;

import com.example.inventoryservice.model.Inventory;
import com.example.inventoryservice.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<Inventory> addProduct(@RequestBody Map<String, Object> request) {
        String productName = (String) request.get("productName");
        Integer quantity = (Integer) request.get("quantity");
        Inventory inventory = inventoryService.addProduct(productName, quantity);
        return new ResponseEntity<>(inventory, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inventory> getInventory(@PathVariable Long id) {
        Inventory inventory = inventoryService.getInventory(id);
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/product/{productName}")
    public ResponseEntity<Inventory> getInventoryByProductName(@PathVariable String productName) {
        Inventory inventory = inventoryService.getInventoryByProductName(productName);
        return ResponseEntity.ok(inventory);
    }
}