package org.example;

public class GeneralPhysician extends Doctor {
    public GeneralPhysician(String name) {
        super(name);
    }

    @Override
    public int consultationFee() {
        return BASE_FEE;
    }

    @Override
    public String describe() {
        return "Dr. " + getName() + " (General Physician)";
    }
}
