package com.openecom.orders.repository;


import com.openecom.orders.entity.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemsRepository extends JpaRepository<OrderItems, Long> {

    @Modifying
    @Query("""
        UPDATE OrderItems oi SET oi.outOfStock = true
        WHERE oi.orderCode = :orderCode
    """)
    int updateOrderItemStatus(@Param("orderCode") String orderCode);
}
