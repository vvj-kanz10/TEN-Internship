package com.delivery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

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

    static List<Order> generate(Config config) {
        List<Order> orders = new ArrayList<>();
        for (int i = 1; i <= config.recordCount(); i++) {
            String id = "ORD-" + i;
            double amount = Math.min(100 + i % 900, config.maxAmount());
            orders.add(switch (i % 3) {
                case 0 -> new StandardOrder(id, amount);
                case 1 -> new ExpressOrder(id, amount);
                default -> new MemberOrder(id, amount);
            });
        }
        return orders;
    }

    static String run(Config config) {
        long t0 = System.nanoTime();
        List<Order> orders = generate(config);
        long t1 = System.nanoTime();
        double revenue = orders.stream().mapToDouble(Order::total).sum();
        long t2 = System.nanoTime();
        var byType = orders.stream().collect(Collectors.groupingBy(
                o -> o.getClass().getSimpleName(), Collectors.counting()));
        long t3 = System.nanoTime();
        return String.format(Locale.ROOT,
                "Orders: %d %s%nRevenue: %.2f%nCreate: %.2f ms%nPrice all: %.2f ms%nGroup by type: %.2f ms%n",
                orders.size(), byType, revenue, (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6);
    }
}
