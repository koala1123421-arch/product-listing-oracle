package com.productlisting.service;

import com.productlisting.dto.FilterForm;
import com.productlisting.dto.ProductRequest;
import com.productlisting.model.Product;
import com.productlisting.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repo;

    public Page<Product> getProducts(FilterForm f) {
        String sortField = switch (f.getSortBy() == null ? "price" : f.getSortBy()) {
            case "name"     -> "name";
            case "category" -> "category";
            case "stock"    -> "stock";
            default         -> "price";
        };

        Sort sort = "desc".equalsIgnoreCase(f.getSortDir())
                ? Sort.by(sortField).descending()
                : Sort.by(sortField).ascending();

        Pageable pageable = PageRequest.of(f.getPage(), f.getSize(), sort);

        String cat    = (f.getCategory() == null || f.getCategory().isBlank()) ? null : f.getCategory().trim();
        String search = (f.getSearch()   == null || f.getSearch().isBlank())   ? null : f.getSearch().trim();

        return repo.findWithFilters(cat, f.getMinPrice(), f.getMaxPrice(), search, pageable);
    }

    public Product getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found: " + id));
    }

    public void save(ProductRequest req) {
        Product p = Product.builder()
                .name(req.getName().trim())
                .price(req.getPrice())
                .category(req.getCategory().trim())
                .description(req.getDescription())
                .stock(req.getStock() != null ? req.getStock() : 0)
                .build();
        repo.save(p);
    }

    public void update(Long id, ProductRequest req) {
        Product p = getById(id);
        p.setName(req.getName().trim());
        p.setPrice(req.getPrice());
        p.setCategory(req.getCategory().trim());
        p.setDescription(req.getDescription());
        if (req.getStock() != null) p.setStock(req.getStock());
        repo.save(p);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NoSuchElementException("Product not found: " + id);
        repo.deleteById(id);
    }

    public List<String> getAllCategories() {
        return repo.findAllCategories();
    }

    public BigDecimal getGlobalMinPrice() {
        Object[] r = repo.findPriceRange();
        return r[0] != null ? (BigDecimal) r[0] : BigDecimal.ZERO;
    }

    public BigDecimal getGlobalMaxPrice() {
        Object[] r = repo.findPriceRange();
        return r[1] != null ? (BigDecimal) r[1] : new BigDecimal("200000");
    }
}
