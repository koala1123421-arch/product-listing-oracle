package com.productlisting.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * Bound to the filter form in the Thymeleaf template via th:object.
 * Spring MVC populates this from query parameters on GET requests.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FilterForm {

    private String category;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String search;

    /** price | name | stock | category */
    @Builder.Default
    private String sortBy = "price";

    /** asc | desc */
    @Builder.Default
    private String sortDir = "asc";

    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 12;
}
