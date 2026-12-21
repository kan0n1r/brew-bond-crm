package com.acme.coffeshop;

import java.io.IOException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class CheckoutServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        java.util.Map<Integer, Integer> cart = CartServlet.cart(request);
        if (cart.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Your cart is empty.");
            return;
        }
        cart.clear();
        CartCookie.write(request, response, cart);
        response.sendRedirect(request.getContextPath() + "/?checkout=complete");
    }
}
