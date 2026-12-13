package com.openecom.orders.repository;


import com.openecom.orders.entity.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemsRepository extends JpaRepository<OrderItems, Long> {

    @Query("""
        UPDATE OrderDetails od SET od.status = :status
        WHERE od.orderCode = :orderCode
    """)
    void updateOrderDetails(@Param("status") String status, @Param("orderCode") String orderCode);
}
