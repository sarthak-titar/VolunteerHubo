package com.volunteerhub.controller;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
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
    private final CategoryRepository categories;

    public UserController(EventRepository events, UserRepository users, RegistrationRepository regs,CategoryRepository categories) {
       // this.events = events; this.users = users; this.regs = regs;
        this.events = events; this.users = users; this.regs = regs; this.categories = categories;

    }

    @GetMapping("/")
    public String home() { return "redirect:/events"; }

    // View + search events
    @GetMapping("/events")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "asc") String order,
                       Authentication auth, Model model) {
        order = order.equals("desc") ? "desc" : "asc";
        Sort sort = Sort.by(order.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, "eventDate");

        List<Event> list = (keyword == null || keyword.isBlank())
                ? events.findAll(sort)
                : events.findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(keyword, keyword, sort);

        if (categoryId != null) {                                   // filter by category
            list = list.stream().filter(e -> e.getCategory().getId().equals(categoryId)).toList();
        }

        User me = users.findByEmail(auth.getName()).orElseThrow();
        Set<Long> myEventIds = regs.findByUser(me).stream()
                .map(r -> r.getEvent().getId()).collect(Collectors.toSet());

        model.addAttribute("events", list);
        model.addAttribute("myEventIds", myEventIds);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("order", order);
        model.addAttribute("today", LocalDate.now());               // used by the Closed badge (Member 3)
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
    
 // Event details page
    @GetMapping("/events/{id}")
    public String details(@PathVariable Long id, Authentication auth, Model model) {
        Event event = events.findById(id).orElseThrow();
        User me = users.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("event", event);
        model.addAttribute("registered", regs.existsByUserAndEvent(me, event));
        model.addAttribute("slotsLeft", event.getMaxVolunteers() - event.getRegistrations().size());
        model.addAttribute("closed", event.getEventDate().isBefore(LocalDate.now()));
        return "event-details";
    }
}
