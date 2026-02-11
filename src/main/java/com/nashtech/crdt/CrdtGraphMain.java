package com.nashtech.crdt;

public class CrdtGraphMain {

    // ---------------- Demo ----------------
    public static void main(String[] args) {

        GraphCRDT replicaA = new GraphCRDT();
        GraphCRDT replicaB = new GraphCRDT();

        // -------- Replica A operations --------
        replicaA.addVertex("A");
        replicaA.addVertex("B");
        replicaA.addVertex("C");

        replicaA.addEdge("A", "B");

        replicaA.removeVertex("C");

        // -------- Replica B operations --------
        replicaB.addVertex("B");
        replicaB.addVertex("C");
        replicaB.addVertex("D");

        replicaB.addEdge("C", "D");
        replicaB.addEdge("B", "C");

        replicaA.printState("Node A BEFORE SYNC");
        replicaB.printState("Node B BEFORE SYNC");

        // -------- Sync happens --------
        replicaA.merge(replicaB);
        replicaB.merge(replicaA);

        replicaA.printState("Node A AFTER SYNC");
        replicaB.printState("Node B AFTER SYNC");
    }
}
