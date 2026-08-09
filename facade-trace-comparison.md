# Facade Trace Comparison

Golden master traces were captured from commit `556478b` after adding `facade-interceptor` to the monolith.

Candidate traces were captured from the intentionally broken REST refactor branch after splitting `invoicing` and `order-management`.

## Scenarios

| Scenario | Request |
| --- | --- |
| Create invoice for `O-100` | `POST /invoices` with `taxRate: 0.20` |
| Create invoice for `O-200` | `POST /invoices` with `taxRate: 0.10` |

## Result

| Report | Status |
| --- | --- |
| `facade-trace-comparison.html` | Failed, critical differences detected |

The `refactored-failed` branch serializes the order total as `amount` instead of `total`. The invoicing service receives a malformed `OrderDto`, so invoice creation fails and the facade traces no longer match the golden master.

## Artifacts

| File | Role |
| --- | --- |
| `golden-facade-traces.zip` | Monolith facade traces |
| `candidate-facade-traces.zip` | REST refactor facade traces |
| `facade-trace-comparison.html` | Generated comparison report |
