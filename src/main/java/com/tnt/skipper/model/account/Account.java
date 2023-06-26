package com.tnt.skipper.model.account;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.model.account.assoc.ProfileQualificationAssoc;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Where;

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
@Table(name = "skp_account", indexes = {
    @Index(columnList = "id", name = "account_id_idx")
})
public class Account extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(name = "bio", columnDefinition="TEXT")
	private String bio;

	@Column(name = "birthday")
	private LocalDate birthday;

	@Embedded
	private Phone phone = new Phone();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_user_account_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<User> users = new HashSet<>();

	@ElementCollection(targetClass = AccountType.class)
	@CollectionTable(name = "skp_account_type_assoc", joinColumns = @JoinColumn(name = "account_fk"))
	@Column(name = "type", nullable = false)
	@Enumerated(EnumType.STRING)
	private Set<AccountType> types = new HashSet<>();

	@ElementCollection(targetClass = LicenceType.class)
	@CollectionTable(name = "skp_licence_type_assoc", joinColumns = @JoinColumn(name = "account_fk"))
	@Column(name = "type", nullable = false)
	@Enumerated(EnumType.STRING)
	private Set<LicenceType> licenceTypes = new HashSet<>();

	@OneToMany(targetEntity = ProfileQualificationAssoc.class, cascade = CascadeType.ALL)
	@JoinColumn(name = "account_fk", referencedColumnName = "id")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<ProfileQualificationAssoc> qualifications = new HashSet<>();

	@OneToMany(fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<SkippitFile> files = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_account_language_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Language> languages = new HashSet<>();

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_account_area_group_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "area_group_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<AreaGroup> areaGroups = new HashSet<>();

	@ManyToMany
	@JoinTable(
			name = "skp_account_tag_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "tag_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Tag> tags = new HashSet<>();

	@ToString.Exclude
	@EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "account")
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
	 * Find connected user's name
	 *
	 * @return User name
	 */
	public String getName() {
		return users
				.stream()
				.findFirst()
				.map(User::getName)
				.orElse(null);
	}

    public Account copy() {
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
