package com.openecom.events;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
public class OrderOutOfStockEvent {
    private String orderCode;
    private Set<Long> productIds;

    public OrderOutOfStockEvent() {}

    public OrderOutOfStockEvent(Set<Long> productIds, String orderCode) {
        this.productIds = productIds;
        this.orderCode = orderCode;
    }
}
