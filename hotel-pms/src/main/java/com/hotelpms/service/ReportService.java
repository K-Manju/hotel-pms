package com.hotelpms.service;

import java.util.Map;

public interface ReportService {
    Map<String, Object> getOccupancyReport();
    Map<String, Object> getRevenueReport();
}
