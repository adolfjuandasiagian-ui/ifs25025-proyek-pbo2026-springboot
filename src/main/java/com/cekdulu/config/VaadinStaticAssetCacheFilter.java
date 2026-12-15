package com.cekdulu.config;

import java.io.IOException;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class VaadinStaticAssetCacheFilter extends OncePerRequestFilter {
    private static final Pattern HASHED_BUILD_ASSET = Pattern.compile(
            "^/VAADIN/build/.+-[A-Za-z0-9_-]{8,}\\.(?:js|css|woff2?|svg)$");
    private static final String IMMUTABLE_CACHE_CONTROL = "public, max-age=31536000, immutable";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        filterChain.doFilter(request, response);

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (response.getStatus() == HttpServletResponse.SC_OK
                && HASHED_BUILD_ASSET.matcher(path).matches()) {
            response.setHeader("Cache-Control", IMMUTABLE_CACHE_CONTROL);
        }
    }
}
