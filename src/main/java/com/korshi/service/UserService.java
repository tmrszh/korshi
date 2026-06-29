package com.korshi.service;

import com.korshi.model.User;
import com.korshi.model.enums.Role;

import java.util.List;

public interface UserService {

    /**
     * Registers a new user, hashing the supplied raw password before persisting it.
     *
     * @param email      unique email used as login
     * @param rawPassword plain-text password to be hashed
     * @param fullName   display name
     * @param phone      contact phone number, may be null
     * @param role       requested role (RENTER or OWNER)
     * @param locale     preferred UI locale, e.g. "en" or "ru"
     * @return the persisted user with a generated id
     * @throws com.korshi.exception.ServiceException if the email is already registered
     */
    User register(String email, String rawPassword, String fullName, String phone, Role role, String locale);

    /**
     * Authenticates a user by email and raw password.
     *
     * @param email       login email
     * @param rawPassword plain-text password to verify against the stored hash
     * @return the authenticated user
     * @throws com.korshi.exception.AuthenticationException if credentials are invalid or the account is blocked
     */
    User login(String email, String rawPassword);

    List<User> findAll(int page, int pageSize);

    long countAll();

    void blockUser(Long userId, boolean blocked);
}
