package com.hotelpms.controller;

import com.hotelpms.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/occupancy")
    public ResponseEntity<Map<String, Object>> occupancy() {
        return ResponseEntity.ok(reportService.getOccupancyReport());
    }

    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> revenue() {
        return ResponseEntity.ok(reportService.getRevenueReport());
    }
}
