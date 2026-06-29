package com.korshi.controller;

import com.korshi.service.BookingService;
import com.korshi.service.ItemService;
import com.korshi.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final int PAGE_SIZE = 10;

    private final UserService userService;
    private final ItemService itemService;
    private final BookingService bookingService;

    public AdminController(UserService userService, ItemService itemService, BookingService bookingService) {
        this.userService = userService;
        this.itemService = itemService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.countAll());
        model.addAttribute("totalItems", itemService.countItems(null));
        model.addAttribute("totalBookings", bookingService.countAllBookings());
        model.addAttribute("mostRequested", bookingService.getMostRequestedItems(5));
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("users", userService.findAll(page, PAGE_SIZE));
        long total = userService.countAll();
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", (int) Math.max(1, Math.ceil(total / (double) PAGE_SIZE)));
        return "admin/users";
    }

    @PostMapping("/users/{id}/block")
    public String block(@PathVariable Long id) {
        userService.blockUser(id, true);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unblock")
    public String unblock(@PathVariable Long id) {
        userService.blockUser(id, false);
        return "redirect:/admin/users";
    }
}
