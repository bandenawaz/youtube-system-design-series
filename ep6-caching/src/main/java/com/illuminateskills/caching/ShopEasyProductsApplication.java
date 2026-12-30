package com.illuminateskills.caching;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ShopEasyProductsApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopEasyProductsApplication.class, args);
    }
}
