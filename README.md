# SmartLoad Optimization API

This service selects the optimal combination of shipment orders for a given truck while respecting weight, volume, route, time-window, and hazmat constraints.

## Approach
- Modeled as a constrained optimization problem similar to the 0/1 knapsack problem.
- Since the number of orders is limited (≤ 22), recursive backtracking with pruning is used instead of a full DP table.
- Early pruning on weight, volume, route, hazmat, and date-window constraints significantly reduces the search space.

## Performance Considerations
- Worst-case time complexity is O(2^n), where n is the number of orders.
- With aggressive pruning and n ≤ 22, the solution consistently performs within the required time limits.
- The service is stateless; memoization or in-memory caching could be introduced for repeated optimization requests.

## Assumptions
- All selected orders must share the same origin and destination.
- Hazmat orders are ignored if the truck does not support hazmat.
- Monetary values are handled strictly in integer cents (no floating-point arithmetic).

## How to Run
```bash
docker compose up --build
```

Service will be available at:  
http://localhost:8080

## Health Check
```bash
curl http://localhost:8080/healthz
```

## API
### Optimize Load
```
POST /api/v1/load-optimizer/optimize
```

## Example Request
```bash
curl -X POST http://localhost:8080/api/v1/load-optimizer/optimize \
  -H "Content-Type: application/json" \
  -d @sample-request.json
```
