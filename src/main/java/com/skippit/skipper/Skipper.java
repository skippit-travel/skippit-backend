package com.skippit.skipper;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skippit.common.Phone;
import com.skippit.company.CompanyDetails;
import com.skippit.location.GeoRef;
import com.skippit.product.Product;
import com.skippit.product.ProductType;
import com.skippit.reference.Language;
import com.skippit.reference.LicenceType;
import com.skippit.reference.Tag;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_crew")
@DiscriminatorValue(ProductType.SKIPPER_DISCRIMINATOR)
public class Skipper extends Product {
    @Enumerated(EnumType.STRING)
    @Column(name = "step")
    private SkipperStep step;

    @Column(name = "bio", columnDefinition="TEXT")
    private String bio;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Embedded
    @Builder.Default
    private Phone phone = new Phone();

    @Builder.Default
    @ElementCollection(targetClass = CrewType.class)
    @CollectionTable(name = "skp_crew_type_assoc", joinColumns = @JoinColumn(name = "crew_fk"))
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<CrewType> types = new HashSet<>();

    @Builder.Default
    @ElementCollection(targetClass = LicenceType.class)
    @CollectionTable(name = "skp_crew_licence_type_assoc", joinColumns = @JoinColumn(name = "crew_fk"))
    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<LicenceType> licenceTypes = new HashSet<>();

    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "skipper", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SkipperQualificationAssoc> qualifications = new HashSet<>();

    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "skp_crew_language_assoc",
            joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id")
    )
    private Set<Language> languages = new HashSet<>();

    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "skipper", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private Set<CrewArea> areas = new LinkedHashSet<>();

    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany
    @JoinTable(
            name = "skp_crew_tag_assoc",
            joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "tag_fk", referencedColumnName = "id")
    )
    private Set<Tag> tags = new HashSet<>();

    @JoinColumn(name = "company_fk")
    @ManyToOne(fetch = FetchType.LAZY)
    private CompanyDetails company;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @JsonProperty
    @JsonInclude
    @Override
    public LocalDateTime getInsertedAt() {
        return super.getInsertedAt();
    }

    @JsonProperty
    @JsonInclude
    @Override
    public LocalDateTime getUpdatedAt() {
        return super.getUpdatedAt();
    }

    public String getName() {
        return getUser().getName(false);
    }

    public String getName(boolean getFullName) {
        return getUser().getName(getFullName);
    }

    public List<CrewArea> areas(AreaPurpose purpose) {
        return areas.stream()
                .filter(area -> area.getPurpose() == purpose)
                .sorted(Comparator.comparing(CrewArea::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public Set<GeoRef> departureScopes() {
        return areaRefs(AreaPurpose.DEPARTURE);
    }

    public void replaceAreas(AreaPurpose purpose, List<CrewArea> wanted) {
        Set<GeoRef> wantedRefs = wanted.stream().map(CrewArea::ref).collect(Collectors.toSet());
        areas.removeIf(area -> area.getPurpose() == purpose && !wantedRefs.contains(area.ref()));
        Set<GeoRef> keptRefs = areaRefs(purpose);
        wanted.stream().filter(area -> !keptRefs.contains(area.ref())).forEach(areas::add);
    }

    private Set<GeoRef> areaRefs(AreaPurpose purpose) {
        return areas(purpose).stream().map(CrewArea::ref).collect(Collectors.toSet());
    }

    public Skipper copy() {
        return this.toBuilder().build();
    }
}
