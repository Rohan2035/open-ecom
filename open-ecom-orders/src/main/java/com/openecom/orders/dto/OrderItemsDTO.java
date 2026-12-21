package com.openecom.orders.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemsDTO {

    public OrderItemsDTO(){}

    public OrderItemsDTO(Long productId, Long productQuantity, String productName) {
        this.productId = productId;
        this.productQuantity = productQuantity;
        this.productName = productName;
    }

    private Long productId;
    private Long productQuantity;
    private String productName;
}
