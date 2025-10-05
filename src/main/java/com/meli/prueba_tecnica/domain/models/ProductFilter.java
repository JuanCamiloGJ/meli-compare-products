package com.meli.prueba_tecnica.domain.models;

import lombok.Data;

@Data
public class ProductFilter {
    private String search;
    private Long minPrice;
    private Long maxPrice;
    private String brand;
    private String cpu;
    private String ram;
    private String sort;
    private int page = 1;
    private int size = 20;
}
