package com.skippit.provider;

import com.skippit.common.BaseModel;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_import_scope")
public class ImportScope extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_import_scope_generator")
    @SequenceGenerator(name = "skp_import_scope_generator", sequenceName = "skp_import_scope_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Enumerated(EnumType.STRING)
    private ImportScopeKind kind;

    private String scope;

    private LocalDateTime lastAttemptAt;
    private LocalDateTime lastSuccessAt;
    private String failure;
    private LocalDateTime failedAt;
    private int records;
    private boolean acceptLoss;

    @Builder.Default
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Integer> outcomes = new LinkedHashMap<>();

    public void failed(String reason, LocalDateTime now) {
        if (failure == null) {
            failedAt = now;
        }
        failure = reason;
    }

    public void succeeded(int count, LocalDateTime now) {
        failure = null;
        failedAt = null;
        lastSuccessAt = now;
        records = count;
        acceptLoss = false;
    }
}
