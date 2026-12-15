package com.volunteerhub.controller;

import com.volunteerhub.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final EventRepository events;
    private final UserRepository users;
    private final RegistrationRepository regs;
    private final FeedbackRepository feedbacks;

    public DashboardController(EventRepository events, UserRepository users,
                               RegistrationRepository regs, FeedbackRepository feedbacks) {
        this.events = events; this.users = users; this.regs = regs; this.feedbacks = feedbacks;
    }

    @GetMapping("/admin/dashboard")    // already admin-only because of /admin/** in SecurityConfig
    public String dashboard(Model model) {
        Double avg = feedbacks.averageRating();
        model.addAttribute("totalEvents", events.count());
        model.addAttribute("totalUsers", users.countByRole("USER"));
        model.addAttribute("totalRegistrations", regs.count());
        model.addAttribute("avgRating", avg == null ? 0.0 : avg);
        model.addAttribute("feedbacks", feedbacks.findAll());
        return "admin/dashboard";
    }
}