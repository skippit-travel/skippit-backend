package com.skippit.provider;

import com.skippit.common.Status;
import com.skippit.common.Translation;
import com.skippit.location.*;
import com.skippit.security.model.AuthUser;
import com.skippit.user.UserService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
public class PlaceReviewService {
    private final PlaceReviewRepository reviews;
    private final ExternalRefRepository refs;
    private final PlaceRepository places;
    private final GeographyService geography;
    private final UserService users;
    private final ApplicationEventPublisher events;

    public PlaceReviewService(
            PlaceReviewRepository reviews,
            ExternalRefRepository refs,
            PlaceRepository places,
            GeographyService geography,
            UserService users,
            ApplicationEventPublisher events
    ) {
        this.reviews = reviews;
        this.refs = refs;
        this.places = places;
        this.geography = geography;
        this.users = users;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<AdminPlaceReviewResponse> findAll() {
        PlaceTree tree = geography.tree();
        return reviews.findAllByOrderByStatusAscIdAsc().stream().map(review -> response(tree, review)).toList();
    }

    public AdminPlaceReviewResponse decide(AuthUser actor, Long id, PlaceReviewDecision decision) {
        PlaceReview review = reviews.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (review.getStatus() != Status.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The review is already resolved");
        }
        PlaceTree tree = geography.tree();
        ExternalRef ref = refs.findByConnectionIdAndKindAndScopeAndExternalKey(review.getConnection().getId(), review.getKind(), "", review.getExternalKey())
                .orElseGet(() -> ExternalRef.builder()
                        .status(Status.ACTIVE)
                        .connection(review.getConnection())
                        .kind(review.getKind())
                        .scope("")
                        .externalKey(review.getExternalKey())
                        .build());
        ref.setCountry(null);
        ref.setPlace(null);
        ref.setExcluded(false);
        ref.setReviewed(true);
        ref.setFingerprint(review.getFingerprint());
        String resolution = switch (decision.action()) {
            case EXCLUDE -> {
                ref.setExcluded(true);
                yield "Excluded";
            }
            case LINK -> {
                GeoRef target = GeoRef.parse(Objects.requireNonNull(decision.place(), "place"));
                if (review.getKind() == ExternalRefKind.COUNTRY) {
                    Country country = tree.country(target.id()).filter(found -> target.country())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "A country review links to a country"));
                    ref.setCountry(country);
                    yield "Linked to " + country.getIso();
                }
                Place place = target.country() ? null : tree.place(target.id()).orElse(null);
                requireFits(tree, review, place);
                ref.setPlace(place);
                yield "Linked to " + place.getName().getTextEN();
            }
            case CREATE -> {
                if (review.getKind() == ExternalRefKind.COUNTRY) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Countries are linked, not created");
                }
                Place created = create(tree, review, decision);
                ref.setPlace(created);
                yield "Created " + created.getName().getTextEN();
            }
        };
        ref.setEvidence(resolution + " by an admin");
        refs.save(ref);
        review.setStatus(Status.DISABLED);
        review.setResolution(resolution);
        review.setResolvedBy(users.findById(actor.getId()).orElse(null));
        review.setResolvedAt(LocalDateTime.now());
        events.publishEvent(new SupplierGeographyChanged(review.getConnection().getId()));
        return response(geography.tree(), review);
    }

    private Place create(PlaceTree tree, PlaceReview review, PlaceReviewDecision decision) {
        String name = Optional.ofNullable(decision.name()).map(String::trim).filter(text -> !text.isEmpty()).orElse(review.getSupplierName());
        if (name == null || name.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The new place needs a name");
        GeoRef parentRef = GeoRef.parse(Objects.requireNonNull(decision.parent(), "parent"));
        PlaceKind kind = review.getKind() == ExternalRefKind.REGION ? PlaceKind.REGION : PlaceKind.DEPARTURE_POINT;
        Place parent = parentRef.country() ? null : tree.place(parentRef.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown parent " + parentRef));
        Country country = parent != null ? tree.countryOf(parent) : tree.country(parentRef.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown parent " + parentRef));
        if (!kind.allowedParents().contains(parent == null ? PlaceKind.COUNTRY : parent.getKind())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A " + kind + " cannot sit there");
        }
        if (review.getCountry() != null && !review.getCountry().getId().equals(country.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The supplier places this in " + review.getCountry().getIso());
        }
        if (review.getRegion() != null && (parent == null || !within(tree, parent, review.getRegion()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The supplier places this in " + review.getRegion().getName().getTextEN());
        }
        boolean taken = tree.places().stream()
                .filter(sibling -> Objects.equals(sibling.getParent() == null ? null : sibling.getParent().getId(), parent == null ? null : parent.getId()))
                .filter(sibling -> sibling.getCountry().getId().equals(country.getId()))
                .anyMatch(sibling -> sibling.getName().getTextEN().trim().equalsIgnoreCase(name.trim()));
        if (taken) throw new ResponseStatusException(HttpStatus.CONFLICT, "A place named " + name + " already sits there");
        return places.saveAndFlush(Place.builder()
                .status(Status.ACTIVE)
                .kind(kind)
                .country(country)
                .parent(parent)
                .parentKind(parent == null ? null : parent.getKind())
                .name(Translation.builder().textEN(name.trim()).build())
                .build());
    }

    private static void requireFits(PlaceTree tree, PlaceReview review, Place place) {
        PlaceKind expected = review.getKind() == ExternalRefKind.REGION ? PlaceKind.REGION : PlaceKind.DEPARTURE_POINT;
        if (place == null || place.getKind() != expected) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This review links to a " + expected);
        }
        if (review.getCountry() != null && !review.getCountry().getId().equals(place.getCountry().getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The supplier places this in " + review.getCountry().getIso());
        }
        if (review.getRegion() != null && !within(tree, place, review.getRegion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The supplier places this in " + review.getRegion().getName().getTextEN());
        }
    }

    private static boolean within(PlaceTree tree, Place place, Place region) {
        return place.getId().equals(region.getId()) || tree.ancestors(place).stream().anyMatch(ancestor -> ancestor.getId().equals(region.getId()));
    }

    private static AdminPlaceReviewResponse response(PlaceTree tree, PlaceReview review) {
        List<AdminPlaceReviewResponse.Candidate> candidates = new ArrayList<>();
        for (Long candidate : review.getCandidates()) {
            tree.place(candidate).ifPresent(place -> candidates.add(new AdminPlaceReviewResponse.Candidate(
                    GeoRef.of(place).toString(),
                    place.getName().getTextEN(),
                    place.getKind().name(),
                    tree.ancestors(place).stream().map(ancestor -> ancestor.getName().getTextEN()).toList())));
        }
        return AdminPlaceReviewResponse.from(review, candidates);
    }
}
