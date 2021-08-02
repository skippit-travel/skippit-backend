package com.tnt.skipper.model.file;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.UserDetails;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author TnT
 */
@Data
@ToString(exclude = { "userDetails", "account" })
@EqualsAndHashCode(callSuper = true, exclude = { "userDetails", "account" })
@Entity
@Table(name = "skp_file", indexes = {
	@Index(columnList = "id", name = "file_id_idx"),
	@Index(columnList = "user_details_fk", name = "file_user_details_fk_idx"),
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

	@Column(name = "filename")
	private String filename;

	@Column(name = "original_filename")
	private String originalFilename;

	@Enumerated(EnumType.STRING)
	@Column(name = "content_type")
	private ContentType contentType;

	@Enumerated(EnumType.STRING)
	@Column(name = "original_content_type")
	private ContentType originalContentType;

	@Column(name = "alt")
	private String alt;

	@Column(name = "caption")
	private String caption;

	@Column(name = "original_size")
	private Long originalSize;

	@Enumerated(EnumType.STRING)
	@Column(name = "upload_type")
	private UploadType uploadType;

	@ManyToOne
	@JoinColumn(name = "user_details_fk")
	private UserDetails userDetails;

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private Account account;

	public static List<ContentType> getImagesTypes() {
		return Arrays.asList(
				ContentType.JPEG,
				ContentType.PJPEG,
				ContentType.PNG
		);
	}

	public static List<ContentType> getDocumentTypes() {
		return Arrays.asList(
				ContentType.PDF,
				ContentType.DOC,
				ContentType.DOCX
		);
	}

	public enum ContentType {
		PDF("application/pdf", ".pdf"),
		DOC("application/msword", ".doc"),
		DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx"),
		JPEG("image/jpeg", ".jpg"),
		PJPEG("image/pjpeg", ".jpg"),
		PNG("image/png", ".png");

		@Getter private final String type;
		@Getter private final String extension;

		ContentType(String type, String extension) {
			this.type = type;
			this.extension = extension;
		}

		private static final Map<String, ContentType> lookup = new HashMap<>();
		static {
			for(ContentType type : ContentType.values()) {
				lookup.put(type.getType(), type);
			}
		}

		public static ContentType get(String contentType) {
			return lookup.get(contentType);
		}
	}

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

		private static final Map<Integer, SIZE> lookup = new HashMap<>();
		static {
			for(SIZE size : SIZE.values()) {
				lookup.put(size.getWidth(), size);
			}
		}

		public static SIZE get(String width) {
			return lookup.get(Integer.valueOf(width));
		}
	}
}
