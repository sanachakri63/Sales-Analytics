package com.salesanalytics.controller;

import com.salesanalytics.dto.CitySales;
import com.salesanalytics.dto.RegionSales;
import com.salesanalytics.dto.StateSales;
import com.salesanalytics.service.RegionalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Regional Analytics endpoints. */
@RestController
@RequestMapping("/api/regions")
public class RegionalController {

    private final RegionalService service;

    public RegionalController(RegionalService service) {
        this.service = service;
    }

    /** GET /api/regions/performance  (revenue, profit, margin, rank per region) */
    @GetMapping("/performance")
    public List<RegionSales> performance() {
        return service.getRegionPerformance();
    }

    /** GET /api/regions/states?region=West&limit=15 */
    @GetMapping("/states")
    public List<StateSales> states(@RequestParam(required = false) String region,
                                   @RequestParam(defaultValue = "15") int limit) {
        return service.getStateSales(region, limit);
    }

    /** GET /api/regions/cities?region=West&state=California&limit=15 */
    @GetMapping("/cities")
    public List<CitySales> cities(@RequestParam(required = false) String region,
                                  @RequestParam(required = false) String state,
                                  @RequestParam(defaultValue = "15") int limit) {
        return service.getCitySales(region, state, limit);
    }
}
