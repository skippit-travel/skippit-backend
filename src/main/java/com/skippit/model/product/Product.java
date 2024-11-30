package com.skippit.model.product;

import com.skippit.model.availability.Availability;
import com.skippit.model.base.BaseModel;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@RequiredArgsConstructor
@Entity
@DiscriminatorColumn(name = "discriminator")
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "skp_product", indexes = { @Index(columnList = "id", name = "skp_product_id_idx") })
public class Product extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_product_generator")
    @SequenceGenerator(name = "skp_product_generator", sequenceName = "skp_product_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(insertable = false, updatable = false)
    private ProductType discriminator;

    @Embedded
    private ExternalSource externalSource;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JoinColumn(name = "user_fk")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "product")
    private Availability availability;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "product")
    @SQLRestriction("status = 'ACTIVE'")
    private Set<SkippitFile> files = new HashSet<>();
}
