package com.korshi.controller;

import com.korshi.exception.AuthenticationException;
import com.korshi.exception.ServiceException;
import com.korshi.model.User;
import com.korshi.model.enums.Role;
import com.korshi.service.UserService;
import com.korshi.web.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("roles", new Role[]{Role.RENTER, Role.OWNER});
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email, @RequestParam String password,
                            @RequestParam String fullName, @RequestParam(required = false) String phone,
                            @RequestParam Role role, @RequestParam(defaultValue = "en") String locale,
                            Model model) {
        try {
            userService.register(email, password, fullName, phone, role, locale);
            return "redirect:/auth/login";
        } catch (ServiceException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("roles", new Role[]{Role.RENTER, Role.OWNER});
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                         HttpServletRequest request, Model model) {
        try {
            User user = userService.login(email, password);
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionKeys.CURRENT_USER, user);
            return "redirect:/items";
        } catch (AuthenticationException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/auth/login";
    }
}
