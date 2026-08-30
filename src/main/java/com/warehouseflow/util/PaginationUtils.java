package com.warehouseflow.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.Set;

import static com.warehouseflow.util.PaginationConstants.MAX_SIZE;

public final class PaginationUtils {

    private PaginationUtils() {
    }

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            PaginationConstants.SORT_BY_ID,
            PaginationConstants.SORT_BY_CREATED_AT,
            PaginationConstants.SORT_BY_TYPE,
            PaginationConstants.SORT_BY_QUANTITY
    );

    public static Pageable createPageable(
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and " + MAX_SIZE
            );
        }

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field. Allowed values are: "
                            + String.join(", ", ALLOWED_SORT_FIELDS)
            );
        }

        Sort.Direction sortDirection;

        if (direction.equalsIgnoreCase("asc")) {
            sortDirection = Sort.Direction.ASC;
        } else if (direction.equalsIgnoreCase("desc")) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new IllegalArgumentException(
                    "Direction must be either asc or desc"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );
    }
}