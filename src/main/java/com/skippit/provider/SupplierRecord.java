package com.skippit.provider;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnTransformer;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_supplier_record")
public class SupplierRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_supplier_record_generator")
    @SequenceGenerator(name = "skp_supplier_record_generator", sequenceName = "skp_supplier_record_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    private String kind;

    private String scope;

    private String externalKey;

    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String payload;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_fk")
    private ImportRun run;

    private LocalDateTime retrievedAt;

    private LocalDateTime retiredAt;

    private String outcome;

    private String outcomeDetail;

    public boolean isCurrent() {
        return retiredAt == null;
    }
}
