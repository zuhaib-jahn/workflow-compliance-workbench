package com.zuhaibjahn.workflow.vertexcover;

import org.junit.Assert;
import org.junit.Test;

public class FPTVertexCoverTest {

    @Test
    public void returnsTrueWhenCoverExistsWithinBudget() {
        Graph graph = new Graph();
        graph.addEdge("a", "b");
        graph.addEdge("b", "c");

        FPTVertexCover solver = new FPTVertexCover();
        Assert.assertTrue(solver.hasVertexCover(graph, 1));
    }

    @Test
    public void returnsFalseWhenCoverBudgetTooSmall() {
        Graph graph = new Graph();
        graph.addEdge("a", "b");
        graph.addEdge("c", "d");

        FPTVertexCover solver = new FPTVertexCover();
        Assert.assertFalse(solver.hasVertexCover(graph, 1));
    }

    @Test
    public void returnsTrueForEmptyEdgeSet() {
        Graph graph = new Graph();

        FPTVertexCover solver = new FPTVertexCover();
        Assert.assertTrue(solver.hasVertexCover(graph, 0));
    }
}
