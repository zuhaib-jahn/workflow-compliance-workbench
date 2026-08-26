# Architecture

The workbench keeps the workflow model and solver implementations independent
from the Swing interface. The CLI, GUI and experiment harness all call the same
domain and solver APIs, then consume the same result objects.

## Package responsibilities

- `com.zuhaibjahn.workflow.model` — steps, users, workflows and assignments
- `com.zuhaibjahn.workflow.constraints` — separation- and binding-of-duty rules
- `com.zuhaibjahn.workflow.solver` — shared solver contract, result types and backtracking baseline
- `com.zuhaibjahn.workflow.fpt` — pattern construction, validation and realisation
- `com.zuhaibjahn.workflow.sat` — SAT4J encoding and result decoding
- `com.zuhaibjahn.workflow.io` — `.wsp` instance parsing
- `com.zuhaibjahn.workflow.demo` — curated finance scenarios
- `com.zuhaibjahn.workflow.experiments` — seeded generation, presets and CSV output
- `com.zuhaibjahn.workflow.gui` — desktop presentation and interaction
- `com.zuhaibjahn.workflow.vertexcover` — a small supporting FPT proof of concept

## Solver flow

1. A workflow supplies ordered steps, users and authorisation sets.
2. Constraint objects express pairs of steps that require the same or different users.
3. Each solver attempts the same instance independently.
4. Each route returns a status, optional assignment and route-specific metrics.
5. The comparison service checks agreement and prepares presentation-neutral summaries.

## Pattern-based route

The specialised route searches partitions of workflow steps. Steps in the same
block are assigned to the same user. It rejects patterns that violate duty
constraints, computes which users can realise each remaining block, and then
searches the smallest candidate sets first. Memoisation and early validation
reduce repeated work.

## SAT route

The SAT route creates a Boolean variable for each authorised step-user pair. It
adds clauses for exactly-one assignment per step and clauses for separation and
binding constraints. SAT4J determines satisfiability; a satisfying model is
decoded back into the shared `Assignment` type.

## Presentation boundary

The Swing layer does not implement solver logic. It asks the comparison service
for a summary containing agreement, status, assignments, metrics and analysis
hints. This keeps core behaviour testable without launching a desktop window.
