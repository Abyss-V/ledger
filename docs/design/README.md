# LedgerFlow design diagrams

Reconstructed from the backend archive `ledgerflow (4)(1).zip` (December 10, 2026). The original design files were unavailable. These are editable replacement documents, not modifications to the original drawings.

| Diagram | Rendered | Editable source |
|---|---|---|
| Physical database ERD | [SVG](erd.svg) | [DBML](erd.dbml), [Graphviz](erd.dot) |
| JPA domain class diagram | [SVG](class-diagram.svg) | [Graphviz](class-diagram.dot) |
| Application class dependencies | [SVG](service-class-diagram.svg) | [Graphviz](service-class-diagram.dot) |
| Signup sequence | [SVG](signup-sequence.svg) | [Mermaid](signup-sequence.mmd) |
| Transfer sequence | [SVG](transaction-sequence.svg) | [Mermaid](transaction-sequence.mmd) |

PNG copies are included for convenient viewing. DBML can be imported into dbdiagram.io; Mermaid can be edited in Mermaid Live Editor or embedded in GitHub Markdown; Graphviz sources can be edited and rendered with `dot -Tsvg input.dot -o output.svg`.

## ERD
![Physical ERD](erd.svg)

SQL cardinality for wallet-to-users is one-to-many because V1 does not enforce uniqueness on `users.wallet_id`. The Java domain model expresses one-to-one. The mismatch and zero-balance constraint are retained as source facts, not design recommendations.

## Domain classes
![Domain classes](class-diagram.svg)

## Application dependencies
![Service classes](service-class-diagram.svg)

## Signup
![Signup sequence](signup-sequence.svg)

## Transfer
![Transfer sequence](transaction-sequence.svg)

Sequence diagrams show service calls and logical transaction boundaries, not exact Hibernate SQL execution order. SQL can be deferred until flush/commit. Pending fixes and tests must be reflected in these diagrams before final release.
