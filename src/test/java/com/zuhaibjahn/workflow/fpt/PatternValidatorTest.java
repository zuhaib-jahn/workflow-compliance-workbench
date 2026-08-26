package com.zuhaibjahn.workflow.fpt;

import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.BindingOfDuty;
import com.zuhaibjahn.workflow.constraints.Constraint;
import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.model.Step;

public class PatternValidatorTest {

    @Test
    public void acceptsPatternThatRespectsSoD() {
        Step s1 = new Step("s1");
        Step s2 = new Step("s2");
        Step s3 = new Step("s3");

        Pattern pattern = new Pattern(List.of(
                Set.of(s1),
                Set.of(s2, s3)
        ));

        List<Constraint> constraints = List.of(
                new SeparationOfDuty(s1, s2)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertTrue(validator.isValid(pattern, constraints));
    }

    @Test
    public void rejectsPatternThatViolatesSoD() {
        Step s1 = new Step("s1");
        Step s2 = new Step("s2");

        Pattern pattern = new Pattern(List.of(
                Set.of(s1, s2)
        ));

        List<Constraint> constraints = List.of(
                new SeparationOfDuty(s1, s2)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertFalse(validator.isValid(pattern, constraints));
    }

    @Test
    public void acceptsPatternThatRespectsBoD() {
        Step s1 = new Step("s1");
        Step s2 = new Step("s2");

        Pattern pattern = new Pattern(List.of(
                Set.of(s1, s2)
        ));

        List<Constraint> constraints = List.of(
                new BindingOfDuty(s1, s2)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertTrue(validator.isValid(pattern, constraints));
    }

    @Test
    public void rejectsPatternThatViolatesBoD() {
        Step s1 = new Step("s1");
        Step s2 = new Step("s2");

        Pattern pattern = new Pattern(List.of(
                Set.of(s1),
                Set.of(s2)
        ));

        List<Constraint> constraints = List.of(
                new BindingOfDuty(s1, s2)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertFalse(validator.isValid(pattern, constraints));
    }

    @Test
    public void handlesCombinedSoDAndBoDConstraints() {
        Step enter = new Step("enter");
        Step approve = new Step("approve");
        Step release = new Step("release");

        Pattern pattern = new Pattern(List.of(
                Set.of(enter),
                Set.of(approve, release)
        ));

        List<Constraint> constraints = List.of(
                new SeparationOfDuty(enter, approve),
                new BindingOfDuty(approve, release)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertTrue(validator.isValid(pattern, constraints));
    }

    @Test
    public void treatsMissingStepsInPartialPatternAsNotYetViolated() {
        Step approve = new Step("approve");
        Step release = new Step("release");

        Pattern pattern = new Pattern(List.of(
                Set.of(approve)
        ));

        List<Constraint> constraints = List.of(
                new BindingOfDuty(approve, release)
        );

        PatternValidator validator = new PatternValidator();
        Assert.assertTrue(validator.isValid(pattern, constraints));
    }
}
