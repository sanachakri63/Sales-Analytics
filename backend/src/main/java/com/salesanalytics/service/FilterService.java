package com.salesanalytics.service;

import com.salesanalytics.dto.FilterOptions;
import com.salesanalytics.repository.LookupRepository;
import org.springframework.stereotype.Service;

/** Dropdown values, so Angular never hardcodes region or category names. */
@Service
public class FilterService {

    private final LookupRepository lookupRepository;

    public FilterService(LookupRepository lookupRepository) {
        this.lookupRepository = lookupRepository;
    }

    public FilterOptions getFilterOptions() {
        return new FilterOptions(
                lookupRepository.findRegionNames(),
                lookupRepository.findCategoryNames(),
                lookupRepository.findCategoryOptions(),
                lookupRepository.findSegments(),
                lookupRepository.findMinOrderDate(),
                lookupRepository.findMaxOrderDate());
    }
}
