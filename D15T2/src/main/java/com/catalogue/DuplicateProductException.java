package com.catalogue;

public class DuplicateProductException extends RuntimeException {
    public DuplicateProductException(String sku) {
        super("A product with sku " + sku + " already exists");
    }
}
