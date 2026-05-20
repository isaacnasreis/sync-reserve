package com.syncreserve.application.mapper;

import com.syncreserve.application.dto.ReservationResponse;
import com.syncreserve.domain.model.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReservationMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userName", source = "user.name")
    @Mapping(target = "resourceId", source = "resource.id")
    @Mapping(target = "resourceName", source = "resource.name")
    @Mapping(target = "resourceCategory", source = "resource.category")
    ReservationResponse toResponse(Reservation reservation);
}