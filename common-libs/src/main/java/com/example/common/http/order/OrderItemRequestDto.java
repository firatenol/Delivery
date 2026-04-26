package com.example.common.http.order;

public record OrderItemRequestDto(
    Long itemID,
    Integer quantity,
    String name
) {
}  
