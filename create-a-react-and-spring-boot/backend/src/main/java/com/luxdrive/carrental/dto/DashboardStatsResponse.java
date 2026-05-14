package com.luxdrive.carrental.dto;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        Long cars,
        Long bookings,
        Long customers,
        BigDecimal revenue) {
}
