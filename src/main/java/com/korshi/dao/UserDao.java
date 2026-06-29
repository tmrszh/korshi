package com.korshi.dao;

import com.korshi.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    User save(User user);

    Optional<User> findById(Long userId);

    Optional<User> findByEmail(String email);

    List<User> findAll(int offset, int limit);

    long count();

    void update(User user);

    void delete(Long userId);
}
