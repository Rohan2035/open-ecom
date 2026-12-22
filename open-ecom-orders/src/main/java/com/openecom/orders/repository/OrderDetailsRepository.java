package com.openecom.orders.repository;

import com.openecom.orders.entity.OrderDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderDetailsRepository extends JpaRepository<OrderDetails, Long> {

    @Modifying
    @Query("""
        UPDATE OrderDetails od SET od.status = :status
        WHERE od.orderCode = :orderCode
    """)
    void updateOrderDetails(@Param("status") String status, @Param("orderCode") String orderCode);
}
