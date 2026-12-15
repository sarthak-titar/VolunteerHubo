package com.volunteerhub.controller;

import com.volunteerhub.model.*;
import com.volunteerhub.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class FeedbackController {
    private final UserRepository users;
    private final EventRepository events;
    private final RegistrationRepository regs;
    private final FeedbackRepository feedbacks;

    public FeedbackController(UserRepository users, EventRepository events,
                              RegistrationRepository regs, FeedbackRepository feedbacks) {
        this.users = users; this.events = events; this.regs = regs; this.feedbacks = feedbacks;
    }

    @GetMapping("/events/{id}/feedback")
    public String form(@PathVariable Long id, Model model) {
        model.addAttribute("event", events.findById(id).orElseThrow());
        return "feedback-form";
    }

    @PostMapping("/events/{id}/feedback")
    public String submit(@PathVariable Long id, @RequestParam int rating,
                         @RequestParam(defaultValue = "") String comment,
                         Authentication auth, RedirectAttributes ra) {
        User me = users.findByEmail(auth.getName()).orElseThrow();
        Event event = events.findById(id).orElseThrow();

        // Rule 1: only volunteers who attended can rate (remove this check if you drop the rule)
        boolean attended = regs.findByUserAndEvent(me, event).map(Registration::isAttended).orElse(false);

        if (!attended) {
            ra.addFlashAttribute("error", "Only volunteers who attended can give feedback.");
        } else if (feedbacks.existsByUserAndEvent(me, event)) {          // Rule 2: one feedback per event
            ra.addFlashAttribute("error", "You have already given feedback for this event.");
        } else if (rating < 1 || rating > 5) {                           // Rule 3: rating 1 to 5
            ra.addFlashAttribute("error", "Rating must be between 1 and 5.");
        } else {
            Feedback f = new Feedback();
            f.setUser(me);
            f.setEvent(event);
            f.setRating(rating);
            f.setComment(comment);
            feedbacks.save(f);
            ra.addFlashAttribute("msg", "Thank you for your feedback!");
        }
        return "redirect:/my-registrations";
    }
}