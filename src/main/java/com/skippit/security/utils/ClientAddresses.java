package com.skippit.security.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HexFormat;
import java.util.Optional;

public final class ClientAddresses {
    private static final int IPV6_NETWORK_BYTES = 7;

    private ClientAddresses() {}

    // A private address is a proxy or a developer's machine, not one visitor: a limit on it would be shared by everyone behind it.
    public static Optional<String> findPublic(HttpServletRequest request, String proxyHeader) {
        String value = lastEntry(request, proxyHeader).orElseGet(request::getRemoteAddr);
        try {
            InetAddress address = InetAddress.getByName(value);
            if (isPrivate(address)) {
                return Optional.empty();
            }
            return Optional.of(address instanceof Inet6Address ? networkOf(address) : address.getHostAddress());
        } catch (UnknownHostException e) {
            return Optional.of(value);
        }
    }

    // Only the last entry comes from the proxy: a visitor can put anything in the ones before it.
    private static Optional<String> lastEntry(HttpServletRequest request, String header) {
        if (!StringUtils.hasText(header)) {
            return Optional.empty();
        }
        return Collections.list(request.getHeaders(header)).stream()
                .flatMap(value -> Arrays.stream(value.split(",")))
                .reduce((earlier, later) -> later)
                .map(String::trim);
    }

    private static boolean isPrivate(InetAddress address) {
        boolean uniqueLocalIpv6 = address instanceof Inet6Address && (address.getAddress()[0] & 0xfe) == 0xfc;
        return address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress() || uniqueLocalIpv6;
    }

    private static String networkOf(InetAddress ipv6) {
        return HexFormat.of().formatHex(ipv6.getAddress(), 0, IPV6_NETWORK_BYTES);
    }
}
