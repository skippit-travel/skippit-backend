package com.skippit.product;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class ExternalSource {
    @Column(name = "external_source_id")
    private String id;

    @Column(name = "external_source")
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Column(name = "external_company_id")
    private String companyId;
}
