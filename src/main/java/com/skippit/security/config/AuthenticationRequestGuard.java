package com.skippit.security.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UrlPathHelper;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Rejects authentication mutations (anything but GET, HEAD and OPTIONS under /authentication)
 * that do not come from a trusted frontend. The request must carry the X-Skippit-Request marker,
 * which ordinary HTML forms cannot send, and an exact allowed source origin: the Origin header
 * when present, otherwise the origin of the Referer. Rejected requests never reach a controller,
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
        boolean marked = singleHeader(request, MARKER_HEADER).filter("1"::equals).isPresent();
        boolean trusted = sourceOrigin(request).filter(allowedOrigins::contains).isPresent();
        if (!marked || !trusted) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        chain.doFilter(request, response);
    }

    private static Optional<String> sourceOrigin(HttpServletRequest request) {
        if (request.getHeader("Origin") != null) {
            return singleHeader(request, "Origin").filter(origin -> !origin.equals("null"));
        }
        return singleHeader(request, "Referer").flatMap(AuthenticationRequestGuard::originOf);
    }

    private static Optional<String> originOf(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null || uri.getHost() == null || uri.getRawUserInfo() != null) return Optional.empty();
            scheme = scheme.toLowerCase(Locale.ROOT);
            if (!scheme.equals("http") && !scheme.equals("https")) return Optional.empty();
            String port = uri.getPort() == -1 ? "" : ":" + uri.getPort();
            return Optional.of(scheme + "://" + uri.getHost().toLowerCase(Locale.ROOT) + port);
        } catch (URISyntaxException e) {
            // A malformed Referer is an untrusted source, not a server error.
            return Optional.empty();
        }
    }

    private static Optional<String> singleHeader(HttpServletRequest request, String name) {
        List<String> values = Collections.list(request.getHeaders(name));
        return values.size() == 1 ? Optional.of(values.get(0)) : Optional.empty();
    }
}
