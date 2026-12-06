package com.rohan.openecominventory.repository;

import com.openecom.events.OrderItemsEventDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;

@Repository
public class InventoryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public int[] updateInventory(List<OrderItemsEventDTO> itemsList) {
        String sql = """
            update product_stocks ps
                set
                    ps.product_quantity = ps.product_quantity - ?,
                    ps.product_reserved_quantity = ps.product_reserved_quantity + ?
            where
                ps.product_quantity > ?
                and ps.product_id = ?;
        """;

        return jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {

            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                var item = itemsList.get(i);
                ps.setLong(1, item.getProductQuantity());
                ps.setLong(2, item.getProductQuantity());
                ps.setLong(3, item.getProductQuantity());
                ps.setLong(4, item.getProductId());
            }

            @Override
            public int getBatchSize() {
                return itemsList.size();
            }
        });
    }

    public int[] releaseReservedItems(List<OrderItemsEventDTO> items) {
        String sql = """
            update product_stocks ps
                set
                    ps.product_reserved_quantity = ps.product_reserved_quantity - ?
            where
                ps.product_id = ?;
        """;

        return jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {

            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                var item = items.get(i);
                ps.setLong(1, item.getProductQuantity());
                ps.setLong(2, item.getProductId());
            }

            @Override
            public int getBatchSize() {
                return items.size();
            }
        });
    }
}