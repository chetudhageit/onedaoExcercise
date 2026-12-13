package com.onedao.exercise.dto;

import java.math.BigDecimal;

public record DashboardResponse(UserResponse user, long totalProducts, long myProducts, long totalStock, BigDecimal inventoryValue) {
}
