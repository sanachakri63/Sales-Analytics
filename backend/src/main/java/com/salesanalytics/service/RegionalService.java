package com.salesanalytics.service;

import com.salesanalytics.dto.CitySales;
import com.salesanalytics.dto.RegionSales;
import com.salesanalytics.dto.StateSales;
import com.salesanalytics.repository.DashboardRepository;
import com.salesanalytics.repository.RegionalAnalyticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Regional Analytics. */
@Service
public class RegionalService {

    private final RegionalAnalyticsRepository regionalRepository;
    private final DashboardRepository dashboardRepository;

    public RegionalService(RegionalAnalyticsRepository regionalRepository,
                           DashboardRepository dashboardRepository) {
        this.regionalRepository = regionalRepository;
        this.dashboardRepository = dashboardRepository;
    }

    public List<RegionSales> getRegionPerformance() {
        return dashboardRepository.findRegionSales();
    }

    public List<StateSales> getStateSales(String region, int limit) {
        RequestValidator.validateLimit(limit);
        return regionalRepository.findStateSales(RequestValidator.blankToNull(region), limit);
    }

    public List<CitySales> getCitySales(String region, String state, int limit) {
        RequestValidator.validateLimit(limit);
        return regionalRepository.findCitySales(RequestValidator.blankToNull(region),
                RequestValidator.blankToNull(state), limit);
    }
}
