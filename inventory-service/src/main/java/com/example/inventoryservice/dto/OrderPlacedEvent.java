package com.example.inventoryservice.dto;

import java.math.BigDecimal;

public class OrderPlacedEvent {

    private Long orderId;
    private String productName;
    private Integer quantity;
    private BigDecimal totalPrice;
    private String status;

    public OrderPlacedEvent() {}

    public OrderPlacedEvent(Long orderId, String productName, Integer quantity, BigDecimal totalPrice, String status) {
        this.orderId = orderId;
        this.productName = productName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}