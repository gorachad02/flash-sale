package com.ecommerce.sale.flashSale.domain;

import com.ecommerce.sale.flashSale.domain.exceptions.InvalidTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record TimeWindow(
        LocalDate saleDate,
        LocalTime startTime,
        LocalTime endTime
) {

    public TimeWindow {
        Objects.requireNonNull(saleDate, "Sale date required");
        Objects.requireNonNull(startTime, "Sale start time required");
        Objects.requireNonNull(endTime, "Sale end time required");

        if (endTime.isBefore(startTime))
            throw new InvalidTimeException("Sale end time: " + endTime + " can not be before sale starting time: " + startTime);
    }

    public static TimeWindow create(LocalDate saleDate, LocalTime startTime, LocalTime endTime) {

        if (saleDate.equals(LocalDate.now()))
            throw new IllegalArgumentException("Sale date can not be set on the same date, it must be at least one day before");

        return new TimeWindow(
                saleDate,
                startTime.truncatedTo(ChronoUnit.MINUTES),
                endTime.truncatedTo(ChronoUnit.MINUTES)
        );
    }
}
