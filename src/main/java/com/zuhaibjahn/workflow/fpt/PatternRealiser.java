package com.zuhaibjahn.workflow.fpt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.zuhaibjahn.workflow.model.Assignment;
import com.zuhaibjahn.workflow.model.Step;
import com.zuhaibjahn.workflow.model.User;
import com.zuhaibjahn.workflow.model.Workflow;

/**
 * Turns a valid pattern into a real assignment of users to steps.
 *
 * A pattern may be structurally valid but still impossible to realise if the
 * authorisation relation is too restrictive. This class handles that second
 * part of the work.
 */
public final class PatternRealiser {

    /**
     * Computes the candidate users for each block.
     *
     * A user is a candidate for a block only if they are authorised for every
     * step inside that block.
     */
    public List<Set<User>> computeBlockCandidates(Pattern pattern, Workflow workflow) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(workflow, "workflow");

        List<Set<User>> candidates = new ArrayList<>();
        for (Set<Step> block : pattern.getBlocks()) {
            Set<User> blockCandidates = null;

            for (Step step : block) {
                Set<User> authorised = new HashSet<>(workflow.getAuthorisedUsers(step));
                if (blockCandidates == null) {
                    blockCandidates = authorised;
                } else {
                    blockCandidates.retainAll(authorised);
                }
            }

            candidates.add(blockCandidates == null ? Set.of() : Set.copyOf(blockCandidates));
        }

        return candidates;
    }

    /**
     * Returns true if the pattern can be turned into a real assignment.
     */
    public boolean canRealise(Pattern pattern, Workflow workflow) {
        return realise(pattern, workflow) != null;
    }

    /**
     * Attempts to build a full assignment that realises the pattern.
     */
    public Assignment realise(Pattern pattern, Workflow workflow) {
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(workflow, "workflow");

        List<BlockOption> options = new ArrayList<>();
        List<Set<User>> candidates = computeBlockCandidates(pattern, workflow);
        List<Set<Step>> blocks = pattern.getBlocks();

        for (int i = 0; i < blocks.size(); i++) {
            options.add(new BlockOption(blocks.get(i), candidates.get(i)));
        }

        // Try the most restrictive blocks first so failures appear early.
        options.sort(Comparator.comparingInt(option -> option.candidates.size()));

        Assignment assignment = new Assignment();
        if (assignDistinctUsers(options, 0, new HashSet<>(), assignment)) {
            return assignment;
        }
        return null;
    }

    /**
     * Recursively assigns one different user to each block.
     */
    private boolean assignDistinctUsers(
            List<BlockOption> options,
            int index,
            Set<User> usedUsers,
            Assignment assignment
    ) {
        if (index >= options.size()) {
            return true;
        }

        BlockOption option = options.get(index);
        if (option.candidates.isEmpty()) {
            return false;
        }

        for (User user : option.candidates) {
            if (usedUsers.contains(user)) {
                continue;
            }

            usedUsers.add(user);
            for (Step step : option.block) {
                assignment.assign(step, user);
            }

            if (assignDistinctUsers(options, index + 1, usedUsers, assignment)) {
                return true;
            }

            // Undo the tentative choice before trying another user.
            for (Step step : option.block) {
                assignment.unassign(step);
            }
            usedUsers.remove(user);
        }

        return false;
    }

    /**
     * Small helper class that keeps a block together with its candidate users.
     */
    private static final class BlockOption {
        private final Set<Step> block;
        private final Set<User> candidates;

        private BlockOption(Set<Step> block, Set<User> candidates) {
            this.block = block;
            this.candidates = candidates;
        }
    }
}
