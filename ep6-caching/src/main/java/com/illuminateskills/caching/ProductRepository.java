package com.illuminateskills.caching;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stands in for the real database. Every read waits 500 ms on purpose,
 * so a cache miss is easy to see on screen.
 */
@Repository
public class ProductRepository {

    private static final Logger log = LoggerFactory.getLogger(ProductRepository.class);
    private static final long DB_DELAY_MS = 500;

    private final Map<String, Product> table = new ConcurrentHashMap<>(Map.of(
            "phone-x", new Product("phone-x", "Phone X", 20000),
            "earbuds", new Product("earbuds", "Earbuds Pro", 3000)));

    public Product findById(String id) {
        log.info("DATABASE read for {} (slow on purpose: {} ms)", id, DB_DELAY_MS);
        sleep(DB_DELAY_MS);
        Product p = table.get(id);
        return p == null ? null : new Product(p.getId(), p.getName(), p.getPrice());
    }

    public Product updatePrice(String id, int newPrice) {
        log.info("DATABASE write: {} price -> {}", id, newPrice);
        Product p = table.get(id);
        if (p == null) return null;
        p.setPrice(newPrice);
        return new Product(p.getId(), p.getName(), p.getPrice());
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
