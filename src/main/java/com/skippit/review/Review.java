package com.skippit.review;

import com.skippit.booking.Booking;
import com.skippit.common.BaseModel;
import com.skippit.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Optional;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_review", indexes = {
    @Index(columnList = "id", name = "review_id_idx"),
    @Index(columnList = "user_fk", name = "review_user_fk_idx")
})
public class Review extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column(name = "rating")
    private Integer rating;

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_fk")
    private Booking booking;

    @Column
    private String description;

    public Review(ReviewDto dto) {
        fromDto(dto);
    }

    public void fromDto(ReviewDto dto) {
        if ( dto == null ) return;
        rating = dto.getRating();
        description = Optional.ofNullable(dto.getDescription())
                .map(String::trim)
                .orElse(null);
    }
}
