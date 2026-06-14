package com.bekarys.taskhub.util;

import com.bekarys.taskhub.exception.ValidationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtils {

    private static final int MAX_PAGE_SIZE = 100;

    private PaginationUtils() {
    }

    public static Pageable createPageable(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new ValidationException("Page index must not be negative");
        }

        if (size < 1) {
            throw new ValidationException("Page size must be at least 1");
        }

        if (size > MAX_PAGE_SIZE) {
            throw new ValidationException("Page size must not be greater than " + MAX_PAGE_SIZE);
        }

        Sort.Direction sortDirection = parseSortDirection(direction);

        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
    }

    private static Sort.Direction parseSortDirection(String direction) {
        if (direction == null || direction.isBlank()) {
            return Sort.Direction.DESC;
        }

        try {
            return Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("Sort direction must be ASC or DESC");
        }
    }
}