package com.example.nekoqr.controller;

import com.example.nekoqr.controller.dto.LinkPageResponse;
import com.example.nekoqr.controller.dto.ShortLinkControllerDto;
import com.example.nekoqr.mapper.ShortLinkMapper;
import com.example.nekoqr.service.ShortLinkService;
import com.example.nekoqr.service.spec.ShortLinkServiceSpec;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/links")
public class ShortLinkController {

    private final ShortLinkMapper mapper;
    private final ShortLinkService shortLinkService;

    private static final int MIN_QR_SIZE = 100;
    private static final int MAX_QR_SIZE = 1000;

    // create link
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

    // read
    @GetMapping
    public LinkPageResponse list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100); // MAX PAGE SIZE

        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by("id").descending());

        Page<ShortLinkControllerDto.ShortLinkResponse> result = shortLinkService.list(pageable)
                .map(mapper::toControllerResponse);

        LinkPageResponse response = new LinkPageResponse();
        response.setContent(result.getContent());
        response.setPage(result.getNumber());
        response.setSize(result.getSize());
        response.setTotalElements(result.getTotalElements());
        response.setTotalPages(result.getTotalPages());

        return response;
    }

    // Deactivate a link. Returns 204 No Content.
    // /api/v1/links/{code}
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deactivate(
            @PathVariable String code
    ) {
        shortLinkService.deactivate(code);

        return ResponseEntity
                .noContent() // 204
                .build();
    }

    // Details of link, GET /api/v1/links/{code}
    @GetMapping("/{code}")
    public ShortLinkControllerDto.ShortLinkResponse get(
            @PathVariable String code)
    {

        return mapper.toControllerResponse(shortLinkService.getByCode(code));

    }

    // QR code image for a link
    // GET /api/v1/links/{code}/qr?size=300
    @GetMapping("/{code}/qr")
    public ResponseEntity<byte[]> qrCode(
            @PathVariable String code,
            @RequestParam(defaultValue = "300") int size)
    {

        int safeSize = Math.min(Math.max(size, MIN_QR_SIZE), MAX_QR_SIZE);
        byte[] png = shortLinkService.getQrCode(code, safeSize);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(png);

    }

}
