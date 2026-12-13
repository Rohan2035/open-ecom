package com.rohan.openecominventory.exceptions;

public class OrderOutOfStockException extends RuntimeException {

    public OrderOutOfStockException(String msg) {
        super(msg);
    }
}
