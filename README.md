# Blog Golden Master Testing

> Runnable Jakarta EE reference project for a legacy invoicing monolith.

This branch shows the legacy monolith. `InvoiceResource` calls `InvoiceFacade`, and the facade calls `OrderService` directly with CDI inside one WAR. That service returns the internal `Order` business model, so invoicing is coupled to order-management implementation types.

> [!TIP]
> Start with `./startup.sh -d legacy`, then open [`http/README.md`](http/README.md) to replay requests from your IDE.

## 🧭 At A Glance

| Area | Details |
| --- | --- |
| Runtime | Java 21, Jakarta EE 10, WildFly 31 |
| Packaging | One Dockerized WildFly WAR |
| Branches | `legacy`, `refactored`, and `refactored-failed` |
| Test strategy | Unit tests around order lookup and invoice calculation |

## 📌 Application Specification

This sample protects one business behavior: creating an invoice for an existing order.

| Area | Responsibility |
| --- | --- |
| Invoicing | Exposes `POST /invoices`, calculates tax, and returns the invoice |
| Order management | Owns orders and order lines |
| Legacy coupling | `InvoiceFacade` calls `OrderService` directly and receives the `Order` business model |
| Future refactor contract | `InvoiceFacade` calls order management over REST and receives `OrderDto` |

## 🌿 Branch Story

| Branch | Architecture | Call Style |
| --- | --- | --- |
| `legacy` | Invoicing and order management packaged in one WAR | `InvoiceFacade` calls `OrderService` and receives `Order` business model |
| `refactored` | Invoicing and order management packaged as separate WARs | `InvoiceFacade` calls REST and receives `OrderDto` contract |
| `refactored-failed` | Same split as `refactored`, with a deliberate REST mapping bug | Golden master comparison fails and documents the regression |

> [!IMPORTANT]
> `InvoiceFacade` is the migration boundary. The refactor branch adds tracing there before replacing the direct CDI call.

## 🧱 Legacy Vs Refactored

```mermaid
%%{init: {"theme": "base", "look": "handDrawn", "themeVariables": {"fontFamily": "Inter, ui-sans-serif, system-ui", "primaryTextColor": "#1f2937", "lineColor": "#6b7280"}}}%%
flowchart TB
    Request["Same request scenarios<br/>POST invoice"]
    Compare["Refactor target<br/>same invoice behavior"]

    subgraph Before["Before: legacy branch"]
        direction TB
        LegacyWar["golden-master-demo.war<br/><br/>InvoiceResource<br/>POST /invoices<br/>↓<br/>InvoiceFacade<br/>↓ CDI<br/>OrderService<br/>↓<br/>Order business model"]
    end

    subgraph After["After: refactored branch"]
        direction LR
        InvoicingWar["invoicing.war<br/><br/>InvoiceResource<br/>POST /invoices<br/>↓<br/>InvoiceFacade<br/>↓<br/>OrderRestClient<br/>↓<br/>OrderDto contract"]
        RestCall["HTTP REST"]
        OrderWar["order-management.war<br/><br/>OrderApiResource<br/>↓<br/>OrderService"]
        InvoicingWar --> RestCall --> OrderWar
    end

    Request --> Before
    Request --> After
    Before --> Compare
    After --> Compare

    classDef scenario fill:#f8fafc,stroke:#64748b,stroke-width:2px,color:#111827;
    classDef legacy fill:#fef3c7,stroke:#d97706,stroke-width:3px,color:#111827;
    classDef refactor fill:#dbeafe,stroke:#2563eb,stroke-width:3px,color:#111827;
    classDef result fill:#dcfce7,stroke:#16a34a,stroke-width:3px,color:#111827;

    class Request scenario;
    class LegacyWar legacy;
    class InvoicingWar,RestCall,OrderWar refactor;
    class Compare result;
```

## 🚀 Quick Start

Start the current branch in detached Docker mode:

```bash
./startup.sh -d
```

Start a specific branch:

```bash
./startup.sh -d legacy
./startup.sh -d refactored
./startup.sh -d refactored-failed
```

Stop the application:

```bash
./stop.sh
```

Use another host port if `8080` is already used:

```bash
PORT=8081 ./startup.sh -d legacy
```

## 🔗 Useful URLs

| Branch | Endpoint |
| --- | --- |
| `legacy` invoice creation | `http://localhost:8080/golden-master-demo/api/invoices` |
| `refactored` invoice creation | `http://localhost:8080/invoicing/api/invoices` |
| `refactored-failed` invoice creation | `http://localhost:8080/invoicing/api/invoices` |
| `refactored` order API | `http://localhost:8080/order-management/api/orders/O-100` |

## 🧪 Build And Test

Run the build with Maven:

```bash
mvn clean verify
```

## 🗂️ Key Files

| File | Role |
| --- | --- |
| `monolith/src/main/java/com/example/invoicing/InvoiceResource.java` | Public invoicing API for invoice creation |
| `monolith/src/main/java/com/example/invoicing/InvoiceFacade.java` | Migration boundary using CDI |
| `monolith/src/main/java/com/example/ordermanagement/order/OrderService.java` | Order management service called by invoicing |
| `monolith/src/main/java/com/example/ordermanagement/order/Order.java` | Internal business model returned by `OrderService` |

## ⚠️ Notes

- The legacy branch intentionally keeps invoicing coupled to the order-management business model.
- The `refactored-failed` branch is intentionally broken for demonstrating a failing comparison report.

## © Copyright

Copyright (c) 2026 Mustapha Zouari.

Website: https://mustapha-zouari.com
