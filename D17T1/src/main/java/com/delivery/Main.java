package com.delivery;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
        Tracker tracker = new Tracker(config.maxAmount());
        long t0 = System.nanoTime();
        for (int i = 1; i <= config.recordCount(); i++) {
            double amount = Math.min(100 + i % 900, config.maxAmount());
            tracker.add(new Order("ORD-" + i, "Customer " + (i % 500), amount, Status.PLACED));
        }
        long t1 = System.nanoTime();
        for (int i = 1; i <= config.recordCount(); i += 2) tracker.move("ORD-" + i, Status.PREPARING);
        long t2 = System.nanoTime();
        var counts = tracker.countByStatus();
        long t3 = System.nanoTime();
        return String.format(Locale.ROOT,
                "Orders: %d %s%nAdd all: %.2f ms%nUpdate half: %.2f ms%nCount by status: %.2f ms%n",
                tracker.size(), counts, (t1 - t0) / 1e6, (t2 - t1) / 1e6, (t3 - t2) / 1e6);
    }
}
