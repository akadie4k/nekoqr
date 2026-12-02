package com.example.nekoqr.controller;

import com.example.nekoqr.controller.dto.ShortLinkControllerDto;
import com.example.nekoqr.mapper.ShortLinkMapper;
import com.example.nekoqr.service.ShortLinkService;
import com.example.nekoqr.service.spec.ShortLinkServiceSpec;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/links")
public class ShortLinkController {

    private final ShortLinkMapper mapper;
    private final ShortLinkService shortLinkService;

    @PostMapping
    public ResponseEntity<ShortLinkControllerDto.ShortLinkResponse> create(
            @Valid @RequestBody ShortLinkControllerDto.CreateLinkRequest request
    ) {

        ShortLinkServiceSpec.ShortLinkResponse created = shortLinkService.create(mapper.toServiceRequest(request));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{code}")
                .buildAndExpand(created.getShortCode())
                .toUri();

        return ResponseEntity.created(location)
                .body(mapper.toControllerResponse(created));
    }

}
