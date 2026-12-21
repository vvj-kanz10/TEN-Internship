package com.catalogue;

import com.catalogue.config.AppConfig;
import com.catalogue.config.ConfigException;
import com.catalogue.model.Product;
import com.catalogue.pricing.PriceBreakdown;
import com.catalogue.pricing.PricingRules;
import com.catalogue.pricing.PricingService;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * D13T2 - OOP business hierarchy demo.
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
            int count = cfg.getInt("catalogue.record.count", 5000, 1, 1_000_000);
            long seed = cfg.getLong("catalogue.random.seed", 42, 0, Long.MAX_VALUE);
            int maxName = cfg.getInt("catalogue.max.name.length", 100, 1, 1000);
            int maxPrice = cfg.getInt("catalogue.max.price", 1_000_000, 1, Integer.MAX_VALUE);
            String timingsFile = cfg.getString("catalogue.timings.file", "output/timings.txt");
            PricingRules rules = PricingRules.fromConfig(cfg);

            for (int i = 0; i < args.length; i++) {
                if ("--help".equals(args[i])) {
                    System.out.println("Usage: java -jar catalogue-d13t2.jar [--count N]");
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
            report.add(String.format("Generate %d mixed products : %.2f ms", count, sw.elapsedMillis()));

            CatalogueService service = new CatalogueService(new InMemoryProductRepository(),
                    new ProductValidator(maxName, BigDecimal.valueOf(maxPrice)), new PricingService(rules));

            sw = Stopwatch.start();
            LoadResult result = service.addAll(data);
            report.add(String.format("Load into catalogue       : %.2f ms (accepted=%d, rejected=%d)",
                    sw.elapsedMillis(), result.accepted(), result.rejected()));

            sw = Stopwatch.start();
            var byType = service.stockValueByType();
            report.add(String.format("Stock value by type       : %.2f ms", sw.elapsedMillis()));
            byType.forEach((type, v) -> report.add(String.format("    %-12s %s (%d items)", type, v, service.findByType(type).size())));

            sw = Stopwatch.start();
            BigDecimal customerTotal = service.totalCustomerValue();
            report.add(String.format("Price every product (poly): %.2f ms (sum of one of each = %s)", sw.elapsedMillis(), customerTotal));

            sw = Stopwatch.start();
            int expired = service.expiredGroceries(LocalDate.now()).size();
            report.add(String.format("Find expired groceries    : %.3f ms (%d expired today)", sw.elapsedMillis(), expired));

            String sampleId = String.format("P%06d", 1);
            Product sample = service.findById(sampleId).orElse(null);
            if (sample != null && sample.getStock() > 0) {
                sw = Stopwatch.start();
                PriceBreakdown quote = service.sell(sampleId, 1);
                report.add(String.format("Sell 1 x %s : %.3f ms", sampleId, sw.elapsedMillis()));
                report.add("    " + sample.type() + " -> " + quote);
            }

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
