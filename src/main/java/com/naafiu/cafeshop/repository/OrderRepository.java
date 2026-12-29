package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.Order;
import java.util.List;

public interface OrderRepository {
    void save(Order order);
    List<Order> findAll();
}
