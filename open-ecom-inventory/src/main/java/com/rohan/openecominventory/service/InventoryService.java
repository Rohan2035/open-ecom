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

        int[] rowsUpdated = inventoryRepository.updateInventory(event.getOrderList());

        for(int i : rowsUpdated) {
            log.info("Row: {}", i);
        }
    }
}
