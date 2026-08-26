package com.zuhaibjahn.workflow.experiments;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.zuhaibjahn.workflow.fpt.PatternBasedWspSolver;
import com.zuhaibjahn.workflow.sat.SatBasedWspSolver;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Runs solver experiments and writes the results to CSV.
 */
public final class ExperimentHarness {
    private final SyntheticWorkflowGenerator generator = new SyntheticWorkflowGenerator();

    /**
     * Runs all cases and returns the rows that should be written to CSV.
     */
    public List<ExperimentResultRow> runCases(List<ExperimentCase> cases) {
        List<ExperimentResultRow> rows = new ArrayList<ExperimentResultRow>();

        for (ExperimentCase experimentCase : cases) {
            GeneratedExperimentInstance instance = generator.generate(experimentCase);

            SolverResult backtracking = new BacktrackingSolver().solve(
                    instance.getWorkflowInstance().getWorkflow(),
                    instance.getWorkflowInstance().getConstraints()
            );

            SolverResult patternBased = new PatternBasedWspSolver().solve(
                    instance.getWorkflowInstance().getWorkflow(),
                    instance.getWorkflowInstance().getConstraints()
            );

            SolverResult satBased = new SatBasedWspSolver().solve(
                    instance.getWorkflowInstance().getWorkflow(),
                    instance.getWorkflowInstance().getConstraints()
            );

            if (backtracking.getStatus() != patternBased.getStatus()
                    || backtracking.getStatus() != satBased.getStatus()) {
                throw new IllegalStateException("Solvers disagreed on case: " + experimentCase.getName());
            }

            rows.add(new ExperimentResultRow(instance, "backtracking", backtracking));
            rows.add(new ExperimentResultRow(instance, "pattern_based", patternBased));
            rows.add(new ExperimentResultRow(instance, "sat_based", satBased));
        }

        return rows;
    }

    /**
     * Writes the given experiment rows to a CSV file.
     */
    public void writeCsv(Path outputPath, List<ExperimentResultRow> rows) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add(ExperimentResultRow.header());
        for (ExperimentResultRow row : rows) {
            lines.add(row.toCsvLine());
        }

        Path parent = outputPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(outputPath, lines, StandardCharsets.UTF_8);
    }
}
