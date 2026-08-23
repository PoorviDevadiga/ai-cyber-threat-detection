package com.threatdetect.threat_detection.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_REQUESTS_PER_MINUTE = 20;

    private final Map<String, RequestCounter> requestCounts =
            new ConcurrentHashMap<>();

    private static class RequestCounter {

        AtomicInteger count = new AtomicInteger(0);
        long windowStart = System.currentTimeMillis();
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Only rate-limit authentication endpoints
        if (!path.equals("/auth/login")
                && !path.equals("/auth/register")) {

            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = request.getRemoteAddr();

        RequestCounter counter =
                requestCounts.computeIfAbsent(
                        clientIp,
                        k -> new RequestCounter()
                );

        long now = System.currentTimeMillis();

        synchronized (counter) {

            if (now - counter.windowStart > 60_000) {
                counter.count.set(0);
                counter.windowStart = now;
            }
        }

        int currentCount = counter.count.incrementAndGet();

        if (currentCount > MAX_REQUESTS_PER_MINUTE) {

            response.setStatus(429);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"error\": \"Too many requests. Please try again later.\"}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}