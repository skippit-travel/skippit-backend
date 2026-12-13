package com.skippit.search;

import com.skippit.booking.Offer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PricedResults {
    private PricedResults() {}

    public record Priced(Long id, LocalDateTime insertedAt, Offer offer) {}

    public static Page<Priced> page(List<Priced> candidates, Integer priceFrom, Integer priceTo, String[] sort, Pageable pageable) {
        List<Priced> matching = candidates.stream()
                .filter(candidate -> candidate.offer() != null)
                .filter(candidate -> priceFrom == null || candidate.offer().getTotal() >= priceFrom)
                .filter(candidate -> priceTo == null || candidate.offer().getTotal() <= priceTo)
                .sorted(order(sort))
                .toList();
        int start = (int) Math.min(pageable.getOffset(), matching.size());
        int end = Math.min(start + pageable.getPageSize(), matching.size());
        return new PageImpl<>(matching.subList(start, end), pageable, matching.size());
    }

    private static Comparator<Priced> order(String[] sort) {
        List<Comparator<Priced>> keys = new ArrayList<>();
        for (String each : sort) {
            String[] parts = each.split(":");
            if (parts.length == 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            boolean ascending = parts.length > 1 && parts[1].trim().equalsIgnoreCase("ASC");
            Comparator<Priced> key = switch (parts[0].trim()) {
                case "insertedAt" -> Comparator.comparing(Priced::insertedAt);
                case "price" -> Comparator.comparingInt(priced -> priced.offer().getTotal());
                default -> null;
            };
            if (key != null) keys.add(ascending ? key : key.reversed());
        }
        return keys.stream().reduce(Comparator::thenComparing).orElse((a, b) -> 0).thenComparing(Priced::id);
    }
}
