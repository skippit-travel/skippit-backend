package com.skippit.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;

/**
 * Rejects authentication mutations (anything but GET, HEAD and OPTIONS under /authentication)
 * that do not come from a trusted frontend. The request must carry the X-Skippit-Request marker,
 * which ordinary HTML forms cannot send, and an Origin header from the exact allowed list
 * (browsers send Origin on every non-GET request). Rejected requests never reach a controller,
 * so no refresh cookie or token is created, rotated or revoked.
 */
public class AuthenticationRequestGuard extends OncePerRequestFilter {
    public static final String MARKER_HEADER = "X-Skippit-Request";
    private static final String AUTHENTICATION_ROOT = "/authentication";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final UrlPathHelper PATH_HELPER = new UrlPathHelper();

    private final Set<String> allowedOrigins;

    public AuthenticationRequestGuard(Collection<String> allowedOrigins) {
        this.allowedOrigins = Set.copyOf(allowedOrigins);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = PATH_HELPER.getPathWithinApplication(request);
        boolean authenticationPath = path.equals(AUTHENTICATION_ROOT) || path.startsWith(AUTHENTICATION_ROOT + "/");
        return !authenticationPath || SAFE_METHODS.contains(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        boolean marked = "1".equals(request.getHeader(MARKER_HEADER));
        String origin = request.getHeader("Origin");
        boolean trusted = origin != null && allowedOrigins.contains(origin);
        if (!marked || !trusted) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        chain.doFilter(request, response);
    }
}
