package com.example.nekoqr.service.impl;

import com.example.nekoqr.config.ShortCodeProperties;
import com.example.nekoqr.entity.ShortLink;
import com.example.nekoqr.exception.AliasAlreadyTakenException;
import com.example.nekoqr.exception.LinkExpiredException;
import com.example.nekoqr.exception.LinkNotFoundException;
import com.example.nekoqr.exception.ShortCodeGenerationException;
import com.example.nekoqr.mapper.ShortLinkMapper;
import com.example.nekoqr.repository.ShortLinkRepository;
import com.example.nekoqr.service.QrCodeGenerator;
import com.example.nekoqr.service.ShortCodeGenerator;
import com.example.nekoqr.service.ShortLinkService;
import com.example.nekoqr.service.spec.ShortLinkServiceSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ShortLinkServiceImpl implements ShortLinkService {

    private final ShortLinkRepository shortLinkRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final ShortCodeProperties shortCodeProperties;
    private final ShortLinkMapper mapper;
    private final QrCodeGenerator qrCodeGenerator;

    @Value("${neko.base-url}")
    private String baseUrl;

    // Insert
    @Override
    @Transactional
    public ShortLinkServiceSpec.ShortLinkResponse create(ShortLinkServiceSpec.CreateLinkRequest request) {

        // 1.Pick user alias, or use a random code
        String code = resolveCode(request.getCustomAlias());

        // 2.Set Entity clickCount = 0 and isActive = true (entity defaults)
        ShortLink link = new ShortLink()
                .setShortCode(code)
                .setOriginalUrl(request.getOriginalUrl())
                .setExpiresAt(request.getExpiresAt());

        // 3.Save
        link = shortLinkRepository.save(link);

        // 4. Return Dto
        return mapper.toServiceResponse(link, baseUrl);


    }

    // Select
    @Override
    @Transactional(readOnly = true)
    public Page<ShortLinkServiceSpec.ShortLinkResponse> list(Pageable pageable) {
        return shortLinkRepository.findAll(pageable)
                .map(link -> mapper.toServiceResponse(link, baseUrl));
    }

    // Select by shortCode
    @Override
    @Transactional(readOnly = true)
    public ShortLinkServiceSpec.ShortLinkResponse getByCode(String code) {

        ShortLink link = shortLinkRepository.findByShortCode(code)
                .orElseThrow(() -> new LinkNotFoundException(code));
        return mapper.toServiceResponse(link, baseUrl);
    }

    // Redirect: count the click, then return where to go
    @Override
    @Transactional
    public String resolve(String code) {
        int updated = shortLinkRepository.incrementClickCount(code, LocalDateTime.now());

        ShortLink link = shortLinkRepository.findByShortCode(code)
                .orElseThrow(() -> new LinkNotFoundException(code));

        // The link exists but was not counted it is inactive or expired
        if (updated == 0) {
            throw new LinkExpiredException(code);
        }

        return link.getOriginalUrl();
    }

    // Deactivates a link
    @Override
    @Transactional
    public void deactivate(String code) {

        // Check
        ShortLink link = shortLinkRepository.findByShortCode(code)
                .orElseThrow(() -> new LinkNotFoundException(code));

        // Deactivate link, but data stay in database
        link.setIsActive(false);

    }

    // QR encodes the short URL (not the original)
    @Override
    @Transactional(readOnly = true)
    public byte[] getQrCode(String code, int size) {

        // Check
        ShortLink link = shortLinkRepository.findByShortCode(code)
                .orElseThrow(() -> new LinkNotFoundException(code));

        // Deactivate or expire
        if (!isUsable(link)) {
            throw new LinkExpiredException(code);
        }

        String shortUrl = baseUrl + "/" + code;
        return qrCodeGenerator.toPng(shortUrl, size);

    }


    // Use the alias if the user gave, if not generate a random code
    private String resolveCode(String customAlias) {

        if (customAlias == null || customAlias.isBlank()) {
            return generateUniqueCode();
        }

        if (shortLinkRepository.existsByShortCode(customAlias)) {
            throw new AliasAlreadyTakenException(customAlias);
        }

        return customAlias;

    }

    // Generates a code that is not use yet
    private String generateUniqueCode() {

        for (int i = 0; i < shortCodeProperties.getMaxAttempts(); i++) {
            String code = shortCodeGenerator.getBase62();

            // Already use try another random code
            if (!shortLinkRepository.existsByShortCode(code)) {
                return code;
            }

        }
        // Every attempt collision, stop after maxAttempts
        throw new ShortCodeGenerationException("Could not generate a unique short code");

    }

    // Active and not past its expiry date
    private boolean isUsable(ShortLink link) {
        boolean expired = link.getExpiresAt() != null
                && !link.getExpiresAt().isAfter(LocalDateTime.now());
        return Boolean.TRUE.equals(link.getIsActive()) && !expired;
    }

}
