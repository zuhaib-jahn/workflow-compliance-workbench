package com.zuhaibjahn.workflow.vertexcover;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Small graph representation used by the Vertex Cover proof-of-concept.
 */
public final class Graph {
    /**
     * One undirected edge between two vertices.
     */
    public static final class Edge {
        private final String u;
        private final String v;

        /**
         * Creates an edge between two vertices.
         */
        public Edge(String u, String v) {
            this.u = Objects.requireNonNull(u, "u");
            this.v = Objects.requireNonNull(v, "v");
        }

        /**
         * Returns the first endpoint.
         */
        public String getU() {
            return u;
        }

        /**
         * Returns the second endpoint.
         */
        public String getV() {
            return v;
        }

        @Override
        public String toString() {
            return "(" + u + "," + v + ")";
        }
    }

    private final Set<String> vertices = new HashSet<>();
    private final Set<Edge> edges = new HashSet<>();

    /**
     * Adds an edge and also records its endpoint vertices.
     */
    public void addEdge(String u, String v) {
        vertices.add(u);
        vertices.add(v);
        edges.add(new Edge(u, v));
    }

    /**
     * Returns the vertices in the graph.
     */
    public Set<String> getVertices() {
        return Collections.unmodifiableSet(vertices);
    }

    /**
     * Returns the edges in the graph.
     */
    public Set<Edge> getEdges() {
        return Collections.unmodifiableSet(edges);
    }

    /**
     * Returns true if the graph has no edges left.
     */
    public boolean hasNoEdges() {
        return edges.isEmpty();
    }

    /**
     * Builds a new graph with the given vertex removed.
     *
     * Any edge touching that vertex is removed as well.
     */
    public Graph removeVertex(String vertex) {
        Graph next = new Graph();
        for (Edge edge : edges) {
            if (!edge.getU().equals(vertex) && !edge.getV().equals(vertex)) {
                next.addEdge(edge.getU(), edge.getV());
            }
        }
        return next;
    }

    /**
     * Returns one arbitrary edge from the graph.
     */
    public Edge pickAnyEdge() {
        return edges.iterator().next();
    }
}
