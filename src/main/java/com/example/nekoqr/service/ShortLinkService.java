package com.example.nekoqr.service;

import com.example.nekoqr.service.spec.ShortLinkServiceSpec;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ShortLinkService {

    // create
    ShortLinkServiceSpec.ShortLinkResponse create(ShortLinkServiceSpec.CreateLinkRequest request);

    // read (Pagination)
    Page<ShortLinkServiceSpec.ShortLinkResponse> list(Pageable pageable);

    // read
    ShortLinkServiceSpec.ShortLinkResponse getByCode(String code);

    // update clickCount and redirect
    String resolve(String code);

    // delete (deactive link)
    void deactivate(String code);

    // QR code PNG points to the short URL of link.
    byte[] getQrCode(String code, int size);

}
