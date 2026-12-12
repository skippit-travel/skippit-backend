package com.skippit.provider;

import com.skippit.common.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_import_run")
public class ImportRun extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_import_run_generator")
    @SequenceGenerator(name = "skp_import_run_generator", sequenceName = "skp_import_run_seq")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Enumerated(EnumType.STRING)
    private ImportMode mode;

    private String scope;

    private int received;
    private int created;
    private int updated;
    private int held;
    private int withdrawn;
    private int skipped;
}
