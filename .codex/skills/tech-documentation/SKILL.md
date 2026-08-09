---
name: tech-documentation
description: Use when writing or editing technical Markdown documentation, README files, architecture notes, workflows, or Mermaid diagrams. Enforces concise, consistent docs and the preferred hand-drawn Mermaid style.
---

# Tech Documentation

Use this skill when creating, editing, or reviewing technical `.md` files,
especially `README.md`, architecture notes, workflow docs, and diagrams.

## Core Style

- Be concise. Prefer the shortest complete explanation.
- Match the current document style before introducing new structure.
- Keep wording consistent across headings, tables, links, and diagrams.
- Prefer project domain names over generic labels.
- Avoid repeating information already visible in commands, tables, or diagrams.
- Do not add broad background sections unless they help the reader act.

## Markdown Structure

- Start with the purpose, then usage, then details.
- Use short headings with title case.
- Use tables for compact comparisons and command references.
- Use bullets for short facts only; avoid deep nesting.
- Keep code fences focused and runnable.
- Use relative links for local docs.
- If a document becomes large, split it into focused files and link between them.
- If the README explains the core story well, keep secondary docs optional and linked, not duplicated.

## Safety

- Do not include local machine paths such as `/home/name/...`, `/Users/name/...`, or workspace-specific tool paths.
- Prefer portable commands like `mvn clean verify`, `npm run build`, or documented environment variables.
- Do not include secrets, tokens, credentials, private keys, passwords, or personal access tokens.
- Do not include confidential business details, internal hostnames, private customer data, or unpublished operational details.
- If a command needs local setup, document the requirement generically instead of using one contributor's machine path.
- Use placeholders only when useful, for example `<repository-url>` or `<api-token>`, and clearly state that real secrets must not be committed.

## Diagram Guidance

- Prefer one clear diagram over several detailed diagrams.
- Diagram the story, not every class.
- Show stable boundaries, changed parts, and data/test flow.
- Use business labels, for example `InvoiceResource`, `InvoiceFacade`, `OrderService`, `Trace ZIPs`.
- Avoid noisy ownership arrows like `contains` when nested boxes or grouped labels can show structure.
- Keep diagrams readable in GitHub light and dark modes.

## Preferred Mermaid Style

Use Mermaid because GitHub renders it natively. For architecture diagrams, prefer the current hand-drawn style:

```mermaid
%%{init: {"theme": "base", "look": "handDrawn", "themeVariables": {"fontFamily": "Inter, ui-sans-serif, system-ui", "primaryTextColor": "#1f2937", "lineColor": "#6b7280"}}}%%
flowchart TB
    Request["Same request scenarios<br/>POST invoice"]
    Compare["Compare trace ZIPs<br/>HTML report"]

    subgraph Before["Before: legacy branch"]
        direction TB
        LegacyWar["golden-master-demo.war<br/><br/>InvoiceResource<br/>POST /invoices<br/>↓<br/>InvoiceFacade<br/>↓ CDI<br/>OrderService"]
        LegacyTrace["Golden master traces"]
        LegacyWar -. "capture facade input/output" .-> LegacyTrace
    end

    subgraph After["After: refactored branch"]
        direction LR
        InvoicingWar["invoicing.war<br/><br/>InvoiceResource<br/>POST /invoices<br/>↓<br/>InvoiceFacade<br/>↓<br/>OrderRestClient"]
        RestCall["HTTP REST"]
        OrderWar["order-management.war<br/><br/>OrderApiResource<br/>↓<br/>OrderService"]
        RefactoredTrace["Candidate traces"]

        InvoicingWar --> RestCall --> OrderWar
        InvoicingWar -. "capture same facade boundary" .-> RefactoredTrace
    end

    Request --> Before
    Request --> After
    LegacyTrace --> Compare
    RefactoredTrace --> Compare

    classDef scenario fill:#f8fafc,stroke:#64748b,stroke-width:2px,color:#111827;
    classDef legacy fill:#fef3c7,stroke:#d97706,stroke-width:3px,color:#111827;
    classDef refactor fill:#dbeafe,stroke:#2563eb,stroke-width:3px,color:#111827;
    classDef trace fill:#f3e8ff,stroke:#7c3aed,stroke-width:2px,color:#111827;
    classDef result fill:#dcfce7,stroke:#16a34a,stroke-width:3px,color:#111827;

    class Request scenario;
    class LegacyWar legacy;
    class InvoicingWar,RestCall,OrderWar refactor;
    class LegacyTrace,RefactoredTrace trace;
    class Compare result;
```

## Review Checklist

- The doc answers what the reader needs without extra prose.
- Terminology matches the repository.
- Diagram labels are understandable without reading the code.
- Links point to existing files.
- Large content is split and linked.
- No local machine paths, secrets, or confidential details are included.
- Markdown renders cleanly on GitHub.
