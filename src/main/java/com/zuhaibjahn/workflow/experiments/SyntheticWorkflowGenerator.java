package com.zuhaibjahn.workflow.experiments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Generates synthetic workflow instances for experiments.
 *
 * The generator keeps the process simple and reproducible by using a fixed seed
 * from each experiment case.
 */
public final class SyntheticWorkflowGenerator {

    /**
     * Builds a synthetic workflow instance from one experiment case.
     */
    public GeneratedExperimentInstance generate(ExperimentCase experimentCase) {
        Random random = new Random(experimentCase.getSeed());

        List<Step> steps = createSteps(experimentCase.getStepCount());
        List<User> users = createUsers(experimentCase.getUserCount());
        Workflow workflow = new Workflow(steps, users);
        int authorisationCount = applyAuthorisations(workflow, steps, users, experimentCase.getAuthorisationDensity(), random);

        List<Constraint> constraints = new ArrayList<Constraint>();
        int[] counts = addConstraints(steps, constraints, experimentCase.getConstraintDensity(), random);

        return new GeneratedExperimentInstance(
                experimentCase,
                new WorkflowInstance(workflow, constraints),
                authorisationCount,
                counts[0],
                counts[1]
        );
    }

    private List<Step> createSteps(int stepCount) {
        List<Step> steps = new ArrayList<Step>();
        for (int i = 1; i <= stepCount; i++) {
            steps.add(new Step("S" + i));
        }
        return steps;
    }

    private List<User> createUsers(int userCount) {
        List<User> users = new ArrayList<User>();
        for (int i = 1; i <= userCount; i++) {
            users.add(new User("U" + i));
        }
        return users;
    }

    /**
     * Authorises users for steps according to the requested density.
     *
     * Every step is guaranteed to have at least one authorised user.
     */
    private int applyAuthorisations(
            Workflow workflow,
            List<Step> steps,
            List<User> users,
            double density,
            Random random
    ) {
        int count = 0;

        for (Step step : steps) {
            List<User> chosen = new ArrayList<User>();
            for (User user : users) {
                if (random.nextDouble() <= density) {
                    chosen.add(user);
                }
            }

            if (chosen.isEmpty()) {
                chosen.add(users.get(random.nextInt(users.size())));
            }

            for (User user : chosen) {
                workflow.authorise(step, user);
                count++;
            }
        }

        return count;
    }

    /**
     * Adds a mix of SoD and BoD constraints using unique step pairs.
     */
    private int[] addConstraints(
            List<Step> steps,
            List<Constraint> constraints,
            double density,
            Random random
    ) {
        List<int[]> pairs = new ArrayList<int[]>();
        for (int i = 0; i < steps.size(); i++) {
            for (int j = i + 1; j < steps.size(); j++) {
                pairs.add(new int[] { i, j });
            }
        }

        Collections.shuffle(pairs, random);
        int target = (int) Math.round(density * pairs.size());
        target = Math.min(target, pairs.size());

        int sodCount = 0;
        int bodCount = 0;
        for (int i = 0; i < target; i++) {
            int[] pair = pairs.get(i);
            Step first = steps.get(pair[0]);
            Step second = steps.get(pair[1]);

            if (i % 2 == 0) {
                constraints.add(new SeparationOfDuty(first, second));
                sodCount++;
            } else {
                constraints.add(new BindingOfDuty(first, second));
                bodCount++;
            }
        }

        return new int[] { sodCount, bodCount };
    }
}
