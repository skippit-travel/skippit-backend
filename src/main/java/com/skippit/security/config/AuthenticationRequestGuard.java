package com.skippit.security.config;

import com.skippit.security.utils.AccessTokenUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.regex.Pattern;

public class AuthenticationRequestGuard extends OncePerRequestFilter {
    public static final String MARKER_HEADER = "X-Skippit-Request";
    private static final String AUTHENTICATION_ROOT = "/authentication";
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private static final UrlPathHelper PATH_HELPER = new UrlPathHelper();
    private static final Pattern LOCALHOST_ORIGIN = Pattern.compile("http://localhost:\\d{1,5}");

    private final Set<String> allowedOrigins;
    private final boolean allowAnyLocalhostPort;

    public AuthenticationRequestGuard(Collection<String> allowedOrigins, boolean allowAnyLocalhostPort) {
        this.allowedOrigins = Set.copyOf(allowedOrigins);
        this.allowAnyLocalhostPort = allowAnyLocalhostPort;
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
        boolean nativeWithoutCookies = AccessTokenUtils.isNativeClient(request) && request.getHeader(HttpHeaders.COOKIE) == null;
        boolean trusted = nativeWithoutCookies || origin != null && (allowedOrigins.contains(origin)
                || allowAnyLocalhostPort && LOCALHOST_ORIGIN.matcher(origin).matches());
        if (!marked || !trusted) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        chain.doFilter(request, response);
    }
}
