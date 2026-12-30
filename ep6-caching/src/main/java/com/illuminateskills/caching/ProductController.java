package com.illuminateskills.caching;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService service;
    private final CacheManager cacheManager;

    public ProductController(ProductService service, CacheManager cacheManager) {
        this.service = service;
        this.cacheManager = cacheManager;
    }

    /** Product page read. Reports whether the cache answered, and how long it took. */
    @GetMapping("/products/{id}")
    public ResponseEntity<ProductView> get(@PathVariable String id) {
        long start = System.nanoTime();
        boolean hit = isCached(id);
        Product p = service.getProduct(id);
        long tookMs = (System.nanoTime() - start) / 1_000_000;
        log.info("GET {} -> {} in {} ms", id, hit ? "CACHE HIT" : "CACHE MISS", tookMs);
        if (p == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(new ProductView(p.getId(), p.getName(), p.getPrice(), hit ? "HIT" : "MISS", tookMs));
    }

    /** Admin changes the price: database first, then the cached copy is deleted. */
    @PutMapping("/products/{id}/price")
    public ResponseEntity<Product> changePrice(@PathVariable String id, @RequestParam int value) {
        Product p = service.changePrice(id, value);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    /** Checkout always reads the price from the database. */
    @PostMapping("/checkout/{id}")
    public ResponseEntity<Product> checkout(@PathVariable String id) {
        Product p = service.priceForCheckout(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }

    private boolean isCached(String id) {
        Cache cache = cacheManager.getCache("products");
        return cache != null && cache.get(id) != null;
    }

    public record ProductView(String id, String name, int price, String cache, long tookMs) {}
}
