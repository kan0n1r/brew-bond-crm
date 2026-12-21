package com.acme.coffeshop;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

final class CartCookie {
    static final String NAME = "saved_cart";
    private static final int MAX_AGE_SECONDS = 30 * 24 * 60 * 60;

    private CartCookie() {
    }

    @SuppressWarnings("unchecked")
    static Map<Integer, Integer> read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (NAME.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isEmpty()) {
                byte[] data = Base64.getUrlDecoder().decode(cookie.getValue());
                try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(data))) {
                    Object value = input.readObject();
                    if (value instanceof Map) {
                        return new HashMap<>((Map<Integer, Integer>) value);
                    }
                } catch (IOException | ClassNotFoundException | ClassCastException exception) {
                    return null;
                }
            }
        }
        return null;
    }

    static void write(HttpServletRequest request, HttpServletResponse response, Map<Integer, Integer> cart)
            throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(buffer)) {
            output.writeObject(new HashMap<>(cart));
        }
        Cookie cookie = new Cookie(NAME, Base64.getUrlEncoder().withoutPadding().encodeToString(buffer.toByteArray()));
        cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        cookie.setHttpOnly(true);
        cookie.setMaxAge(cart.isEmpty() ? 0 : MAX_AGE_SECONDS);
        response.addCookie(cookie);
    }
}
