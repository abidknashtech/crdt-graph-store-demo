package com.nashtech.crdt;

import java.util.Set;
import java.util.stream.Collectors;

// ---------------- Graph CRDT ----------------
public class GraphCRDT {

        private final ORSet<String> vertices = new ORSet<>();
        private final ORSet<Edge> edges = new ORSet<>();

        public void addVertex(String id) {
            vertices.add(id);
        }

        public void removeVertex(String id) {
            vertices.remove(id);
        }

        public void addEdge(String from, String to) {
            edges.add(new Edge(from, to));
        }

        public void removeEdge(String from, String to) {
            edges.remove(new Edge(from, to));
        }

        public Set<String> getVertices() {
            return vertices.elements();
        }

        public Set<Edge> getEdges() {
            Set<String> validVertices = vertices.elements();

            return edges.elements().stream()
                    .filter(e -> validVertices.contains(e.from())
                              && validVertices.contains(e.to()))
                    .collect(Collectors.toSet());
        }

        public void merge(GraphCRDT other) {
            this.vertices.merge(other.vertices);
            this.edges.merge(other.edges);
        }

        public void printState(String nodeName) {
            System.out.println("\n==== " + nodeName + " Graph State ====");
            System.out.println("Vertices: " + getVertices());
            System.out.println("Edges: " + getEdges());
        }
    }