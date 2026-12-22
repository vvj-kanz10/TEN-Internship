package com.catalogue;

import com.catalogue.config.AppConfig;
import com.catalogue.config.ConfigException;
import com.catalogue.model.Product;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.service.CatalogueService;
import com.catalogue.service.LoadResult;
import com.catalogue.util.DataGenerator;
import com.catalogue.util.Stopwatch;
import com.catalogue.validation.ProductValidator;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * D14T1 - Collections Framework entry point.
 * Exit codes: 0 = ok, 1 = bad config/arguments, 2 = unexpected failure.
 */
public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.exit(run(args));
    }

    static int run(String[] args) {
        try {
            AppConfig cfg = AppConfig.load();
            int count = cfg.getInt("catalogue.record.count", 10000, 1, 1_000_000);
            long seed = cfg.getLong("catalogue.random.seed", 42, 0, Long.MAX_VALUE);
            int maxName = cfg.getInt("catalogue.max.name.length", 100, 1, 1000);
            int maxPrice = cfg.getInt("catalogue.max.price", 1_000_000, 1, Integer.MAX_VALUE);
            String timingsFile = cfg.getString("catalogue.timings.file", "output/timings.txt");
            String term = cfg.getString("catalogue.demo.search.term", "phone");
            String category = cfg.getString("catalogue.demo.category", "Electronics");

            for (int i = 0; i < args.length; i++) {
                if ("--help".equals(args[i])) {
                    System.out.println("Usage: java -jar catalogue-d14t1.jar [--count N]");
                    return 0;
                } else if ("--count".equals(args[i]) && i + 1 < args.length) {
                    try {
                        count = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        throw new ConfigException("--count needs a whole number");
                    }
                    if (count < 1 || count > 1_000_000) throw new ConfigException("--count must be 1 to 1000000");
                } else {
                    throw new ConfigException("Unknown argument: " + args[i] + " (try --help)");
                }
            }

            List<String> report = new ArrayList<>();
            report.add("Records requested: " + count);

            Stopwatch sw = Stopwatch.start();
            List<Product> data = DataGenerator.generate(count, seed);
            report.add(String.format("Generate %d products : %.2f ms", count, sw.elapsedMillis()));

            CatalogueService service = new CatalogueService(new InMemoryProductRepository(),
                    new ProductValidator(maxName, BigDecimal.valueOf(maxPrice)));

            sw = Stopwatch.start();
            LoadResult result = service.addAll(data);
            report.add(String.format("Load into catalogue    : %.2f ms (accepted=%d, rejected=%d)",
                    sw.elapsedMillis(), result.accepted(), result.rejected()));

            sw = Stopwatch.start();
            String lookupId = String.format("P%06d", count);
            boolean found = service.findById(lookupId).isPresent();
            report.add(String.format("Lookup by id           : %.3f ms (found=%b)", sw.elapsedMillis(), found));

            sw = Stopwatch.start();
            int inCategory = service.findByCategory(category).size();
            report.add(String.format("Category '%s' : %.3f ms (%d items)", category, sw.elapsedMillis(), inCategory));

            sw = Stopwatch.start();
            int hits = service.searchByName(term).size();
            report.add(String.format("Name search '%s'    : %.3f ms (%d hits)", term, sw.elapsedMillis(), hits));

            sw = Stopwatch.start();
            List<Product> byPrice = service.sortedByPrice();
            report.add(String.format("Sort all by price      : %.3f ms (%d items)", sw.elapsedMillis(), byPrice.size()));

            report.add("Categories             : " + service.categories());

            sw = Stopwatch.start();
            BigDecimal total = service.totalInventoryValue();
            report.add(String.format("Total inventory value  : %.3f ms (%s)", sw.elapsedMillis(), total));

            report.forEach(System.out::println);
            writeReport(Path.of(timingsFile), report);
            return 0;
        } catch (ConfigException e) {
            System.err.println("Configuration error: " + e.getMessage());
            return 1;
        } catch (RuntimeException e) {
            System.err.println("Unexpected failure: " + e.getMessage());
            return 2;
        }
    }

    private static void writeReport(Path file, List<String> lines) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) Files.createDirectories(parent);
            Files.write(file, lines);
            System.out.println("Timings saved to " + file);
        } catch (IOException e) {
            System.err.println("Warning: could not write timings file: " + e.getMessage());
        }
    }
}
