package com.skippit.service.book;

import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.booking.CreateBookingParams;
import com.skippit.dto.booking.CreateProductBookingParams;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.book.*;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.yacht.Yacht;
import com.skippit.model.user.User;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.product.yacht.YachtService;
import com.skippit.utils.ListUtils;
import com.skippit.utils.booking.BookingUtils;
import com.skippit.utils.booking.BookingsRestError;
import com.skippit.utils.booking.PricingUtils;
import com.skippit.validation.groups.booking.CreateBookingYachtValidation;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class BookYachtService implements BookService {
    private final Validator validator;
    private final YachtService yachtService;
    private final CancellationFacade cancellationFacade;
    private final AvailabilityService availabilityService;

    public BookYachtService(Validator validator, YachtService yachtService, CancellationFacade cancellationFacade, AvailabilityService availabilityService) {
        this.validator = validator;
        this.yachtService = yachtService;
        this.cancellationFacade = cancellationFacade;
        this.availabilityService = availabilityService;
    }

    @Override
    public List<ProductType> getTypes() {
        return Collections.singletonList(ProductType.YACHT);
    }

    public Optional<BookingsRestError> validate(CreateBookingDto request) {
        Set<ConstraintViolation<CreateBookingDto>> violations = validator.validate(request, CreateBookingYachtValidation.class);
        if (!violations.isEmpty()) {
            return Optional.of(BookingsRestError.REQUEST_PARAMS_ERRORS);
        }
        return Optional.empty();
    }

    @Override
    public Offer createOffer(List<AvailabilityDate> availabilities, List<LocalDate> days) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;

        Integer amount = PricingUtils.calculatePriceForDates(days, availabilities);
        Integer commission = PricingUtils.calculateCommission(amount);
        Integer vat = PricingUtils.calculateVat(amount + commission);
        Integer total = amount + commission + vat;

        return Offer.builder()
                .amount(amount)
                .commission(commission)
                .vat(vat)
                .total(total)
                .build();
    }

    @Override
    public Booking createBooking(User user, CreateBookingParams bookingParams) {
        CreateProductBookingParams params = (CreateProductBookingParams) bookingParams;
        if (
                params.getProduct() == null ||
                params.getGuests() == null || params.getGuests() < 1 ||
                ListUtils.isEmpty(params.getAvailabilities()) ||
                ListUtils.isEmpty(params.getDates())
        )
            return null;

        Yacht yacht = yachtService.findOne(params.getProduct());
        Integer amount = PricingUtils.calculatePriceForDates(params.getDates(), params.getAvailabilities());
        Integer commission = PricingUtils.calculateCommission(amount);
        Integer vat = PricingUtils.calculateVat(amount + commission);
        Integer total = amount + commission + vat;

        LocalDate from = params.getDates().stream().min(Comparator.naturalOrder()).orElse(null);
        LocalDate to = params.getDates().stream().max(Comparator.naturalOrder()).orElse(null);
        Cancellation cancellation = cancellationFacade.create(from);

        return Booking.builder()
                .status(Status.ACTIVE)
                .productType(ProductType.YACHT)
                .bookStatus(BookStatus.APPROVAL_PENDING)
                .paymentStatus(PaymentStatus.PAYMENT_PENDING)
                .user(user)
                .product(yacht)
                .from(from)
                .to(to)
                .guests(params.getGuests())
                .offer(new Offer(amount, commission, vat, total))
                .isHighSeason(BookingUtils.isHighSeason(from))
                .requireApproval(
                    availabilityService.findByProductId(params.getProduct())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .cancellation(cancellation)
                .build();
    }
}
