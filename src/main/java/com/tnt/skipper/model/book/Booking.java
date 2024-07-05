package com.tnt.skipper.model.book;

import com.tnt.skipper.feature.messaging.Conversation;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_booking",
    indexes = {
        @Index(columnList = "id", name = "booking_id_idx"),
        @Index(columnList = "user_fk", name = "booking_user_fk_idx"),
        @Index(columnList = "crew_fk", name = "booking_crew_fk_idx")
    })
public class Booking extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "product")
    private Product product;

	@Enumerated(EnumType.STRING)
	@Column(name = "book_status")
	private BookStatus bookStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status")
    private PaymentStatus paymentStatus;

	@Column(name = "date_from")
	private LocalDate from;

	@Column(name = "date_to")
	private LocalDate to;

    @Column(name = "guests")
    private Integer guests;

    @Embedded
    private Offer offer = new Offer();

	@ManyToOne
	@JoinColumn(name = "user_fk")
	private User user;

	@ManyToOne
	@JoinColumn(name = "crew_fk")
	private Crew crew;

	@Column(name = "braintree_id")
	private String braintreeId;

    @Column(name = "require_approval")
    private Boolean requireApproval;

    @Column(name = "is_high_season")
    private Boolean isHighSeason;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "conversation_fk", referencedColumnName = "id")
    private Conversation conversation;

    @Embedded
    private Cancellation cancellation = new Cancellation();
}
