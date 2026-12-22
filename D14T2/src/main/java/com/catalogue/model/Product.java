package com.catalogue.model;

import java.math.BigDecimal;

public record Product(String id, String name, String category, BigDecimal price, int stock) {}
