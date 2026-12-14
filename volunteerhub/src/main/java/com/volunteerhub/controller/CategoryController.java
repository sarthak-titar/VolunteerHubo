package com.volunteerhub.controller;

import com.volunteerhub.model.Category;
import com.volunteerhub.repository.CategoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {
    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) { this.categories = categories; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("category", new Category());
        return "admin/categories";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("category", categories.findById(id).orElseThrow());
        return "admin/categories";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id, @RequestParam String name) {
        Category c = (id == null) ? new Category() : categories.findById(id).orElseThrow();
        c.setName(name);
        categories.save(c);
        return "redirect:/admin/categories";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        Category c = categories.findById(id).orElseThrow();
        if (!c.getEvents().isEmpty()) {                       // cannot delete a category in use
            ra.addFlashAttribute("error", "Cannot delete: this category has events.");
        } else {
            categories.delete(c);
        }
        return "redirect:/admin/categories";
    }
}