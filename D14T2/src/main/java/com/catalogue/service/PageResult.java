package com.catalogue.service;

import com.catalogue.model.Product;
import java.util.List;

public record PageResult(List<Product> items, int page, int size, int total) {}
