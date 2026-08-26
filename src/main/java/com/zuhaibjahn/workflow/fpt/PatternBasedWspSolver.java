package com.zuhaibjahn.workflow.fpt;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;
import com.zuhaibjahn.workflow.solver.Solver;
import com.zuhaibjahn.workflow.solver.SolverMetrics;
import com.zuhaibjahn.workflow.solver.SolverResult;

/**
 * Stronger FPT-style solver for the current WSP scope.
 *
 * The project currently supports only user-independent SoD/BoD constraints, so
 * this solver aggressively preprocesses the workflow into BoD components and
 * then solves the remaining problem as a list-colouring style search with
 * forward checking, singleton propagation, and failed-state memoisation.
 */
public final class PatternBasedWspSolver implements Solver {

    /*
     * Top-level solve flow
     * --------------------
     * The solver first compresses the workflow into a smaller user-independent
     * instance, then solves each independent subproblem, and finally maps the
     * resulting component assignments back onto concrete workflow steps.
     */

    @Override
    public SolverResult solve(Workflow workflow, List<Constraint> constraints) {
        Objects.requireNonNull(workflow, "workflow");
        Objects.requireNonNull(constraints, "constraints");

        SolverMetrics metrics = new SolverMetrics();
        metrics.start();

        PreprocessedInstance instance = preprocess(workflow, constraints);
        Assignment solution;
        if (instance.unsat) {
            solution = null;
        } else {
            solution = solvePreprocessed(instance, metrics);
        }

        metrics.stop();
        if (solution != null) {
            return SolverResult.sat(solution, metrics);
        }
        return SolverResult.unsat(metrics);
    }

    private Assignment solvePreprocessed(PreprocessedInstance instance, SolverMetrics metrics) {
        Assignment assignment = new Assignment();
        for (Subproblem subproblem : splitIntoSubproblems(instance)) {
            int[] solved = solveSubproblem(subproblem, metrics);
            if (solved == null) {
                return null;
            }
            applyComponentAssignment(subproblem, solved, assignment);
        }
        return assignment;
    }

    private int[] solveSubproblem(Subproblem subproblem, SolverMetrics metrics) {
        int componentCount = subproblem.components.size();
        int[] assignment = new int[componentCount];
        Arrays.fill(assignment, -1);
        BitSet[] domains = cloneDomains(subproblem.components);
        Set<String> failedStates = new HashSet<String>();
        return search(subproblem, domains, assignment, failedStates, metrics);
    }

    /*
     * Search core
     * -----------
     * Search uses three main ideas together: singleton propagation, a heuristic
     * choice of the next component, and memoisation of failed domain signatures so
     * obviously repeated dead ends do not need to be explored again.
     */

    private int[] search(
            Subproblem subproblem,
            BitSet[] domains,
            int[] assignment,
            Set<String> failedStates,
            SolverMetrics metrics
    ) {
        metrics.incNodes();

        if (!propagateSingletons(subproblem, domains, assignment)) {
            return null;
        }
        if (allAssigned(assignment)) {
            return assignment;
        }

        String signature = buildStateSignature(domains);
        if (!failedStates.add(signature)) {
            return null;
        }

        int componentIndex = selectNextComponent(subproblem, domains, assignment);
        List<Integer> userOrder = orderCandidateUsers(subproblem, componentIndex, domains, assignment);

        for (int userIndex : userOrder) {
            BitSet[] nextDomains = copyDomains(domains);
            int[] nextAssignment = assignment.clone();

            if (!assignUser(subproblem, componentIndex, userIndex, nextDomains, nextAssignment)) {
                metrics.incBacktracks();
                continue;
            }

            int[] result = search(subproblem, nextDomains, nextAssignment, failedStates, metrics);
            if (result != null) {
                return result;
            }
            metrics.incBacktracks();
        }

        return null;
    }

