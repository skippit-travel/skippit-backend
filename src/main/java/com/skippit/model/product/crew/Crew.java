package com.skippit.model.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.skippit.model.area.AreaGroup;
import com.skippit.model.availability.Availability;
import com.skippit.model.base.BaseModel;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.general.Tag;
import com.skippit.model.language.Language;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.model.qualification.LicenceType;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_crew", indexes = {
    @Index(columnList = "id", name = "crew_id_idx")
})
public class Crew extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_crew_generator")
    @SequenceGenerator(name = "skp_crew_generator", sequenceName = "skp_crew_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "step")
    private CrewStep step;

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
	@OneToMany(mappedBy = "crew", cascade = CascadeType.ALL, orphanRemoval = true)
	private Set<CrewQualificationAssoc> qualifications = new HashSet<>();

    @Builder.Default
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "crew")
    @SQLRestriction("status = 'ACTIVE'")
	private Set<SkippitFile> files = new HashSet<>();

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
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_crew_area_group_assoc",
			joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "area_group_fk", referencedColumnName = "id")
	)
	private Set<AreaGroup> areaGroups = new HashSet<>();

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

	@ToString.Exclude
	@EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "crew")
	private Availability availability;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JoinColumn(name = "user_fk")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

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

    /**
     * Find connected user's name
     *
     * @return User name
     */
    public String getName() {
        return user.getName(false);
    }

	/**
	 * Find connected user's name
	 *
	 * @return User name
	 */
	public String getName(boolean getFullName) {
		return user.getName(getFullName);
	}

    /**
     * Creates a deep copy of the current Crew object by creating a new instance of CrewBuilder
     * and setting all the properties of the current Crew object to the new instance.
     *
     * @return Crew
     */
    public Crew copy() {
        return this.toBuilder()
                .types(this.types)
                .licenceTypes(this.licenceTypes)
                .qualifications(this.qualifications)
                .files(this.files)
                .languages(this.languages)
                .areaGroups(this.areaGroups)
                .tags(this.tags)
                .availability(this.availability)
                .company(this.company)
                .user(this.user)
                .build();
    }
}
