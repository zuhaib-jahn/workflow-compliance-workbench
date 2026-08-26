package com.zuhaibjahn.workflow.fpt;

import java.util.List;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

public class PatternRealiserTest {

    @Test
    public void computesCandidateUsersForEachBlock() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(enter, approve, release),
                Set.of(alice, bob));

        workflow.authorise(enter, alice);
        workflow.authorise(enter, bob);
        workflow.authorise(approve, bob);
        workflow.authorise(release, alice);
        workflow.authorise(release, bob);

        Pattern pattern = new Pattern(List.of(
                Set.of(enter),
                Set.of(approve, release)));

        PatternRealiser realiser = new PatternRealiser();
        List<Set<User>> candidates = realiser.computeBlockCandidates(pattern, workflow);

        Assert.assertEquals(2, candidates.size());
        Assert.assertEquals(Set.of(alice, bob), candidates.get(0));
        Assert.assertEquals(Set.of(bob), candidates.get(1));
    }

    @Test
    public void realisesPatternWhenDistinctAuthorisedUsersExist() {
        Step enter = new Step("EnterInvoice");
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(enter, approve, release),
                Set.of(alice, bob));

        workflow.authorise(enter, alice);
        workflow.authorise(enter, bob);
        workflow.authorise(approve, bob);
        workflow.authorise(release, alice);
        workflow.authorise(release, bob);

        Pattern pattern = new Pattern(List.of(
                Set.of(enter),
                Set.of(approve, release)));

        PatternRealiser realiser = new PatternRealiser();
        Assert.assertTrue(realiser.canRealise(pattern, workflow));
    }

    @Test
    public void rejectsPatternWhenBlockHasNoAuthorisationOverlap() {
        Step approve = new Step("ApprovePayment");
        Step release = new Step("ReleaseFunds");

        User alice = new User("Alice");
        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(approve, release),
                Set.of(alice, bob));

        workflow.authorise(approve, bob);
        workflow.authorise(release, alice);

        Pattern pattern = new Pattern(List.of(
                Set.of(approve, release)));

        PatternRealiser realiser = new PatternRealiser();
        Assert.assertFalse(realiser.canRealise(pattern, workflow));
    }

    @Test
    public void rejectsPatternWhenDistinctUsersAreExhausted() {
        Step s1 = new Step("s1");
        Step s2 = new Step("s2");

        User bob = new User("Bob");

        Workflow workflow = new Workflow(
                List.of(s1, s2),
                Set.of(bob));

        workflow.authorise(s1, bob);
        workflow.authorise(s2, bob);

        Pattern pattern = new Pattern(List.of(
                Set.of(s1),
                Set.of(s2)));

        PatternRealiser realiser = new PatternRealiser();
        Assert.assertFalse(realiser.canRealise(pattern, workflow));
    }
}
