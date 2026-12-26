package com.delivery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        try {
            Path settings = Path.of(args.length > 0 ? args[0] : "config/application.properties");
            String report = run(Config.load(settings));
            System.out.print(report);
            Files.createDirectories(Path.of("output"));
            Files.writeString(Path.of("output/timings.txt"), report);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Could not save timings: " + e.getMessage());
            System.exit(2);
        }
    }

    static String run(Config config) {
        int count = config.recordCount();
        List<Order> data = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            double amount = Math.min(100 + (i * 37) % 900, config.maxAmount());
            data.add(new Order(String.format("ORD-%07d", i), "Customer " + (i % 500), amount, Status.PLACED));
        }
        OrderRepository repo = new OrderRepository(config.maxAmount());
        StringBuilder out = new StringBuilder();

        long t = System.nanoTime();
        repo.addAll(data);
        t = line(out, "Add all", t);
        for (Order o : data) repo.get(o.id());
        t = line(out, "Look up every id", t);
        for (int i = 0; i < Math.min(1000, count); i++) repo.move(data.get(i).id(), Status.PREPARING);
        t = line(out, "Move up to 1,000 orders", t);
        int preparing = repo.withStatus(Status.PREPARING).size();
        t = line(out, "Find by status", t);
        repo.ofCustomer("Customer 7");
        t = line(out, "Find by customer", t);
        repo.top(10);
        line(out, "Top 10 by amount", t);

        out.append("Orders: ").append(repo.size()).append(", preparing: ").append(preparing)
           .append(System.lineSeparator());
        return out.toString();
    }

    private static long line(StringBuilder out, String step, long start) {
        out.append(String.format(Locale.ROOT, "%s: %.2f ms%n", step, (System.nanoTime() - start) / 1e6));
        return System.nanoTime();
    }
}
