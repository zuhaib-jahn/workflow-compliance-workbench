package com.zuhaibjahn.workflow;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.zuhaibjahn.workflow.demo.FinanceWorkflowScenarios;
import com.zuhaibjahn.workflow.demo.WorkflowScenario;
import com.zuhaibjahn.workflow.fpt.PatternBasedWspSolver;
import com.zuhaibjahn.workflow.gui.WorkbenchApp;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.io.WorkflowInstanceLoader;
import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.sat.SatBasedWspSolver;
import com.zuhaibjahn.workflow.solver.BacktrackingSolver;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Command-line entry point for the current project demo.
 *
 * The CLI deliberately keeps three user-facing routes in one place so the
 * final product can be launched the same way in tests, the report appendix,
 * and the live demo:
 * - with no arguments it runs the curated finance scenarios
 * - with `--gui` it launches the Swing workbench
 * - with file paths it treats each `.wsp` file as a first-class workflow case
 *   and compares the baseline, pattern-based, and SAT-based solvers
 */
public final class Main {
    public static void main(String[] args) {
        if (args.length >= 1 && "--gui".equals(args[0])) {
            WorkbenchApp.main(new String[0]);
            return;
        }

        if (args.length == 0) {
            runBuiltInScenarios();
            return;
        }

        runInstanceFiles(args);
    }

    /**
     * Runs the built-in finance scenarios.
     */
    private static void runBuiltInScenarios() {
        FinanceWorkflowScenarios scenarioLibrary = new FinanceWorkflowScenarios();

        for (WorkflowScenario scenario : scenarioLibrary.defaultScenarios()) {
            runScenario(scenario);
        }
    }

    /**
     * Loads workflow instances from files and runs all solvers on them.
     */
    private static void runInstanceFiles(String[] args) {
        WorkflowInstanceLoader loader = new WorkflowInstanceLoader();

        for (String rawPath : args) {
            Path path = Paths.get(rawPath);
            try {
                WorkflowInstance instance = loader.load(path);
                WorkflowScenario scenario = new WorkflowScenario(
                        path.getFileName().toString(),
                        "Workflow instance loaded from file: " + path,
                        instance.getWorkflow(),
                        instance.getConstraints()
                );
                runScenario(scenario);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Could not load instance file '" + rawPath + "': " + e.getMessage());
            }
        }
    }

    /**
     * Runs all three solvers on one scenario and prints their outputs.
     */
    private static void runScenario(WorkflowScenario scenario) {
        BacktrackingSolver backtracking = new BacktrackingSolver();
        PatternBasedWspSolver patternBased = new PatternBasedWspSolver();
        SatBasedWspSolver satBased = new SatBasedWspSolver();

        SolverResult backtrackingResult = backtracking.solve(
                scenario.getWorkflow(),
                scenario.getConstraints()
        );

        SolverResult patternResult = patternBased.solve(
                scenario.getWorkflow(),
                scenario.getConstraints()
        );

        SolverResult satResult = satBased.solve(
                scenario.getWorkflow(),
                scenario.getConstraints()
        );

        System.out.println("==================================================");
        System.out.println("Scenario: " + scenario.getName());
        System.out.println(scenario.getDescription());
        System.out.println();
        System.out.println("Backtracking: " + backtrackingResult.getStatus() + " | " + backtrackingResult.getMetrics());
        System.out.println("Pattern-based: " + patternResult.getStatus() + " | " + patternResult.getMetrics());
        System.out.println("SAT-based: " + satResult.getStatus() + " | " + satResult.getMetrics());

        if (backtrackingResult.getStatus() != patternResult.getStatus()
                || backtrackingResult.getStatus() != satResult.getStatus()) {
            System.out.println("Warning: the solvers disagreed on this scenario.");
        }

        if (satResult.getAssignment().isPresent()) {
            System.out.println("Example assignment:");
            printAssignment(scenario.getWorkflow().getSteps(), satResult.getAssignment().get());
        } else {
            System.out.println("No assignment exists for this scenario.");
        }

        System.out.println();
    }

    /**
     * Prints the chosen user for each step.
     */
    private static void printAssignment(List<Step> steps, Assignment assignment) {
        for (Step step : steps) {
            System.out.println("  " + step.getId() + " -> " + assignment.getUserForStep(step));
        }
    }
}
