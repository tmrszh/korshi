package com.korshi.service.impl;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.korshi.dao.UserDao;
import com.korshi.exception.AuthenticationException;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import com.korshi.model.User;
import com.korshi.model.enums.Role;
import com.korshi.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final int BCRYPT_COST = 10;

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User register(String email, String rawPassword, String fullName, String phone, Role role, String locale) {
        if (userDao.findByEmail(email).isPresent()) {
            throw new ServiceException("Email is already registered: " + email);
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(BCrypt.withDefaults().hashToString(BCRYPT_COST, rawPassword.toCharArray()));
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(role);
        user.setLocale(locale == null ? "en" : locale);
        User saved = userDao.save(user);
        log.info("Registered new user {} with role {}", saved.getEmail(), saved.getRole());
        return saved;
    }

    @Override
    public User login(String email, String rawPassword) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));
        if (user.isBlocked()) {
            throw new AuthenticationException("This account has been blocked");
        }
        BCrypt.Result result = BCrypt.verifyer().verify(rawPassword.toCharArray(), user.getPasswordHash());
        if (!result.verified) {
            throw new AuthenticationException("Invalid email or password");
        }
        return user;
    }

    @Override
    public List<User> findAll(int page, int pageSize) {
        int offset = Math.max(0, (page - 1) * pageSize);
        return userDao.findAll(offset, pageSize);
    }

    @Override
    public long countAll() {
        return userDao.count();
    }

    @Override
    public void blockUser(Long userId, boolean blocked) {
        User user = userDao.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
        user.setBlocked(blocked);
        userDao.update(user);
        log.info("User {} blocked={}", userId, blocked);
    }
}
