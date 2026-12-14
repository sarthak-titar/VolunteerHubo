package com.volunteerhub.controller;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import com.volunteerhub.model.Category;
import com.volunteerhub.model.Event;
import com.volunteerhub.repository.CategoryRepository;
import com.volunteerhub.repository.EventRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// All /admin/** URLs are restricted to ROLE_ADMIN in SecurityConfig
@Controller
@RequestMapping("/admin/events")
public class AdminController {
    private final EventRepository events;
    private final CategoryRepository categories;

    public AdminController(EventRepository events, CategoryRepository categories) {
        this.events = events; this.categories = categories;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("events", events.findAll());
        return "admin/events";
    }

    @GetMapping("/new")
    public String addForm(Model model) {
        Event e = new Event();
        e.setCategory(new Category());
        model.addAttribute("event", e);
        model.addAttribute("categories", categories.findAll());
        return "admin/event-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("event", events.findById(id).orElseThrow());
        model.addAttribute("categories", categories.findAll());
        return "admin/event-form";
    }

    // used for both add and edit (id present = edit)
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Event event, BindingResult result, Model model) {
        if (result.hasErrors()) {                                   // show the form again with messages
            model.addAttribute("categories", categories.findAll());
            return "admin/event-form";
        }
        event.setCategory(categories.findById(event.getCategory().getId()).orElseThrow());
        events.save(event);
        return "redirect:/admin/events";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        events.deleteById(id);
        return "redirect:/admin/events";
    }
 // Admin sees who registered for an event
    @GetMapping("/{id}/volunteers")
    public String volunteers(@PathVariable Long id, Model model) {

        model.addAttribute(
            "event",
            events.findById(id).orElseThrow()
        );

        return "admin/volunteers";
    }
}
