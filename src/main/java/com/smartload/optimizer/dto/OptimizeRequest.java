package com.smartload.optimizer.dto;

import com.smartload.optimizer.model.Order;
import com.smartload.optimizer.model.Truck;

import java.util.List;

public class OptimizeRequest {
    private Truck truck;
    private List<Order> orders;

    public Truck getTruck() { return truck; }
    public List<Order> getOrders() { return orders; }
}