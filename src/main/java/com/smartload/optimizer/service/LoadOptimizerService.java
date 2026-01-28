package com.smartload.optimizer.service;

import com.smartload.optimizer.dto.OptimizeResponse;
import com.smartload.optimizer.model.Order;
import com.smartload.optimizer.model.Truck;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Optimization is implemented using recursive backtracking with pruning. 
 *
 * Although a DP + bitmask approach is possible (n ≤ 22),
 * backtracking was chosen for better readability and easier integration
 * of multiple constraints (weight, volume, route, hazmat, time windows).
 *
 * Early pruning on constraint violations significantly reduces the
 * effective search space and performs well within given limits.
 */
@Service
public class LoadOptimizerService {

    private long bestPayout;
    private List<Order> bestOrders;

    /**
     * Computes the optimal combination of orders for the given truck.
     *
     * Note:
     * This method is stateless. In a production setup, memoization or
     * in-memory caching (e.g., based on normalized order sets) could be
     * introduced to speed up repeated optimization requests.
     */
    public OptimizeResponse optimize(Truck truck, List<Order> orders) {

        // Reset state per request (stateless behavior)
        this.bestPayout = 0;
        this.bestOrders = new ArrayList<>();

        if (orders == null || orders.isEmpty()) {
            return OptimizeResponse.empty(truck.id());
        }

        List<Order> compatibleOrders = filterCompatibleOrders(truck, orders);

        backtrack(
                compatibleOrders,
                0,
                new ArrayList<>(),
                0L,
                0,
                0,
                truck
        );

        return OptimizeResponse.from(truck, bestOrders, bestPayout);
    }

    /**
     * Recursive backtracking with pruning based on weight and volume constraints.
     */
    private void backtrack(
            List<Order> orders,
            int index,
            List<Order> currentSelection,
            long currentPayout,
            int currentWeight,
            int currentVolume,
            Truck truck
    ) {

        // Prune invalid branches early
        if (currentWeight > truck.maxWeightLbs()
                || currentVolume > truck.maxVolumeCuft()) {
            return;
        }

        // Reached end of decision tree
        if (index == orders.size()) {
            if (currentPayout > bestPayout) {
                bestPayout = currentPayout;
                bestOrders = new ArrayList<>(currentSelection);
            }
            return;
        }

        // Case 1: skip current order
        backtrack(
                orders,
                index + 1,
                currentSelection,
                currentPayout,
                currentWeight,
                currentVolume,
                truck
        );

        // Case 2: take current order
        Order order = orders.get(index);
        currentSelection.add(order);

        backtrack(
                orders,
                index + 1,
                currentSelection,
                currentPayout + order.payoutCents(),
                currentWeight + order.weightLbs(),
                currentVolume + order.volumeCuft(),
                truck
        );

        currentSelection.remove(currentSelection.size() - 1);
    }

    /**
     * Filters orders that are incompatible by route or hazmat constraints.
     * Time-window conflicts are assumed valid per problem statement simplification.
     */
    private List<Order> filterCompatibleOrders(Truck truck, List<Order> orders) {

        if (orders.isEmpty()) {
            return orders;
        }

        String origin = orders.get(0).origin();
        String destination = orders.get(0).destination();

        return orders.stream()
                // route compatibility
                .filter(o -> origin.equals(o.origin()))
                .filter(o -> destination.equals(o.destination()))

                // hazmat compatibility
                .filter(o -> truck.hazmatAllowed() || !o.hazmat())

                // simplified time-window validation
                .filter(o -> !o.pickupDate().isAfter(o.deliveryDate()))

                .toList();
    }
}
