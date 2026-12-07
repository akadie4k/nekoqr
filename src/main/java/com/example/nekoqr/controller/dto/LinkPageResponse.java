package com.example.nekoqr.controller.dto;

import lombok.Data;

import java.util.List;

@Data
public class LinkPageResponse {

    private List<ShortLinkControllerDto.ShortLinkResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

}
