package com.korshi.controller;

import com.korshi.exception.ServiceException;
import com.korshi.model.User;
import com.korshi.service.BookingService;
import com.korshi.service.ReviewService;
import com.korshi.web.FormTokenUtil;
import com.korshi.web.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final ReviewService reviewService;

    public BookingController(BookingService bookingService, ReviewService reviewService) {
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @PostMapping("/create")
    public String create(@RequestParam Long itemId,
                          @RequestParam LocalDate startDate,
                          @RequestParam LocalDate endDate,
                          @RequestParam String formToken,
                          HttpSession session, Model model) {
        User renter = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        if (!FormTokenUtil.isValid(session, formToken)) {
            model.addAttribute("error", "This request has already been submitted.");
            return "redirect:/items/" + itemId;
        }
        try {
            var booking = bookingService.createBooking(renter.getUserId(), itemId, startDate, endDate);
            return "redirect:/bookings/mine?created=" + booking.getBookingId();
        } catch (ServiceException e) {
            return "redirect:/items/" + itemId + "?error=" + e.getMessage();
        }
    }

    @GetMapping("/mine")
    public String mine(HttpSession session, Model model) {
        User renter = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        var bookings = bookingService.getByRenter(renter.getUserId());
        var reviewedIds = bookings.stream()
                .filter(b -> reviewService.isReviewed(b.getBookingId()))
                .map(b -> b.getBookingId())
                .collect(java.util.stream.Collectors.toSet());
        model.addAttribute("bookings", bookings);
        model.addAttribute("reviewedIds", reviewedIds);
        return "bookings/mine";
    }

    @GetMapping("/owner")
    public String owner(HttpSession session, Model model) {
        User owner = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        model.addAttribute("bookings", bookingService.getByOwner(owner.getUserId()));
        return "bookings/owner";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id) {
        bookingService.approveBooking(id);
        return "redirect:/bookings/owner";
    }

    @PostMapping("/{id}/return")
    public String markReturned(@PathVariable Long id) {
        bookingService.markReturned(id);
        return "redirect:/bookings/owner";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id) {
        bookingService.cancelBooking(id);
        return "redirect:/bookings/mine";
    }

    @PostMapping("/{id}/review")
    public String leaveReview(@PathVariable Long id, @RequestParam int rating,
                               @RequestParam(required = false) String comment,
                               HttpSession session) {
        User renter = (User) session.getAttribute(SessionKeys.CURRENT_USER);
        reviewService.leaveReview(id, renter.getUserId(), rating, comment);
        return "redirect:/bookings/mine";
    }
}
