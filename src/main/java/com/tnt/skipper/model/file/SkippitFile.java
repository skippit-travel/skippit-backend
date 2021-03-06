package com.tnt.skipper.model.file;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_file", indexes = {
	@Index(columnList = "id", name = "file_id_idx"),
	@Index(columnList = "account_fk", name = "file_account_fk_idx"),
})
@GenericGenerator(
	name = "SEQ_STORE",
	strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
	parameters = {
		@Parameter(name = "sequence_name", value = "file_id_seq"),
		@Parameter(name = "initial_value", value = "1"),
		@Parameter(name = "increment_size", value = "1")
	}
)
public class SkippitFile extends BaseModel {

	public static final Integer SIZE_THUMBNAIL  = 160;
	public static final Integer SIZE_SMALL      = 320;
	public static final Integer SIZE_MEDIUM     = 960;
	public static final Integer SIZE_LARGE      = 1440;

	public static final String CONTENT_TYPE_EXTENSION_JPEG     = ".jpg";
	public static final String CONTENT_TYPE_EXTENSION_PDF      = ".pdf";
	public static final String CONTENT_TYPE_EXTENSION_DOC      = ".doc";
	public static final String CONTENT_TYPE_EXTENSION_EXCEL    = ".xlsx";

	@Column(name = "owner")
	private String owner;

	@Column(name = "filename")
	private String filename;

	@Column(name = "original_filename")
	private String originalFilename;

	@Column(name = "content_type")
	private String contentType;

	@Column(name = "alt")
	private String alt;

	@Column(name = "caption")
	private String caption;

	@Column(name = "original_size")
	private Long originalSize;

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private Account account;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private PhotoType type;

	public enum SIZE {
		ORIGINAL,
		THUMBNAIL(160),
		SMALL(320),
		MEDIUM(960),
		LARGE(1440);

		@Getter
		private Integer width;

		SIZE() {}
		SIZE(Integer width) {
			this.width = width;
		}
	}
}
