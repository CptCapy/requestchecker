package io.github.cptcapy.requestchecker.service;

import io.github.cptcapy.requestchecker.exception.InvalidTargetUrlException;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Locale;

/**
 * Validates URL syntax and blocks targets on local or private networks.
 */
@Component
public class UrlSafetyValidator {

    /**
     * Parses a URL and rejects non-HTTP schemes and non-public destinations.
     */
    public URI validate(String value) {
        final URI uri;
        try {
            uri = URI.create(value).normalize();
        } catch (IllegalArgumentException _) {
            throw new InvalidTargetUrlException("URL is not a valid URI");
        }

        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new InvalidTargetUrlException("Only HTTP and HTTPS URLs are supported");
        }
        if (uri.getHost() == null || uri.getHost().isBlank() || uri.getRawUserInfo() != null) {
            throw new InvalidTargetUrlException("URL must contain a valid host and no user information");
        }
        if (uri.getPort() < -1 || uri.getPort() > 65535) {
            throw new InvalidTargetUrlException("URL contains an invalid port");
        }

        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (host.equals("localhost") || host.endsWith(".localhost") || host.endsWith(".local")) {
            throw new InvalidTargetUrlException("Local network targets are not allowed");
        }

        try {
            InetAddress[] addresses = InetAddress.getAllByName(host);
            if (addresses.length == 0 || Arrays.stream(addresses).anyMatch(this::isNonPublicAddress)) {
                throw new InvalidTargetUrlException("Local or private network targets are not allowed");
            }
        } catch (UnknownHostException _) {
            throw new InvalidTargetUrlException("URL host could not be resolved");
        }

        return uri;
    }

    /**
     * Identifies loopback, private, link-local, multicast, and reserved IP ranges.
     */
    private boolean isNonPublicAddress(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }

        byte[] bytes = address.getAddress();
        if (bytes.length == 4) {
            int first = bytes[0] & 0xff;
            int second = bytes[1] & 0xff;
            return first == 0 || first == 10 || first == 127
                    || (first == 100 && second >= 64 && second <= 127)
                    || (first == 169 && second == 254)
                    || (first == 172 && second >= 16 && second <= 31)
                    || (first == 192 && (second == 0 || second == 168))
                    || (first == 198 && (second == 18 || second == 19 || second == 51))
                    || (first == 203 && second == 0 && (bytes[2] & 0xff) == 113)
                    || (first >= 224);
        }

        // IPv6 unique-local addresses (fc00::/7) are not covered by isSiteLocalAddress().
        return bytes.length == 16 && (bytes[0] & 0xfe) == 0xfc;
    }
}
