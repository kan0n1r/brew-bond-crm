package com.acme.coffeshop;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.util.Map;
import java.util.TreeMap;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public final class StatusServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        boolean diagnostics = Boolean.parseBoolean(getServletContext().getInitParameter("diagnostics"));
        response.setContentType("text/plain; charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("status=UP");
        out.println("uptimeMs=" + ManagementFactory.getRuntimeMXBean().getUptime());
        out.println("javaVersion=" + System.getProperty("java.version"));
        out.println("server=" + getServletContext().getServerInfo());
        if (diagnostics) {
            out.println();
            out.println("[environment]");
            for (Map.Entry<String, String> entry : new TreeMap<>(System.getenv()).entrySet()) {
                out.println(entry.getKey() + "=" + entry.getValue());
            }
            out.println();
            out.println("[system]");
            for (Map.Entry<Object, Object> entry : new TreeMap<>(System.getProperties()).entrySet()) {
                out.println(entry.getKey() + "=" + entry.getValue());
            }
        }
    }
}
