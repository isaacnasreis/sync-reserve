package com.syncreserve.application.mapper;

import com.syncreserve.application.dto.ResourceRequest;
import com.syncreserve.application.dto.ResourceResponse;
import com.syncreserve.domain.model.Resource;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResourceMapper {

    ResourceResponse toResponse(Resource resource);

    Resource toEntity(ResourceRequest request);
}