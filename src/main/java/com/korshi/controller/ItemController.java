package com.korshi.controller;

import com.korshi.model.Item;
import com.korshi.model.User;
import com.korshi.service.BookingService;
import com.korshi.service.ItemService;
import com.korshi.service.ReviewService;
import com.korshi.util.ImageStorageService;
import com.korshi.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/items")
public class ItemController {

    private static final int PAGE_SIZE = 6;
    private static final int SIDEBAR_TRENDING_LIMIT = 4;

    private final ItemService itemService;
    private final ReviewService reviewService;
    private final ImageStorageService imageStorageService;
    private final BookingService bookingService;

    public ItemController(ItemService itemService, ReviewService reviewService,
                           ImageStorageService imageStorageService, BookingService bookingService) {
        this.itemService = itemService;
        this.reviewService = reviewService;
        this.imageStorageService = imageStorageService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") int page,
                        @RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) String q,
                        Model model) {
        List<Item> items = itemService.search(q, categoryId, page, PAGE_SIZE);
        long total = itemService.countSearch(q, categoryId);
        int totalPages = (int) Math.max(1, Math.ceil(total / (double) PAGE_SIZE));

        model.addAttribute("items", items);
        model.addAttribute("categories", itemService.getCategories());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("q", q);
        model.addAttribute("topItems", bookingService.getMostRequestedItems(SIDEBAR_TRENDING_LIMIT));
        return "items/list";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, HttpSession session) {
        model.addAttribute("item", itemService.getItem(id));
        model.addAttribute("copies", itemService.getCopies(id));
        model.addAttribute("reviews", reviewService.getByItem(id));
        model.addAttribute("averageRating", reviewService.getAverageRating(id));
        model.addAttribute("formToken", com.korshi.web.FormTokenUtil.generate(session));
        return "items/view";
    }

    @GetMapping("/manage/new")
    public String createForm(Model model) {
        model.addAttribute("categories", itemService.getCategories());
        return "items/form";
    }

    @PostMapping("/manage/new")
    public String create(@RequestParam Long categoryId, @RequestParam String title,
                          @RequestParam String description, @RequestParam BigDecimal pricePerDay,
                          @RequestParam BigDecimal depositAmount, @RequestParam String inventoryNumbers,
                          @RequestParam(value = "image", required = false) MultipartFile image,
                          HttpSession session) {
        User owner = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        List<String> numbers = Arrays.stream(inventoryNumbers.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
        String imagePath = imageStorageService.store(image);
        Item item = itemService.createItem(owner.getUserId(), categoryId, title, description,
                pricePerDay, depositAmount, numbers, imagePath);
        return "redirect:/items/" + item.getItemId();
    }

    @GetMapping("/manage/mine")
    public String myItems(HttpSession session, Model model) {
        User owner = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        model.addAttribute("items", itemService.getByOwner(owner.getUserId()));
        return "items/mine";
    }
}
