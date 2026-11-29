package com.example.nekoqr.service;

import com.example.nekoqr.service.spec.ShortLinkServiceSpec;

public interface ShortLinkService {

    // create
    ShortLinkServiceSpec.ShortLinkResponse create(ShortLinkServiceSpec.CreateLinkRequest request);

}
