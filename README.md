# 🧩 CRDT Graph Store (Pure Java -- Custom CRDT Implementation)

> A distributed, conflict‑free, in‑memory graph storage built using
> **custom CRDTs in Java**.\
> No Akka, no frameworks --- only core Java to understand how CRDTs work
> internally.

This project demonstrates how to design a **scalable graph structure**
that supports:

-   Dynamic topology (nodes and edges can be added anytime)
-   Conflict‑free merges between replicas
-   Low memory footprint
-   Eventually consistent distributed state

------------------------------------------------------------------------

## 🚀 Problem Statement

In distributed systems, when multiple nodes modify graph data
concurrently, we face:

-   Data conflicts
-   Complex merge logic
-   Locking or centralized database
-   Synchronization issues

### ✅ Goal

Design a **graph data structure** where:

-   Each replica can update independently
-   Merging two replicas is automatic
-   No conflicts occur
-   No locks, no central coordinator

This is achieved using **CRDT (Conflict‑free Replicated Data Types)**.

------------------------------------------------------------------------

## 🧠 Core CRDT Used: OR‑Set (Observed Remove Set)

OR‑Set guarantees:

-   Safe concurrent add/remove
-   Deterministic merge
-   No duplicates
-   No conflicts

We use OR‑Set to store:

-   Edges of a node
-   Properties of a node

------------------------------------------------------------------------

## 🏗️ High Level Architecture
```
Replica A (GraphCRDT)                 Replica B (GraphCRDT)
----------------------                ----------------------
Vertices: A, B                       Vertices: B, C, D
Edge: A -> B                         Edges: C -> D, B -> C
Vertex C removed

                    merge()

Final State on Both Replicas
----------------------------
Vertices: A, B, C, D

Edges:
A -> B
B -> C
C -> D


```

Each replica is a full in-memory graph powered by CRDT sets.

------------------------------------------------------------------------

## 🗂️ Project Structure

    src/main/java/com/nashtech
     ├─ crdt/
         ├─ CrdtGraphMain.java
         └─ Edge.java
         ├─ GraphCRDT.java
         └─ ORSet.java

------------------------------------------------------------------------

## 🧩 Class Responsibilities

  Class            Responsibility
  ---------------- ------------------------------------
  ORSet            CRDT set implementation
  VersionedValue   Unique tag for each element
  GraphNode        Represents a graph node with edges
  GraphStore       Holds all nodes
  Main             Test and demo merges

------------------------------------------------------------------------

## 🔄 How OR‑Set Works

ORSet is used internally by GraphCRDT to store:

- Vertices
- Edges

**When a vertex or edge is added:**
```
add("C") → (C, uniqueTag1)
add("C") on other replica → (C, uniqueTag2)
```

After merge, both tags exist → element exists once.

When Replica A removes vertex C, it only removes the tags it has seen.

Replica B still has its own tag for C, so after merge:

`Vertex C is not lost.`

This is the key CRDT property: no accidental deletion during concurrent operations.

------------------------------------------------------------------------

## 🧪 Sample Test Scenario

Two replicas operate independently and later sync.

### **Replica A operations**

- Add vertices: A, B, C
- Add edge: A → B
- Remove vertex: C

### **Replica B operations**

- Add vertices: B, C, D
- Add edges:
  - C → D 
  - B → C

Before sync, both replicas have different graph states.

After calling:

````
replicaA.merge(replicaB);
replicaB.merge(replicaA);
````

Both replicas converge to the same final graph automatically without conflicts.

------------------------------------------------------------------------

## ▶️ How to Run

Run `CrdtGraphMain.java`:

It will:

1.  Create two graph replicas
2.  Add edges independently
3.  Merge them
4.  Print final graph

------------------------------------------------------------------------

## 💻 Example Usage

``` java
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
```

Output:
```
Vertices: [A, B, C, D]
Edges: [Edge[from=A, to=B], Edge[from=B, to=C], Edge[from=C, to=D]]
```

------------------------------------------------------------------------

## 🌍 Real World Use Cases

  Domain                Usage
  --------------------- ----------------------------------
  Offline apps          Sync data when online
  Collaboration tools   Conflict‑free edits
  Graph databases       Distributed relationship storage
  IoT                   Device state sync
  Caches                Eventually consistent cache

------------------------------------------------------------------------

## ✅ Advantages

  Traditional                CRDT Graph
  -------------------------- -------------------
  DB locks                   No locks
  Conflict resolution code   Automatic
  Central server             Fully distributed
  Complex sync               Simple merge

------------------------------------------------------------------------

## 🧠 Mental Model

> Each replica is free to change data.\
> When replicas meet, data **converges automatically**.

------------------------------------------------------------------------

## 📌 Future Enhancements

-   Persist CRDT state to disk
-   Network sync between replicas
-   Visualization of graph
-   Support for properties (OR‑Map)

------------------------------------------------------------------------

## 🏁 Summary

This project teaches how to build:

> **A conflict‑free, mergeable, distributed graph structure using pure
> Java CRDT concepts.**
