interface Payable {
    double calculatePay();
}

abstract class Employee implements Payable {
    private final String name;
    private final double baseSalary;

    public Employee(String name, double baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    public String getName() {
        return name;
    }

    protected double getBaseSalary() {
        return baseSalary;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + ": " + name + " | Pay: " + calculatePay();
    }
}

class Manager extends Employee {
    private final double bonus;

    public Manager(String name, double baseSalary, double bonus) {
        super(name, baseSalary);
        this.bonus = bonus;
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + bonus;
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}

class Developer extends Employee {
    private final int overtimeHours;

    public Developer(String name, double baseSalary, int overtimeHours) {
        super(name, baseSalary);
        this.overtimeHours = overtimeHours;
    }

    @Override
    public double calculatePay() {
        return getBaseSalary() + (overtimeHours * 500);
    }

    @Override
    public String getRole() {
        return "Developer";
    }
}

class Intern extends Employee {
    public Intern(String name, double stipend) {
        super(name, stipend);
    }

    @Override
    public double calculatePay() {
        return getBaseSalary();
    }

    @Override
    public String getRole() {
        return "Intern";
    }
}

public class Main {
    public static void main(String[] args) {
        Employee[] team = {
                new Manager("Asha", 80000, 15000),
                new Developer("Ravi", 60000, 10),
                new Intern("Vishnu", 15000)
        };

        double total = 0;
        for (Employee e : team) {
            System.out.println(e);
            total += e.calculatePay();
        }
        System.out.println("Total payroll: " + total);
    }
}