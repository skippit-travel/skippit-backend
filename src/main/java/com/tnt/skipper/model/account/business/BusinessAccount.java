package com.tnt.skipper.model.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.tnt.skipper.model.account.business.assoc.BusinessAccountTypeAssoc;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.file.SkipperFile;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.licence.Licence;
import com.tnt.skipper.model.location.WorkingArea;
import com.tnt.skipper.model.tag.Character;
import com.tnt.skipper.model.user.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;
import org.hibernate.annotations.WhereJoinTable;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@Entity
@Table(name = "skpr_business_account", indexes = {
    @Index(columnList = "id", name = "skpr_business_account_id_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
            @Parameter(name = "sequence_name", value = "skpr_business_account_id_seq"),
            @Parameter(name = "initial_value", value = "1"),
            @Parameter(name = "increment_size", value = "1")
    }
)
public class BusinessAccount extends BaseModel {

	@Column(name = "bio", columnDefinition="TEXT")
    protected String bio;

	@Column(name = "phone")
    protected String phone;

	@Column(name = "birthday")
	protected LocalDate birthday;

	@ManyToMany
	@JoinTable(
			name = "skpr_user_business_account_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "user_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	private Set<User> users;

	@OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	private List<BusinessAccountTypeAssoc> typeAssocs;

	@ManyToMany
	@JoinTable(
			name = "skpr_business_account_licence_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "licence_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	private Set<Licence> licences;

	@ManyToMany
	@JoinTable(
			name = "skpr_business_account_language_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "language_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<Language> languages;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_working_area_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "working_area_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<WorkingArea> workingAreas;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_area_group_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "area_group_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<AreaGroup> areaGroups;

	@ManyToMany(cascade = CascadeType.DETACH)
	@JoinTable(
			name = "skpr_business_account_character_assoc",
			joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
			inverseJoinColumns = @JoinColumn(name = "character_fk", referencedColumnName = "id"))
	@WhereJoinTable(clause = "status = 'ACTIVE'")
	protected Set<Character> characters;

	@OneToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	protected AvailabilityConfig availabilityConfig;

	@OneToMany(cascade = CascadeType.DETACH,fetch = FetchType.LAZY, mappedBy = "account")
	@Where(clause = "status = 'ACTIVE'")
	private List<SkipperFile> photos;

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
}


