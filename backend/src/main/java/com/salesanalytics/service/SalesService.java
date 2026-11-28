package com.salesanalytics.service;

import com.salesanalytics.dto.DateRangeSummary;
import com.salesanalytics.dto.PeriodSales;
import com.salesanalytics.exception.BadRequestException;
import com.salesanalytics.repository.LookupRepository;
import com.salesanalytics.repository.SalesAnalyticsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Sales Analytics: daily / monthly / quarterly / yearly sales and growth. */
@Service
public class SalesService {

    /** Daily charts get unreadable beyond ~2 years of points. */
    private static final long MAX_DAILY_RANGE_DAYS = 800;

    private final SalesAnalyticsRepository salesRepository;
    private final LookupRepository lookupRepository;

    public SalesService(SalesAnalyticsRepository salesRepository, LookupRepository lookupRepository) {
        this.salesRepository = salesRepository;
        this.lookupRepository = lookupRepository;
    }

    /** Without dates: the last 90 days that exist in the data. */
    public List<PeriodSales> getDailySales(LocalDate startDate, LocalDate endDate) {
        LocalDate end = endDate != null ? endDate : lookupRepository.findMaxOrderDate();
        LocalDate start = startDate != null ? startDate : end.minusDays(89);
        RequestValidator.validateDateRange(start, end);
        if (ChronoUnit.DAYS.between(start, end) > MAX_DAILY_RANGE_DAYS) {
            throw new BadRequestException("Daily sales range may be at most " + MAX_DAILY_RANGE_DAYS + " days");
        }
        return salesRepository.findDaily(start, end);
    }

    public List<PeriodSales> getMonthlySales() {
        return salesRepository.findMonthly();
    }

    public List<PeriodSales> getQuarterlySales() {
        return salesRepository.findQuarterly();
    }

    public List<PeriodSales> getYearlySales() {
        return salesRepository.findYearly();
    }

    /** "Sales between two dates". Both dates are required here. */
    public DateRangeSummary getRangeSummary(LocalDate startDate, LocalDate endDate) {
        RequestValidator.validateDateRange(startDate, endDate);
        return salesRepository.findRangeSummary(startDate, endDate);
    }
}
