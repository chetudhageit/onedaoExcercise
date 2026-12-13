package com.onedao.exercise.service;

import com.onedao.exercise.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resolves the caller's country from their IP address (current location) and
 * decides whether sign-up is allowed from it.
 */
@Service
public class GeoLocationService {
    private static final Logger log = LoggerFactory.getLogger(GeoLocationService.class);

    private final RestClient restClient = RestClient.create();
    private final String lookupUrl;
    private final String fallbackCountry;
    private final Set<String> blocked;

    public GeoLocationService(@Value("${app.geo.lookup-url}") String lookupUrl,
                              @Value("${app.geo.fallback-country:}") String fallbackCountry,
                              @Value("${app.geo.blocked-countries}") String blockedCountries) {
        this.lookupUrl = lookupUrl;
        this.fallbackCountry = fallbackCountry.trim().toUpperCase(Locale.ROOT);
        this.blocked = Arrays.stream(blockedCountries.split(","))
                .map(s -> s.trim().toUpperCase(Locale.ROOT)).filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public String clientIp(HttpServletRequest req) {
        String xff = req.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        String real = req.getHeader("X-Real-IP");
        if (real != null && !real.isBlank()) return real.trim();
        return req.getRemoteAddr();
    }

    /** Returns the ISO alpha-2 country code of the request's origin. */
    public String resolveCountry(HttpServletRequest req) {
        String ip = clientIp(req);
        if (isLocal(ip)) {
            if (fallbackCountry.isEmpty())
                throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to determine your country from a local address");
            return fallbackCountry;
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = restClient.get().uri(lookupUrl, ip).retrieve().body(Map.class);
            if (body != null && "success".equals(body.get("status")) && body.get("countryCode") != null) {
                return body.get("countryCode").toString().toUpperCase(Locale.ROOT);
            }
        } catch (Exception e) {
            log.warn("Geo lookup failed for {}: {}", ip, e.getMessage());
        }
        // Fail closed: if we cannot verify the country we do not allow sign-up.
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to verify your country. Please try again later.");
    }

    public boolean isBlocked(String countryCode) {
        return countryCode != null && blocked.contains(countryCode.toUpperCase(Locale.ROOT));
    }

    private static boolean isLocal(String ip) {
        try {
            // Only accept IP literals so getByName never triggers a DNS lookup
            if (ip == null || !ip.matches("^[0-9A-Fa-f:.]+$")) return true;
            InetAddress a = InetAddress.getByName(ip);
            return a.isLoopbackAddress() || a.isSiteLocalAddress() || a.isLinkLocalAddress() || a.isAnyLocalAddress();
        } catch (Exception e) {
            return true; // not a literal IP
        }
    }
}
