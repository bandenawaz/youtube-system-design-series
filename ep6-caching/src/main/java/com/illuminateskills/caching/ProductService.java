package com.illuminateskills.caching;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Cache-aside, the Spring way.
 * Read:  look in the "products" cache first; only on a miss does the method run and hit the database.
 * Write: update the database, then delete the cached copy so the next read fetches the new price.
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Cacheable(cacheNames = "products", key = "#id", unless = "#result == null")
    public Product getProduct(String id) {
        return repository.findById(id);
    }

    @CacheEvict(cacheNames = "products", key = "#id")
    public Product changePrice(String id, int newPrice) {
        return repository.updatePrice(id, newPrice);
    }

    /** Money path: never trust the cache, always read the database. */
    public Product priceForCheckout(String id) {
        return repository.findById(id);
    }
}
