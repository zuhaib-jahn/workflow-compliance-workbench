package com.zuhaibjahn.workflow.fpt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.zuhaibjahn.workflow.model.Step;

/**
 * A pattern records which workflow steps should share a user.
 *
 * Each block is a group of steps that are meant to be carried out by the same
 * user. The pattern does not yet say who that user is.
 */
public final class Pattern {
    private final List<Set<Step>> blocks;

    /**
     * Builds an immutable copy of the pattern blocks.
     */
    public Pattern(List<Set<Step>> blocks) {
        Objects.requireNonNull(blocks, "blocks");

        List<Set<Step>> copy = new ArrayList<>();
        for (Set<Step> block : blocks) {
            Objects.requireNonNull(block, "block");
            if (block.isEmpty()) {
                throw new IllegalArgumentException("Pattern blocks must not be empty");
            }
            copy.add(Collections.unmodifiableSet(new HashSet<>(block)));
        }

        this.blocks = Collections.unmodifiableList(copy);
    }

    /**
     * Returns the blocks in the pattern.
     */
    public List<Set<Step>> getBlocks() {
        return blocks;
    }

    /**
     * Returns true if both steps appear in the same block.
     */
    public boolean inSameBlock(Step a, Step b) {
        Objects.requireNonNull(a, "a");
        Objects.requireNonNull(b, "b");

        for (Set<Step> block : blocks) {
            if (block.contains(a) && block.contains(b)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true if the step already appears somewhere in the pattern.
     */
    public boolean containsStep(Step step) {
        Objects.requireNonNull(step, "step");

        for (Set<Step> block : blocks) {
            if (block.contains(step)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return blocks.toString();
    }
}
