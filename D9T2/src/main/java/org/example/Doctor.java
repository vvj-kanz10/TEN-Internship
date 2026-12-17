package org.example;

public abstract class Doctor extends Person implements Billable {
    protected static final int BASE_FEE = 300;

    protected Doctor(String name) {
        super(name);
    }
}
