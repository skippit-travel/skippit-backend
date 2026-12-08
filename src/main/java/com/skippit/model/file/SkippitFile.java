package com.skippit.model.file;

import com.skippit.model.base.BaseModel;
import com.skippit.model.product.Product;
import com.skippit.model.user.UserDetails;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Entity
@EntityListeners(com.skippit.service.file.storage.StorageDeletionListener.class)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "skp_file", indexes = {
    @Index(columnList = "id", name = "file_id_idx"),
    @Index(columnList = "user_details_fk", name = "file_user_details_fk_idx"),
    @Index(columnList = "product_fk", name = "file_product_fk_idx"),
})
public class SkippitFile extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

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
    @JoinColumn(name = "product_fk")
    private Product product;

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
    }
}
