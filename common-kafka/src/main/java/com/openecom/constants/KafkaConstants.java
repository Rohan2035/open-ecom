package com.openecom.constants;


public final class KafkaConstants {

    private KafkaConstants() {}

    // Topics
    public static final String ORDER_CREATED_TOPIC = "order-created-topic";
    public static final String ORDER_OUT_OF_STOCK_TOPIC = "order-out-of-stock-topic";

    // Consumer Groups
    public static final String INVENTORY_SERVICE_GROUP = "inventory-service-group";
    public static final String PAYMENT_SERVICE_GROUP = "payment-service-group";
}
