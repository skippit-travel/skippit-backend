package com.tnt.skipper.rest.product;

import com.tnt.skipper.dto.commons.BaseDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.product.yacht.EquipmentCategoryDto;
import com.tnt.skipper.dto.product.yacht.EquipmentDto;
import com.tnt.skipper.dto.product.yacht.YachtDto;
import com.tnt.skipper.dto.product.yacht.YachtOptionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/yachts")
public class YachtRest {

    @GetMapping("/{id}")
    public ResponseEntity<YachtDto> get(@PathVariable Long id) {

        YachtDto yacht = YachtDto.builder()
                .id(8860335000797L)
                .name("Bilko")
                .model("Sun Odyssey 509")
                .modelId(428155400797L)

                .checkIn(LocalTime.of(17, 0))
                .checkOut(LocalTime.of(9, 0))
                .cancellationPolicy("Skippit offers a full refund for cancellations made within 24 hours of booking. For cancellations made up to 7 days after the booking date, a 12% handling fee is retained. For bookings cancelled up to 45 days before the check-in date, a 50% refund of the total amount is applied. Cancellations made within less than 45 days of the check-in date are not eligible for refund. Please be aware that the conditions of our charter partners’ own policies apply. If you have further questions regarding our cancellation policy, please contact our customer support team.")

                .draught(2F)
                .beam(3.82F)
                .length(12.8F)
                .engine("750 hp")
                .fuelCapacity(170)
                .waterCapacity(200)
                .mainsailType("Furling")
                .genoaType("Self Tacking Jib")

                .berths(12)
                .cabins(8)
                .bathrooms(2)
                .minNumberOfPersons(2)
                .maxNumberOfPersosn(8)

                .base(getBase())
                .images(getImages())
                .options(getOptions())
                .equipmentCategories(getEquipmentCategories())

                .build();

        return ResponseEntity.ok(yacht);
    }

    /**
     * Base
     *
     * @return BaseDto
     */
    private BaseDto getBase() {
        return BaseDto.builder()
                .location("Lavrio Port, Laurium")
                .latitude(37.7121809F)
                .longitude(24.0606903F)
                .build();
    }

    /**
     * Images
     *
     * @return List<FileDto>
     */
    private List<FileDto> getImages() {
        String imageUrl = "https://picsum.photos/500/800";

        return Stream.of(1, 2, 3, 4)
                .map(index -> FileDto.builder()
                        .alt("Boat image %s".formatted(index))
                        .filename(imageUrl)
                        .build()
                )
                .collect(Collectors.toList());
    }

    /**
     * Extra Options
     *
     * @return List<YachtOptionDto>
     */
    private List<YachtOptionDto> getOptions() {

        YachtOptionDto option1 = YachtOptionDto.builder()
                .id(1L)
                .code("early.ckeck-in")
                .label("Early check-in")
                .eurocents(1000)
                .priceUnit("per person")
                .build();
        YachtOptionDto option2 = YachtOptionDto.builder()
                .id(2L)
                .code("extra.bedding")
                .label("Extra bedding")
                .eurocents(1000)
                .priceUnit("per person")
                .build();

        return Arrays.asList(option1, option2);
    }

    /**
     * Equipments
     *
     * @return List<EquipmentCategoryDto>
     */
    private List<EquipmentCategoryDto> getEquipmentCategories() {
        EquipmentDto equipment1 = EquipmentDto.builder()
                .id(1L)
                .code("safety.net")
                .label("Safety net")
                .build();
        EquipmentDto equipment2 = EquipmentDto.builder()
                .id(2L)
                .code("deck.shower")
                .label("Deck shower")
                .build();

        EquipmentDto equipment3 = EquipmentDto.builder()
                .id(3L)
                .code("wifi")
                .label("Wi-Fi")
                .build();
        EquipmentDto equipment4 = EquipmentDto.builder()
                .id(4L)
                .code("air.conditioning")
                .label("Air Conditioning")
                .build();

        EquipmentCategoryDto category1 = EquipmentCategoryDto.builder()
                .id(1L)
                .code("outdoor.equipment")
                .label("Outdoor Equipment")
                .items(Arrays.asList(equipment1, equipment2))
                .build();
        EquipmentCategoryDto category2 = EquipmentCategoryDto.builder()
                .id(2L)
                .code("extra.comfort")
                .label("Extra Comfort")
                .items(Arrays.asList(equipment3, equipment4))
                .build();

        return Arrays.asList(category1, category2);
    }
}
