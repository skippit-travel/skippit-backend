package com.skippit.provider;

import com.skippit.common.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_import_run")
public class ImportRun extends BaseModel {
    public static final String FULL_CATALOGUE = "catalogue";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_import_run_generator")
    @SequenceGenerator(name = "skp_import_run_generator", sequenceName = "skp_import_run_seq")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Enumerated(EnumType.STRING)
    private ImportMode mode;

    @Enumerated(EnumType.STRING)
    private ImportScopeKind kind;

    @Enumerated(EnumType.STRING)
    @Column(name = "run_trigger")
    private ImportTrigger trigger;

    @Enumerated(EnumType.STRING)
    private ImportOutcome outcome;

    private String failure;

    private LocalDateTime finishedAt;

    private String scope;

    private int received;
    private int created;
    private int updated;
    private int held;
    private int withdrawn;
    private int skipped;
}
