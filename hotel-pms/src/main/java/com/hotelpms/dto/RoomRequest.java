package com.hotelpms.dto;

import com.hotelpms.entity.RoomStatus;
import com.hotelpms.entity.RoomType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class RoomRequest {
    @NotBlank
    private String roomNumber;

    @NotNull
    private RoomType roomType;

    @NotNull
    @Positive
    private BigDecimal pricePerNight;

    @NotNull
    private Integer floor;

    @NotNull
    private Integer capacity;

    private RoomStatus status;

    private String description;
}
