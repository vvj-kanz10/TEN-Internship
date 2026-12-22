package com.catalogue.service;

import java.math.BigDecimal;

/** The query parameters of GET /api/products. Null filters mean "no filter". */
public record SearchQuery(String category, String q, BigDecimal minPrice, BigDecimal maxPrice,
                          String sort, int page, int size) {}
