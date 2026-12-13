package com.rohan.openecominventory.service;

import com.openecom.constants.KafkaConstants;
import com.openecom.events.OrderCreatedEvent;
import com.openecom.events.OrderItemsEventDTO;
import com.openecom.events.OrderOutOfStockEvent;
import com.rohan.openecominventory.exceptions.OrderOutOfStockException;
import com.rohan.openecominventory.repository.InventoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InventoryService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final InventoryRepository inventoryRepository;

    public InventoryService(
            KafkaTemplate<String, Object> kafkaTemplate,
            InventoryRepository inventoryRepository) {

        this.kafkaTemplate = kafkaTemplate;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    @KafkaListener(
            topics = KafkaConstants.ORDER_CREATED_TOPIC,
            groupId = KafkaConstants.INVENTORY_SERVICE_GROUP
    )
    public void reserveInventory(OrderCreatedEvent event) {
        String orderCode = event.getOrderCode();
        log.info("<=== Message received: {} ===>", orderCode);

        var items = event.getOrderList()
                .stream()
                .sorted(Comparator.comparingLong(OrderItemsEventDTO::getProductId))
                .collect(Collectors.toList());

        log.info("Items for order code {} is reserved", orderCode);
        log.info("Checking availability for order code {}", orderCode);
        int[] rowsUpdated = inventoryRepository.updateInventory(items);

        Set<Long> outOfStock = new HashSet<>();
        for(int i = 0; i < rowsUpdated.length; i ++) {
            if(rowsUpdated[i] == 0) {
                log.info("{} out of stock for order code {}", items.get(i), orderCode);
                outOfStock.add(items.get(i).getProductId());
            }
        }

        if(!outOfStock.isEmpty()) {
            // Publish kafka event after rollback
            publishAfterRollback(new OrderOutOfStockEvent(outOfStock, orderCode));
            throw new OrderOutOfStockException(
                    "Out of stock for error code: " + orderCode + " ids: " + outOfStock
            );
        }

        log.info("Availability check for orderCode {} is successfull, heading to payment page", event.getOrderCode());
        // Publish Kafka for payments use a different method
    }

    private void publishAfterRollback(Object payload) {
        log.info("<==== Rolling back =======>");
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if(status == TransactionSynchronization.STATUS_ROLLED_BACK) {
                    kafkaTemplate.send(KafkaConstants.ORDER_OUT_OF_STOCK_TOPIC, payload);
                }
            }
        });
    }

}
