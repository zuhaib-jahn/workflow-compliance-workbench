# Experiment notes

The experiment harness generates workflows from named presets and deterministic
random seeds. Each output row records the input size and densities, constraint
counts, solver status, search metrics and elapsed time.

## Reproduce the checked-in comparison set

```bash
./run.sh experiments comparison results/comparison.csv
```

The `small`, `medium` and `comparison` reference files were generated from the
same presets exposed by the application.

## What the reference results support

- the three routes agree on `SAT` or `UNSAT` for the stored cases
- the experiment layer covers both satisfiable and unsatisfiable workflows
- the pattern-based route often explores fewer visible search nodes than the baseline in these cases
- every case can be regenerated from recorded inputs rather than reconstructed by hand

## Interpretation limits

The stored workloads are modest and runtime values are often only a few
milliseconds. They are useful for regression, agreement and search-behaviour
analysis, not for broad claims about industrial performance. Metrics also have
route-specific meanings: a SAT solver's internal work is not represented by the
same node and backtrack counters as the explicit search routes.
