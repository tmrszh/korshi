package com.korshi.service;

import com.korshi.dao.UserDao;
import com.korshi.exception.AuthenticationException;
import com.korshi.exception.NotFoundException;
import com.korshi.exception.ServiceException;
import com.korshi.model.User;
import com.korshi.model.enums.Role;
import com.korshi.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userDao);
    }

    @Test
    void register_savesNewUserWithHashedPassword() {
        when(userDao.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(userDao.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setUserId(1L);
            return u;
        });

        User result = userService.register("alice@example.com", "password123", "Alice", "+1000", Role.RENTER, "en");

        assertEquals(1L, result.getUserId());
        assertNotEquals("password123", result.getPasswordHash());
        verify(userDao).save(any(User.class));
    }

    @Test
    void register_throwsWhenEmailAlreadyRegistered() {
        when(userDao.findByEmail("alice@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(ServiceException.class, () ->
                userService.register("alice@example.com", "password123", "Alice", null, Role.RENTER, "en"));
        verify(userDao, never()).save(any());
    }

    @Test
    void login_succeedsWithCorrectPassword() {
        User stored = new User();
        stored.setEmail("alice@example.com");
        stored.setPasswordHash(at.favre.lib.crypto.bcrypt.BCrypt.withDefaults()
                .hashToString(10, "password123".toCharArray()));
        when(userDao.findByEmail("alice@example.com")).thenReturn(Optional.of(stored));

        User result = userService.login("alice@example.com", "password123");

        assertEquals("alice@example.com", result.getEmail());
    }

    @Test
    void login_rejectsWrongPassword() {
        User stored = new User();
        stored.setEmail("alice@example.com");
        stored.setPasswordHash(at.favre.lib.crypto.bcrypt.BCrypt.withDefaults()
                .hashToString(10, "password123".toCharArray()));
        when(userDao.findByEmail("alice@example.com")).thenReturn(Optional.of(stored));

        assertThrows(AuthenticationException.class, () -> userService.login("alice@example.com", "wrong"));
    }

    @Test
    void login_rejectsBlockedUser() {
        User stored = new User();
        stored.setEmail("alice@example.com");
        stored.setBlocked(true);
        when(userDao.findByEmail("alice@example.com")).thenReturn(Optional.of(stored));

        assertThrows(AuthenticationException.class, () -> userService.login("alice@example.com", "password123"));
    }

    @Test
    void login_rejectsUnknownEmail() {
        when(userDao.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> userService.login("ghost@example.com", "password123"));
    }

    @Test
    void blockUser_throwsWhenUserMissing() {
        when(userDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> userService.blockUser(99L, true));
    }
}
