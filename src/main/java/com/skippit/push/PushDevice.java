package com.skippit.push;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "skp_push_device")
public class PushDevice {
    @Id
    private String token;

    @Column(name = "user_fk", nullable = false)
    private Long userId;
}
