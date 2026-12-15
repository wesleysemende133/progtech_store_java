package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.input.GetPlatformRevenueSummaryUseCase;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/admin/revenue")
public class AdminRevenueController {

    private final GetPlatformRevenueSummaryUseCase getPlatformRevenueSummaryUseCase;

    public AdminRevenueController(GetPlatformRevenueSummaryUseCase getPlatformRevenueSummaryUseCase) {
        this.getPlatformRevenueSummaryUseCase = getPlatformRevenueSummaryUseCase;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GetPlatformRevenueSummaryUseCase.RevenueSummary> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to
    ) {
        return ResponseEntity.ok(getPlatformRevenueSummaryUseCase.getSummary(from, to));
    }
}