    private boolean propagateSingletons(Subproblem subproblem, BitSet[] domains, int[] assignment) {
        Deque<Integer> queue = new ArrayDeque<Integer>();
        for (int i = 0; i < domains.length; i++) {
            if (assignment[i] == -1) {
                int count = domains[i].cardinality();
                if (count == 0) {
                    return false;
                }
                if (count == 1) {
                    queue.add(i);
                }
            }
        }

        while (!queue.isEmpty()) {
            int componentIndex = queue.removeFirst();
            if (assignment[componentIndex] != -1) {
                continue;
            }

            BitSet domain = domains[componentIndex];
            if (domain.isEmpty()) {
                return false;
            }
            int forcedUser = domain.nextSetBit(0);
            if (!assignUser(subproblem, componentIndex, forcedUser, domains, assignment)) {
                return false;
            }

            for (int neighbour : subproblem.components.get(componentIndex).neighbours) {
                if (assignment[neighbour] == -1) {
                    int count = domains[neighbour].cardinality();
                    if (count == 0) {
                        return false;
                    }
                    if (count == 1) {
                        queue.add(neighbour);
                    }
                }
            }
        }

        return true;
    }

    private boolean assignUser(
            Subproblem subproblem,
            int componentIndex,
            int userIndex,
            BitSet[] domains,
            int[] assignment
    ) {
        if (!domains[componentIndex].get(userIndex)) {
            return false;
        }
        if (assignment[componentIndex] != -1) {
            return assignment[componentIndex] == userIndex;
        }

        assignment[componentIndex] = userIndex;
        domains[componentIndex].clear();
        domains[componentIndex].set(userIndex);

        for (int neighbour : subproblem.components.get(componentIndex).neighbours) {
            if (assignment[neighbour] == userIndex) {
                return false;
            }
            if (assignment[neighbour] == -1 && domains[neighbour].get(userIndex)) {
                domains[neighbour].clear(userIndex);
                if (domains[neighbour].isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    private int selectNextComponent(Subproblem subproblem, BitSet[] domains, int[] assignment) {
        int bestIndex = -1;
        int bestDomain = Integer.MAX_VALUE;
        int bestSaturation = -1;
        int bestDegree = -1;

        for (int i = 0; i < subproblem.components.size(); i++) {
            if (assignment[i] != -1) {
                continue;
            }

            int domainSize = domains[i].cardinality();
            int saturation = saturationDegree(subproblem, i, assignment);
            int degree = activeDegree(subproblem, i, assignment);

            if (bestIndex == -1
                    || domainSize < bestDomain
                    || (domainSize == bestDomain && saturation > bestSaturation)
                    || (domainSize == bestDomain && saturation == bestSaturation && degree > bestDegree)) {
                bestIndex = i;
                bestDomain = domainSize;
                bestSaturation = saturation;
                bestDegree = degree;
            }
        }

        return bestIndex;
    }

    private List<Integer> orderCandidateUsers(
            Subproblem subproblem,
            int componentIndex,
            BitSet[] domains,
            int[] assignment
    ) {
        List<Integer> users = new ArrayList<Integer>();
        for (int user = domains[componentIndex].nextSetBit(0); user >= 0; user = domains[componentIndex].nextSetBit(user + 1)) {
            users.add(user);
        }

        users.sort(Comparator
                .comparingInt((Integer user) -> neighbourImpact(subproblem, componentIndex, user, domains, assignment))
                .thenComparingInt(user -> user));
        return users;
    }

    private int neighbourImpact(
            Subproblem subproblem,
            int componentIndex,
            int userIndex,
            BitSet[] domains,
            int[] assignment
    ) {
        int impact = 0;
        for (int neighbour : subproblem.components.get(componentIndex).neighbours) {
            if (assignment[neighbour] == -1 && domains[neighbour].get(userIndex)) {
                impact++;
            }
        }
        return impact;
    }

    private int saturationDegree(Subproblem subproblem, int componentIndex, int[] assignment) {
        Set<Integer> colours = new HashSet<Integer>();
        for (int neighbour : subproblem.components.get(componentIndex).neighbours) {
            if (assignment[neighbour] != -1) {
                colours.add(assignment[neighbour]);
            }
        }
        return colours.size();
    }

    private int activeDegree(Subproblem subproblem, int componentIndex, int[] assignment) {
        int degree = 0;
        for (int neighbour : subproblem.components.get(componentIndex).neighbours) {
            if (assignment[neighbour] == -1) {
                degree++;
            }
        }
        return degree;
    }

    private boolean allAssigned(int[] assignment) {
        for (int value : assignment) {
            if (value == -1) {
                return false;
            }
        }
        return true;
    }

    private String buildStateSignature(BitSet[] domains) {
        StringBuilder builder = new StringBuilder(domains.length * 12);
        for (BitSet domain : domains) {
            long[] words = domain.toLongArray();
            for (long word : words) {
                builder.append(Long.toHexString(word)).append(',');
            }
            builder.append('|');
        }
        return builder.toString();
    }

    private BitSet[] cloneDomains(List<ComponentNode> components) {
        BitSet[] domains = new BitSet[components.size()];
        for (int i = 0; i < components.size(); i++) {
            domains[i] = (BitSet) components.get(i).domain.clone();
        }
        return domains;
    }

    private BitSet[] copyDomains(BitSet[] domains) {
        BitSet[] copy = new BitSet[domains.length];
        for (int i = 0; i < domains.length; i++) {
            copy[i] = (BitSet) domains[i].clone();
        }
        return copy;
    }

    private void applyComponentAssignment(Subproblem subproblem, int[] componentUsers, Assignment assignment) {
        for (int i = 0; i < subproblem.components.size(); i++) {
            User user = subproblem.users.get(componentUsers[i]);
            for (Step step : subproblem.components.get(i).steps) {
                assignment.assign(step, user);
            }
        }
    }

    /*
     * Decomposition
     * -------------
     * Independent connected components can be solved separately, which keeps the
     * search local and lets the solver fail fast on unsatisfiable regions without
     * carrying unrelated parts of the workflow through the same recursion.
     */

    private List<Subproblem> splitIntoSubproblems(PreprocessedInstance instance) {
        List<Subproblem> result = new ArrayList<Subproblem>();
        int size = instance.components.size();
        boolean[] visited = new boolean[size];

        for (int i = 0; i < size; i++) {
            if (visited[i]) {
                continue;
            }

            List<Integer> componentIndices = new ArrayList<Integer>();
            Deque<Integer> stack = new ArrayDeque<Integer>();
            stack.push(i);
            visited[i] = true;

            while (!stack.isEmpty()) {
                int current = stack.pop();
                componentIndices.add(current);
                for (int neighbour : instance.components.get(current).neighbours) {
                    if (!visited[neighbour]) {
                        visited[neighbour] = true;
                        stack.push(neighbour);
                    }
                }
            }

            result.add(buildSubproblem(instance, componentIndices));
        }

        result.sort(Comparator.comparingInt((Subproblem subproblem) -> subproblem.components.size()).reversed());
        return result;
    }

    private Subproblem buildSubproblem(PreprocessedInstance instance, List<Integer> indices) {
        Map<Integer, Integer> reindex = new HashMap<Integer, Integer>();
        for (int i = 0; i < indices.size(); i++) {
            reindex.put(indices.get(i), i);
        }

        List<ComponentNode> components = new ArrayList<ComponentNode>();
        for (int globalIndex : indices) {
            ComponentNode original = instance.components.get(globalIndex);
            List<Integer> neighbours = new ArrayList<Integer>();
            for (int neighbour : original.neighbours) {
                Integer mapped = reindex.get(neighbour);
                if (mapped != null) {
                    neighbours.add(mapped);
                }
            }
            components.add(new ComponentNode(original.steps, (BitSet) original.domain.clone(), neighbours));
        }

        return new Subproblem(instance.users, components);
    }

    /*
     * Preprocessing and graph construction
     * ------------------------------------
     * Preprocessing collapses BoD-linked steps into components, computes shared
     * authorised-user domains, and builds the SoD conflict graph that drives the
     * later colouring-style search.
     */

    private PreprocessedInstance preprocess(Workflow workflow, List<Constraint> constraints) {
        List<User> orderedUsers = new ArrayList<User>(workflow.getUsers());
        orderedUsers.sort(Comparator.comparing(User::getId));

        List<Step> steps = workflow.getSteps();
        Map<Step, Integer> stepIndex = new HashMap<Step, Integer>();
        for (int i = 0; i < steps.size(); i++) {
            stepIndex.put(steps.get(i), i);
        }

        int[] parent = new int[steps.size()];
        for (int i = 0; i < parent.length; i++) {
            parent[i] = i;
        }

        for (Constraint constraint : constraints) {
            if (constraint instanceof BindingOfDuty) {
                BindingOfDuty bod = (BindingOfDuty) constraint;
                union(parent, stepIndex.get(bod.getFirstStep()), stepIndex.get(bod.getSecondStep()));
            }
        }

        Map<Integer, List<Step>> componentMap = new LinkedHashMap<Integer, List<Step>>();
        for (Step step : steps) {
            int root = find(parent, stepIndex.get(step));
            componentMap.computeIfAbsent(root, key -> new ArrayList<Step>()).add(step);
        }

        Map<Step, Integer> componentByStep = new HashMap<Step, Integer>();
        List<ComponentNode> components = new ArrayList<ComponentNode>();
        for (List<Step> componentSteps : componentMap.values()) {
            BitSet domain = candidateDomain(componentSteps, workflow, orderedUsers);
            if (domain.isEmpty()) {
                return PreprocessedInstance.unsat();
            }

            int componentIndex = components.size();
            for (Step step : componentSteps) {
                componentByStep.put(step, componentIndex);
            }
            components.add(new ComponentNode(componentSteps, domain, new ArrayList<Integer>()));
        }

        for (Constraint constraint : constraints) {
            if (constraint instanceof SeparationOfDuty) {
                SeparationOfDuty sod = (SeparationOfDuty) constraint;
                int first = componentByStep.get(sod.getFirstStep());
                int second = componentByStep.get(sod.getSecondStep());
                if (first == second) {
                    return PreprocessedInstance.unsat();
                }
                addNeighbour(components, first, second);
                addNeighbour(components, second, first);
            }
        }

        return new PreprocessedInstance(orderedUsers, components, false);
    }

    private BitSet candidateDomain(List<Step> componentSteps, Workflow workflow, List<User> orderedUsers) {
        BitSet domain = new BitSet(orderedUsers.size());
        domain.set(0, orderedUsers.size());

        for (Step step : componentSteps) {
            BitSet stepDomain = new BitSet(orderedUsers.size());
            Set<User> authorisedUsers = workflow.getAuthorisedUsers(step);
            for (int userIndex = 0; userIndex < orderedUsers.size(); userIndex++) {
                if (authorisedUsers.contains(orderedUsers.get(userIndex))) {
                    stepDomain.set(userIndex);
                }
            }
            domain.and(stepDomain);
            if (domain.isEmpty()) {
                return domain;
            }
        }

        return domain;
    }

    private void addNeighbour(List<ComponentNode> components, int from, int to) {
        List<Integer> neighbours = components.get(from).neighbours;
        if (!neighbours.contains(to)) {
            neighbours.add(to);
        }
    }

    private int find(int[] parent, int index) {
        if (parent[index] != index) {
            parent[index] = find(parent, parent[index]);
        }
        return parent[index];
    }

    private void union(int[] parent, int first, int second) {
        int rootFirst = find(parent, first);
        int rootSecond = find(parent, second);
        if (rootFirst != rootSecond) {
            parent[rootSecond] = rootFirst;
        }
    }

    /*
     * Internal state objects
     * ----------------------
     * These lightweight records keep the preprocessed graph, component domains,
     * and subproblem views explicit so the search code can stay focused on solver
     * behaviour rather than on ad-hoc data wrangling.
     */

    private static final class PreprocessedInstance {
        private final List<User> users;
        private final List<ComponentNode> components;
        private final boolean unsat;

        private PreprocessedInstance(List<User> users, List<ComponentNode> components, boolean unsat) {
            this.users = users;
            this.components = components;
            this.unsat = unsat;
        }

        private static PreprocessedInstance unsat() {
            return new PreprocessedInstance(List.of(), List.of(), true);
        }
    }

    private static final class Subproblem {
        private final List<User> users;
        private final List<ComponentNode> components;

        private Subproblem(List<User> users, List<ComponentNode> components) {
            this.users = users;
            this.components = components;
        }
    }

    private static final class ComponentNode {
        private final List<Step> steps;
        private final BitSet domain;
        private final List<Integer> neighbours;

        private ComponentNode(List<Step> steps, BitSet domain, List<Integer> neighbours) {
            this.steps = List.copyOf(steps);
            this.domain = domain;
            this.neighbours = neighbours;
        }
    }
}
