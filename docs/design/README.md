# LedgerFlow design diagrams

Updated from the existing editable design artifacts to match `ledger(3).zip` (December 11, 2026).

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

V1 now enforces a unique wallet foreign key and permits zero balances. V2 enforces positive funding/transfer amounts, distinct sender and receiver, and scoped idempotency uniqueness.

## Domain classes
![Domain classes](class-diagram.svg)

## Application dependencies
![Service classes](service-class-diagram.svg)

## Signup
![Signup sequence](signup-sequence.svg)

## Transfer
![Transfer sequence](transaction-sequence.svg)

Sequence diagrams show service calls and logical transaction boundaries, not exact Hibernate SQL execution order. SQL can be deferred until flush/commit. The transfer diagram reflects ordered wallet locks and a sender-scoped duplicate check after locking. The signup diagram reflects SignupException and zero-balance wallet creation.
