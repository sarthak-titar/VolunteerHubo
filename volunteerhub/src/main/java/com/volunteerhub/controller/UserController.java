package com.volunteerhub.controller;
import java.time.LocalDate;
import com.volunteerhub.model.*;
import com.volunteerhub.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class UserController {
    private final EventRepository events;
    private final UserRepository users;
    private final RegistrationRepository regs;

    public UserController(EventRepository events, UserRepository users, RegistrationRepository regs) {
        this.events = events; this.users = users; this.regs = regs;
    }

    @GetMapping("/")
    public String home() { return "redirect:/events"; }

    // View + search events
    @GetMapping("/events")
    public String list(@RequestParam(required = false) String keyword, Authentication auth, Model model) {
        List<Event> list = (keyword == null || keyword.isBlank())
                ? events.findAll()
                : events.findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword, keyword);
        User me = users.findByEmail(auth.getName()).orElseThrow();
        Set<Long> myEventIds = regs.findByUser(me).stream()
                .map(r -> r.getEvent().getId()).collect(Collectors.toSet());
        model.addAttribute("events", list);
        model.addAttribute("myEventIds", myEventIds);
        model.addAttribute("keyword", keyword);
        return "events";
    }

    // Main action: volunteer for an event (with business rules)
    @PostMapping("/events/{id}/register")
    public String register(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User me = users.findByEmail(auth.getName()).orElseThrow();
        Event event = events.findById(id).orElseThrow();

        
        
        
        
        if (event.getEventDate().isBefore(LocalDate.now())) {              // Rule 3: no past events
            ra.addFlashAttribute("error", "This event has already taken place.");
                     // Rule 1: no duplicate
        }else if (regs.existsByUserAndEvent(me, event)) {                       // Rule 1: no duplicate
            ra.addFlashAttribute("error", "You have already registered for this event.");
        } else if (regs.countByEvent(event) >= event.getMaxVolunteers()) { // Rule 2: slot limit
            ra.addFlashAttribute("error", "Sorry, this event is full.");
        } else {
            Registration r = new Registration();
            r.setUser(me);
            r.setEvent(event);
            regs.save(r);
            ra.addFlashAttribute("msg", "Registered successfully for " + event.getTitle());
        }
        
        return "redirect:/events";
    }
    

    // User sees their own records
    @GetMapping("/my-registrations")
    public String mine(Authentication auth, Model model) {
        User me = users.findByEmail(auth.getName()).orElseThrow();
        List<Registration> list = regs.findByUser(me);
        int totalHours = list.stream().filter(Registration::isAttended)
                             .mapToInt(Registration::getHours).sum();
        model.addAttribute("registrations", list);
        model.addAttribute("totalHours", totalHours);
        return "my-registrations";
    }

    @PostMapping("/registrations/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Registration r = regs.findById(id).orElseThrow();
        if (r.getUser().getEmail().equals(auth.getName())&& !r.isAttended()) {   // only own records
            regs.delete(r);
            ra.addFlashAttribute("msg", "Registration cancelled.");
        }
        return "redirect:/my-registrations";
    }
}
