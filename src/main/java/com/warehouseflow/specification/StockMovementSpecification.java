package com.warehouseflow.specification;

import com.warehouseflow.entity.MovementType;
import com.warehouseflow.entity.StockMovement;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class StockMovementSpecification {

    public static Specification<StockMovement> withFilters(
            Long warehouseId,
            Long productId,
            MovementType type,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return (root, query, criteriaBuilder) -> {

            var predicate =
                    criteriaBuilder.conjunction();

            if (warehouseId != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("inventory")
                                        .get("warehouse")
                                        .get("id"),
                                warehouseId
                        )
                );
            }

            if (productId != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("inventory")
                                        .get("product")
                                        .get("id"),
                                productId
                        )
                );
            }

            if (type != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("type"),
                                type
                        )
                );
            }

            if (startDate != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                startDate
                        )
                );
            }

            if (endDate != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("createdAt"),
                                endDate
                        )
                );
            }

            return predicate;
        };
    }
}