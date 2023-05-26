package com.tnt.skipper.nausys.dto;

import lombok.Data;

import java.util.List;

@Data
public class NAUSYS_RestYacht {
    private Long id;
    private String name;
    private Long companyId;
    private Long baseId;
    private Long locationId;
    private Long yachtModelId;
    private Boolean internalUse;
    private Float draft;
    private Integer cabins;
    private Integer cabinsCrew;
    private Integer berthsCabin;
    private Integer berthsSalon;
    private Integer berthsCrew;
    private Integer berthsTotal;
    private Integer maxPersons;
    private Integer wc;
    private Integer wcCrew;
    private Integer buildYear;
    private Integer renewed;
    private Integer launchedYear;
    private Integer engines;
    private Float enginePower;
    private Long steeringTypeId;
    private Long sailTypeId;
    private Integer sailRenewed;
    private Long genoaTypeId;
    private Integer genoaRenewed;
    private List<NAUSYS_RestYachtEquipment> standardYachtEquipment;
    private NAUSYS_RestEuminia euminia;
    private Boolean fourStarCharter;
    private String mainPictureUrl;
    private List<String> picturesURL;
    private List<NAUSYS_RestYachtPicture> pictures;
    private Float commission;
    private Float deposit;
    private Float depositWhenInsured;
    private String depositCurrency;
    private Float maxDiscount;
    private List<NAUSYS_RestYachtSeason> seasonSpecificData;
    private Boolean needsOptionApproval;
    private Boolean canMakeBookingFixed;
    private List<Long> flagsid;
    private String charterType;
    private Integer fuelTank;
    private Integer waterTank;
    private Float mastLength;
    private String propulsionType;
    private List<NAUSYS_RestOneWayPeriod> oneWayPeriods;
    private Integer numberOfRudderBlades;
    private Long engineBuilderId;
    private String hullColor;
    private Float thirdPartyInsuranceAmount;
    private String thirdPartyInsuranceCurrency;
    private List<NAUSYS_RestYachtCheckInPeriod> checkInPeriods;
    private Integer engineBuildYear;
    private String fuelType;
    private String crewedCharterType;
    private String highlights;
    private String note;
    private Integer engineRenewedYear;
}
