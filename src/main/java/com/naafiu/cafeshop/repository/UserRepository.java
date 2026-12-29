package com.naafiu.cafeshop.repository;

import com.naafiu.cafeshop.model.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    void save(User user);
}
