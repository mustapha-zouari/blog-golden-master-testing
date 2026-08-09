# Facade Trace Comparison

Golden master traces were captured from commit `556478b` after adding `facade-interceptor` to the monolith.

Candidate traces were captured from the REST refactor branch after splitting `invoicing` and `order-management`.

## Scenarios

| Scenario | Request |
| --- | --- |
| Create invoice for `O-100` | `POST /invoices` with `taxRate: 0.20` |
| Create invoice for `O-200` | `POST /invoices` with `taxRate: 0.10` |

## Result

| Report | Status |
| --- | --- |
| `facade-trace-comparison.html` | Passed, no critical differences detected |

## Artifacts

| File | Role |
| --- | --- |
| `golden-facade-traces.zip` | Monolith facade traces |
| `candidate-facade-traces.zip` | REST refactor facade traces |
| `facade-trace-comparison.html` | Generated comparison report |
