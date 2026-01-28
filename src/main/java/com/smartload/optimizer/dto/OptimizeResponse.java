package com.smartload.optimizer.dto;

import com.smartload.optimizer.model.Order;
import com.smartload.optimizer.model.Truck;

import java.util.List;

public record OptimizeResponse(
        String truckId,
        List<String> selectedOrderIds,
        long totalPayoutCents,
        int totalWeightLbs,
        int totalVolumeCuft,
        double utilizationWeightPercent,
        double utilizationVolumePercent
) {

    public static OptimizeResponse from(
            Truck truck,
            List<Order> orders,
            long totalPayoutCents
    ) {

        int totalWeight = orders.stream()
                .mapToInt(Order::weightLbs)
                .sum();

        int totalVolume = orders.stream()
                .mapToInt(Order::volumeCuft)
                .sum();

        double weightUtilization =
                round((totalWeight * 100.0) / truck.maxWeightLbs());

        double volumeUtilization =
                round((totalVolume * 100.0) / truck.maxVolumeCuft());

        List<String> orderIds = orders.stream()
                .map(Order::id)
                .toList();

        return new OptimizeResponse(
                truck.id(),
                orderIds,
                totalPayoutCents,
                totalWeight,
                totalVolume,
                weightUtilization,
                volumeUtilization
        );
    }

    public static OptimizeResponse empty(String truckId) {
        return new OptimizeResponse(
                truckId,
                List.of(),
                0L,
                0,
                0,
                0.0,
                0.0
        );
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
