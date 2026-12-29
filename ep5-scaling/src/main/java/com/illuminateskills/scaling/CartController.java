package com.illuminateskills.scaling;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * A tiny ShopEasy cart. The cart lives in the HTTP session.
 * Where that session lives (this server's memory, or Redis) is decided by
 * SESSION_STORE, not by this code. That is the whole point of Episode 5.
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    private static final String CART = "cart";

    @Value("${app.server-name}")
    private String serverName;

    @Value("${app.session-store}")
    private String sessionStore;

    /** Add a product to the cart. Creates the session if there isn't one yet. */
    @PostMapping("/items")
    public CartView add(@RequestParam String product, HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        List<String> items = itemsOf(session);
        items.add(product);
        session.setAttribute(CART, items);   // set it again so the change is saved
        return view(items);
    }

    /** Show the cart. Never creates a session: a server that doesn't know you shows an empty cart. */
    @GetMapping
    public CartView show(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return view(session == null ? new ArrayList<>() : itemsOf(session));
    }

    @SuppressWarnings("unchecked")
    private List<String> itemsOf(HttpSession session) {
        Object stored = session.getAttribute(CART);
        return stored == null ? new ArrayList<>() : new ArrayList<>((List<String>) stored);
    }

    private CartView view(List<String> items) {
        return new CartView(serverName, sessionStore, items.size(), items);
    }

    public record CartView(String server, String sessionStore, int count, List<String> items) {}
}
