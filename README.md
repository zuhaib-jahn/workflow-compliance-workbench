# Finance Workflow Compliance Workbench

![Java](https://img.shields.io/badge/Java-11%2B-2f6f8f?style=flat-square&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-c75b39?style=flat-square&logo=apachemaven&logoColor=white)
![Tests](https://img.shields.io/badge/JUnit-57_tests-4d7c5b?style=flat-square)
![Interface](https://img.shields.io/badge/UI-Swing-65558f?style=flat-square)

> Can an approval workflow actually run without breaking its security rules?

This Java workbench answers that question by modelling workflow steps, users,
authorisations and duty constraints, then comparing three independent solver
routes. It is designed for finance-style processes such as invoice approval,
payment release and expense reimbursement, where a workflow must be both
executable and properly separated.

![Workbench dashboard showing solver agreement and workflow risk](screenshots/gui-dashboard-overview.png)

## What it does

- models steps, users, authorisations, separation of duty and binding of duty
- compares a baseline backtracking solver, a pattern-based solver and a SAT4J baseline
- checks agreement between the solvers and exposes assignments and search metrics
- provides a desktop workbench, command-line interface and experiment harness
- imports small, readable `.wsp` workflow files
- generates deterministic synthetic cases and exports experiment results as CSV
- supports built-in scenarios, saved workflows and custom workflow composition

The part I find most interesting is not merely returning `SAT` or `UNSAT`. The
workbench keeps the result inspectable: a user can see the workflow, compare the
solver routes and understand the assignment or conflict behind the answer.

## Try it

### Requirements

- Java 11 or newer
- Maven 3.8 or newer
- a graphical desktop environment for the Swing workbench

### Build and test

```bash
mvn clean verify
```

The build produces `target/workflow-compliance-workbench-jar-with-dependencies.jar`.

### Launch the desktop workbench

```bash
java -jar target/workflow-compliance-workbench-jar-with-dependencies.jar --gui
```

Or use the convenience launcher:

```bash
./run.sh gui
```

```powershell
.\run.cmd gui
```

### Run the CLI

Use the built-in scenarios:

```bash
java -jar target/workflow-compliance-workbench-jar-with-dependencies.jar
```

Or analyse a supplied workflow file:

```bash
java -jar target/workflow-compliance-workbench-jar-with-dependencies.jar instances/payment-release-bod.wsp
```

### Run reproducible experiments

```bash
./run.sh experiments comparison results/comparison.csv
```

```powershell
.\run.cmd experiments comparison results\comparison.csv
```

Available presets are `small`, `medium` and `comparison`. Seeds and input
densities are recorded in every CSV row. Reference outputs are kept in
[`results/reference`](results/reference); runtime values are illustrative and
will vary by machine.

## How the three solvers differ

| Route | Approach | Purpose in the workbench |
|---|---|---|
| Backtracking | Assign authorised users step by step and backtrack on conflicts | Clear baseline and search-effort comparison |
| Pattern-based | Search user-independent step groupings, prune invalid patterns, then realise a concrete assignment | Specialised route for duty constraints |
| SAT-based | Encode authorised step-user choices and duty rules as Boolean clauses for SAT4J | Independent agreement baseline |

All three routes return the same shared result model, allowing the GUI and CLI
to compare status, assignments and metrics without coupling the interface to a
particular solver.

## Architecture

```text
Desktop workbench / CLI / experiment harness
                     |
                     v
       Workflow + authorisation model
                     |
          +----------+----------+
          |          |          |
          v          v          v
   Backtracking   Pattern     SAT4J
       solver      solver      solver
          |          |          |
          +----------+----------+
                     |
                     v
       Result, assignment and metrics
```

The main packages separate the domain model, constraints, solvers, file loading,
experiments and Swing presentation. See [the architecture notes](docs/architecture.md)
for the responsibility of each package.

## Workflow file format

Instances use a deliberately small line-based format:

```text
steps: EnterInvoice, ApprovePayment, ReleaseFunds
users: Alice, Bob
auth: EnterInvoice=Alice, Bob
auth: ApprovePayment=Bob
auth: ReleaseFunds=Alice, Bob
sod: EnterInvoice, ApprovePayment
```

`sod` requires different users; `bod` requires the same user. Full details and
examples are in [the workflow-format guide](docs/workflow-format.md).

## Testing and evaluation

The suite contains **57 JUnit tests across 19 test classes**, covering the model,
constraints, all three solver routes, instance loading, experiment generation,
saved workflows and solver-comparison services.

The checked-in reference results show solver agreement across the stored
small, medium and comparison cases. Search metrics are useful for understanding
behaviour, but the cases are not presented as an industrial-scale benchmark.
See [the experiment notes](docs/experiment-notes.md) for the defensible conclusions
and limitations.

## Project map

```text
src/main/java/       application and solver code
src/test/java/       JUnit regression suite
instances/           readable example workflows
results/reference/   reproducible reference CSV output
screenshots/         desktop workbench views
docs/                architecture, format and experiment notes
```

## More views

| Workflow explorer | Solver comparison |
|---|---|
| ![Workflow explorer](screenshots/gui-workflow-explorer.png) | ![Solver comparison](screenshots/gui-solver-results.png) |

## Limitations

- the current constraint model focuses on separation and binding of duty
- the desktop interface is intended for local analysis rather than multi-user deployment
- experiment cases are synthetic and intentionally modest in size
- solver metrics describe different internal operations and are not always directly comparable

Built by [Zuhaib Jahn](https://www.linkedin.com/in/zuhaib-jahn), with an emphasis
on software whose results can be tested, inspected and explained.
