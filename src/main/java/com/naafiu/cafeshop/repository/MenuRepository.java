package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.MenuItem;
import java.util.List;
import java.util.Optional;

public interface MenuRepository {
    List<MenuItem> findAll();
    Optional<MenuItem> findByProductId(String productId);
    void save(MenuItem item);
    boolean deleteByProductId(String productId);
}
