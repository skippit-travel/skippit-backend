package com.skippit.provider;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record GrantedVessel(String scope, @Column(name = "external_key") String key) {
}
