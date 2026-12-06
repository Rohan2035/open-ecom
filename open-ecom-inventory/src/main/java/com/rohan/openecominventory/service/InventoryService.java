package com.rohan.openecominventory.service;

import com.openecom.constants.KafkaConstants;
import com.openecom.events.OrderCreatedEvent;
import com.openecom.events.OrderItemsEventDTO;
import com.rohan.openecominventory.repository.InventoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InventoryService {

    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Transactional
    @KafkaListener(
            topics = KafkaConstants.ORDER_CREATED_TOPIC,
            groupId = KafkaConstants.INVENTORY_SERVICE_GROUP
    )
    public void reserveInventory(OrderCreatedEvent event) {
        log.info("<=== Message received: {} ===>", event.getOrderCode());

        var items = event.getOrderList()
                .stream()
                .sorted(Comparator.comparingLong(OrderItemsEventDTO::getProductId))
                .collect(Collectors.toList());

        log.info("Items for order code {} is reserved", event.getOrderCode());
        log.info("Checking availability for order code {}", event.getOrderCode());
        int[] rowsUpdated = inventoryRepository.updateInventory(items);

        List<Long> outOfStock = new ArrayList<>();
        for(int i = 0; i < rowsUpdated.length; i ++) {
            if(rowsUpdated[i] == 0) {
                log.info("{} out of stock for order code {}", items.get(i), event.getOrderCode());
                outOfStock.add(items.get(i).getProductId());
            }
        }

        if(!outOfStock.isEmpty()) {
            log.info("Releasing reserved items back to the inventory for orderCode {}", event.getOrderCode());
            // Publish Kafka event to OrderService that orderIs out of stock after commit
            // throw exception to perform a rollback
        }

        log.info("Availability check for orderCode {} is successfull, heading to payment page", event.getOrderCode());
        // Publish Kafka for payments use a different method
    }

}
