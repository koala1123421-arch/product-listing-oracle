package com.productlisting.controller;

import com.productlisting.dto.FilterForm;
import com.productlisting.dto.ProductRequest;
import com.productlisting.model.Product;
import com.productlisting.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    /* ─── Helper: add shared sidebar data to model ─── */
    private void addSidebarData(Model model) {
        model.addAttribute("allCategories", service.getAllCategories());
        model.addAttribute("globalMinPrice", service.getGlobalMinPrice());
        model.addAttribute("globalMaxPrice", service.getGlobalMaxPrice());
    }

    /* ─── LIST with filters ─── */
    @GetMapping("/")
    public String listProducts(FilterForm filter, Model model) {
        // Defaults
        if (filter.getSortBy() == null || filter.getSortBy().isBlank()) filter.setSortBy("price");
        if (filter.getSortDir() == null || filter.getSortDir().isBlank()) filter.setSortDir("asc");
        if (filter.getSize() == 0) filter.setSize(12);

        Page<Product> page = service.getProducts(filter);

        model.addAttribute("filter", filter);
        model.addAttribute("products", page.getContent());
        model.addAttribute("currentPage", page.getNumber());
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalElements", page.getTotalElements());
        model.addAttribute("hasNext", page.hasNext());
        model.addAttribute("hasPrevious", page.hasPrevious());

        // Page number range for pagination bar (show up to 5 pages)
        int start = Math.max(0, page.getNumber() - 2);
        int end   = Math.min(page.getTotalPages() - 1, page.getNumber() + 2);
        model.addAttribute("pageStart", start);
        model.addAttribute("pageEnd", end);

        addSidebarData(model);
        return "products/index";
    }

    /* ─── SHOW add form ─── */
    @GetMapping("/products/new")
    public String showAddForm(Model model) {
        model.addAttribute("productRequest", new ProductRequest());
        model.addAttribute("categories", service.getAllCategories());
        model.addAttribute("editMode", false);
        return "products/form";
    }

    /* ─── PROCESS add form ─── */
    @PostMapping("/products")
    public String addProduct(@Valid @ModelAttribute("productRequest") ProductRequest req,
                             BindingResult result,
                             Model model,
                             RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", service.getAllCategories());
            model.addAttribute("editMode", false);
            return "products/form";
        }
        service.save(req);
        ra.addFlashAttribute("successMsg", "Product \"" + req.getName() + "\" added successfully!");
        return "redirect:/";
    }

    /* ─── SHOW edit form ─── */
    @GetMapping("/products/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product p = service.getById(id);
        ProductRequest req = new ProductRequest();
        req.setName(p.getName());
        req.setPrice(p.getPrice());
        req.setCategory(p.getCategory());
        req.setDescription(p.getDescription());
        req.setStock(p.getStock());

        model.addAttribute("productRequest", req);
        model.addAttribute("productId", id);
        model.addAttribute("categories", service.getAllCategories());
        model.addAttribute("editMode", true);
        return "products/form";
    }

    /* ─── PROCESS edit form ─── */
    @PostMapping("/products/{id}/edit")
    public String updateProduct(@PathVariable Long id,
                                @Valid @ModelAttribute("productRequest") ProductRequest req,
                                BindingResult result,
                                Model model,
                                RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("categories", service.getAllCategories());
            model.addAttribute("editMode", true);
            return "products/form";
        }
        service.update(id, req);
        ra.addFlashAttribute("successMsg", "Product updated successfully!");
        return "redirect:/";
    }

    /* ─── DELETE ─── */
    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("successMsg", "Product deleted.");
        return "redirect:/";
    }
}
