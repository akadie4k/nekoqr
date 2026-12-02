package com.example.nekoqr.mapper;

import com.example.nekoqr.controller.dto.ShortLinkControllerDto;
import com.example.nekoqr.entity.ShortLink;
import com.example.nekoqr.service.spec.ShortLinkServiceSpec;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ShortLinkMapper {

    // Entity -> Service
    @Mapping(target = "shortUrl", expression = "java(baseUrl + \"/\" + link.getShortCode())")
    ShortLinkServiceSpec.ShortLinkResponse toServiceResponse(ShortLink link, @Context String baseUrl);

    // Service -> Entity
    // Database handle
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "shortCode", ignore = true)
    @Mapping(target = "clickCount", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    ShortLink toEntity(ShortLinkServiceSpec.CreateLinkRequest request);

    // Service -> Controller
    ShortLinkControllerDto.ShortLinkResponse toControllerResponse(ShortLinkServiceSpec.ShortLinkResponse response);

    // Controller -> Service
    ShortLinkServiceSpec.CreateLinkRequest toServiceRequest(ShortLinkControllerDto.CreateLinkRequest request);


}
