package com.tnt.skipper.model.account;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.general.Tag;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
import com.tnt.skipper.model.qualification.Qualification;
import com.tnt.skipper.model.user.User;
import lombok.*;
import lombok.experimental.SuperBuilder;
import net.bytebuddy.implementation.bind.annotation.Super;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * @author TnT
 */
@Data
@SuperBuilder(toBuilder = true)
@AllArgsConstructor
@ToString
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "skp_account", indexes = {
    @Index(columnList = "id", name = "account_id_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
            @Parameter(name = "sequence_name", value = "account_id_seq"),
            @Parameter(name = "initial_value", value = "1"),
            @Parameter(name = "increment_size", value = "1")
    }
)
public class Account extends BaseModel {

	@Column(name = "bio", columnDefinition="TEXT")
	private String bio;

	@Column(name = "birthday")
	private LocalDate birthday;

	@Embedded
	private Phone phone = new Phone();

	@ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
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

	@OneToMany(targetEntity = Qualification.class, cascade = CascadeType.ALL)
	@JoinColumn(name = "account_fk", referencedColumnName = "id")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Qualification> qualifications = new HashSet<>();

	@OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<SkippitFile> files = new HashSet<>();

	@ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_account_language_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Language> languages = new HashSet<>();

	@ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
	@JoinTable(
			name = "skp_account_area_group_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "area_group_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<AreaGroup> areaGroups = new HashSet<>();

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skp_account_tag_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "tag_fk", referencedColumnName = "id")
	)
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Set<Tag> tags = new HashSet<>();

	@OneToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private AvailabilityConfig availabilityConfig;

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
}
