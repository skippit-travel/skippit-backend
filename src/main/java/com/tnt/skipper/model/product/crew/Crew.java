package com.tnt.skipper.model.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.product.crew.assoc.CrewQualificationAssoc;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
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
	private Phone phone = new Phone();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_user_crew_assoc",
			joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<User> users = new HashSet<>();

	@ElementCollection(targetClass = CrewType.class)
	@CollectionTable(name = "skp_crew_type_assoc", joinColumns = @JoinColumn(name = "crew_fk"))
	@Column(name = "type", nullable = false)
	@Enumerated(EnumType.STRING)
	private Set<CrewType> types = new HashSet<>();

	@ElementCollection(targetClass = LicenceType.class)
	@CollectionTable(name = "skp_crew_licence_type_assoc", joinColumns = @JoinColumn(name = "crew_fk"))
	@Column(name = "type", nullable = false)
	@Enumerated(EnumType.STRING)
	private Set<LicenceType> licenceTypes = new HashSet<>();

	@OneToMany(mappedBy = "crew", cascade = CascadeType.ALL, orphanRemoval = true)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<CrewQualificationAssoc> qualifications = new HashSet<>();

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "crew")
	@Where(clause = "status = 'ACTIVE'")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<SkippitFile> files = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_crew_language_assoc",
			joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Language> languages = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_crew_area_group_assoc",
			joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "area_group_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<AreaGroup> areaGroups = new HashSet<>();

	@ManyToMany
	@JoinTable(
			name = "skp_crew_tag_assoc",
			joinColumns = @JoinColumn(name = "crew_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "tag_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Tag> tags = new HashSet<>();

    @JoinColumn(name = "company_fk")
    @ManyToOne(fetch = FetchType.LAZY)
    private CompanyDetails company;

	@ToString.Exclude
	@EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "crew")
    @Where(clause = "status = 'AVAILABLE'")
	private Availability availability;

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
     * Get the user
     *
     * @return User
     */
    public Optional<User> getUser() {
        return users
                .stream()
                .findFirst();
    }

    /**
     * Find connected user's name
     *
     * @return User name
     */
    public String getName() {
        return getName(false);
    }

	/**
	 * Find connected user's name
	 *
	 * @return User name
	 */
	public String getName(boolean getFullName) {
		return users
				.stream()
				.findFirst()
				.map(user -> user.getName(getFullName))
				.orElse(null);
	}

    public Crew copy() {
        return this.toBuilder()
                .users(this.getUsers())
                .types(this.getTypes())
                .licenceTypes(this.getLicenceTypes())
                .qualifications(this.getQualifications())
                .files(this.getFiles())
                .languages(this.getLanguages())
                .areaGroups(this.getAreaGroups())
                .tags(this.getTags())
                .build();
    }
}
