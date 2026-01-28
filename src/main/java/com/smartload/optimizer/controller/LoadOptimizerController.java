package com.smartload.optimizer.controller;

import com.smartload.optimizer.dto.OptimizeRequest;
import com.smartload.optimizer.dto.OptimizeResponse;
import com.smartload.optimizer.exception.PayloadTooLargeException;
import com.smartload.optimizer.service.LoadOptimizerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/load-optimizer")
public class LoadOptimizerController {

    private static final int MAX_ORDERS_ALLOWED = 22;

    private final LoadOptimizerService service;

    public LoadOptimizerController(LoadOptimizerService service) {
        this.service = service;
    }

    @PostMapping("/optimize")
    public ResponseEntity<OptimizeResponse> optimize(
            @RequestBody OptimizeRequest request
    ) {

        // ---- basic validations (400) ----
        if (request == null || request.getTruck() == null) {
            throw new IllegalArgumentException("Truck details are required");
        }

        if (request.getOrders() == null) {
            throw new IllegalArgumentException("Orders list cannot be null");
        }

        // ---- payload size validation (413) ----
        if (request.getOrders().size() > MAX_ORDERS_ALLOWED) {
            throw new PayloadTooLargeException(
                    "Maximum " + MAX_ORDERS_ALLOWED + " orders are allowed"
            );
        }

        OptimizeResponse response =
                service.optimize(request.getTruck(), request.getOrders());

        return ResponseEntity.ok(response);
    }
}
