package com.zuhaibjahn.workflow.gui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.zuhaibjahn.workflow.constraints.SeparationOfDuty;
import com.zuhaibjahn.workflow.io.WorkflowInstance;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Tests the small local workflow library used by the GUI landing page.
 */
public class SavedWorkflowStoreTest {

    @Test
    public void savesAndListsUserWorkflowFiles() throws Exception {
        Path tempDir = Files.createTempDirectory("saved-workflows-test");
        SavedWorkflowStore store = new SavedWorkflowStore(tempDir);

        Step enter = new Step("Enter");
        Step approve = new Step("Approve");
        User alice = new User("Alice");
        User bob = new User("Bob");
        Workflow workflow = new Workflow(Arrays.asList(enter, approve), Arrays.asList(alice, bob));
        workflow.authorise(enter, alice);
        workflow.authorise(approve, bob);
        WorkflowInstance instance = new WorkflowInstance(workflow,
                Collections.singletonList(new SeparationOfDuty(enter, approve)));

        Path savedPath = store.save("Saved Workflow", "A workflow saved from the GUI.", instance);
        List<SavedWorkflowSummary> summaries = store.listSavedWorkflows();

        Assert.assertTrue(Files.exists(savedPath));
        Assert.assertEquals(1, summaries.size());
        Assert.assertEquals("Saved Workflow", summaries.get(0).getTitle());
        Assert.assertTrue(summaries.get(0).getDescription().contains("saved from the GUI"));
        Assert.assertEquals(2, store.load(savedPath).getWorkflow().getSteps().size());
    }
    @Test
    public void saveAddsNumericSuffixWhenTitleAlreadyExists() throws Exception {
        Path tempDir = Files.createTempDirectory("saved-workflows-duplicates");
        SavedWorkflowStore store = new SavedWorkflowStore(tempDir);

        Step enter = new Step("Enter");
        User alice = new User("Alice");
        Workflow workflow = new Workflow(Collections.singletonList(enter), Collections.singletonList(alice));
        workflow.authorise(enter, alice);
        WorkflowInstance instance = new WorkflowInstance(workflow, Collections.emptyList());

        Path first = store.save("Month End Close", "First saved workflow.", instance);
        Path second = store.save("Month End Close", "Second saved workflow.", instance);

        Assert.assertEquals("month-end-close.wsp", first.getFileName().toString());
        Assert.assertEquals("month-end-close-2.wsp", second.getFileName().toString());
    }

    @Test
    public void fallsBackToFilenameWhenMetadataCommentsAreMissing() throws Exception {
        Path tempDir = Files.createTempDirectory("saved-workflows-fallback");
        Path plainFile = tempDir.resolve("plain-workflow.wsp");
        Files.write(plainFile, Arrays.asList(
                "steps: Approve",
                "users: Alice",
                "auth: Approve=Alice"
        ));

        SavedWorkflowStore store = new SavedWorkflowStore(tempDir);
        List<SavedWorkflowSummary> summaries = store.listSavedWorkflows();

        Assert.assertEquals(1, summaries.size());
        Assert.assertEquals("plain-workflow", summaries.get(0).getTitle());
        Assert.assertTrue(summaries.get(0).getDescription().contains("User-authored workflow"));
    }

}
