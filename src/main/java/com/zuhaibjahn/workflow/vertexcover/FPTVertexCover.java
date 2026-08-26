package com.zuhaibjahn.workflow.vertexcover;

/**
 * Small branching proof-of-concept solver for Vertex Cover.
 *
 * This is not the main WSP contribution of the project. It is an earlier FPT
 * deliverable that shows the basic idea of branching on a small parameter.
 */
public final class FPTVertexCover {

    /**
     * Returns true if the graph has a vertex cover of size at most {@code k}.
     *
     * If an uncovered edge (u, v) exists, then any valid vertex cover must
     * include either u or v. So the algorithm branches on those two choices.
     */
    public boolean hasVertexCover(Graph graph, int k) {
        if (k < 0) {
            return false;
        }
        if (graph.hasNoEdges()) {
            return true;
        }

        Graph.Edge edge = graph.pickAnyEdge();

        return hasVertexCover(graph.removeVertex(edge.getU()), k - 1)
                || hasVertexCover(graph.removeVertex(edge.getV()), k - 1);
    }
}
