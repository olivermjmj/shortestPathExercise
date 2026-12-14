# Graphs and Shortest Path

## Interactive exam visualization

The buildless website is in [`docs/`](docs/index.html). Open `docs/index.html` in a modern browser, or serve the repository as static files. It mirrors the Java grid connection order and seeded edge weights, and offers step controls for graph traversal, Dijkstra, A*, and a same-grid comparison.

To publish it with GitHub Pages, open the repository's **Settings → Pages**, choose **Deploy from a branch**, select **main** and **/docs**, then save. No build step or backend is needed.

## Purpose

This project implements Dijkstra and A* to find the shortest path in a directed, weighted graph. Nodes represent locations, edges represent connections, and weights represent travel costs.

The project uses Java 17 and models graphs as grids with horizontal and vertical connections.

## Project Structure

| Class | Responsibility |
|---|---|
| `Main.java` | Creates graphs, implements Dijkstra and reconstructs paths |
| `WeightedNode.java` | Represents a node, its coordinates and weighted neighbors |
| `AStar.java` | Implements A* and Manhattan Distance |

## Running the Project

Open the `ShortestPath` project in IntelliJ IDEA using Java 17 and run `app.Main`.

Both algorithms print the resulting path and total distance in the console.

## 1. Graph Representation

Each node stores its neighbors and their edge weights in a `HashMap`.

```java
private Map<WeightedNode, Integer> neighbors;
```

This is an adjacency list representation. Only existing connections are stored.

| Representation | Space Complexity |
|---|---|
| Adjacency List | O(V + E) |
| Adjacency Matrix | O(V²) |

V represents the number of vertices and E represents the number of directed edges.

The grids use a fixed random seed of 42 and edge weights between 1 and 10. Opposite directions can have different weights.

## 2. Dijkstra

Dijkstra finds the shortest path in a graph with nonnegative edge weights. It processes the node with the smallest known distance from the source first.

| Data Structure | Purpose |
|---|---|
| PriorityQueue | Selects the node with the lowest known distance |
| HashMap `dist` | Stores the best known distance to each node |
| HashMap `prev` | Stores predecessors for path reconstruction |
| HashSet `visited` | Prevents repeated processing of completed nodes |

### Relaxation

```java
int newDist = current.dist + weight;
```

If the new distance is smaller than the previously known distance, the algorithm updates `dist` and `prev` and inserts a new queue entry. Old queue entries can remain in the queue, but completed nodes are skipped.

The final path is reconstructed by following predecessors from the destination and reversing the resulting list.

### Result

| Property | Result |
|---|---|
| Grid size | 4 × 4 |
| Nodes | 16 |
| Source | 1 |
| Destination | 16 |
| Total distance | 12 |

Path: `1 → 5 → 9 → 10 → 11 → 15 → 16`

## 3. A*

A* extends the search with a heuristic that estimates the remaining distance to the destination.

`f(n) = g(n) + h(n)`

| Value | Meaning |
|---|---|
| g | Known distance from the source |
| h | Estimated remaining distance |
| f | Estimated total distance |

The priority queue selects the node with the lowest f value. Relaxation still compares actual distances using g, not f.

### Manhattan Distance

```java
Math.abs(current.getX() - destination.getX()) + Math.abs(current.getY() - destination.getY());
```

Manhattan Distance is an admissible and consistent heuristic for this grid because movement is limited to four directions and every edge costs at least 1. It never overestimates the remaining cost.

### Result

| Property | Result |
|---|---|
| Grid size | 8 × 8 |
| Nodes | 64 |
| Source | Nordby |
| Destination | Hedekøbing |
| Total distance | 48 |

Path: `Nordby → Sydby → Østerby → Østerborg → Østersted → Østerdal → Vesterdal → Skovdal → Sødal → Sølund → Bakkelund → Hedelund → Hedehavn → Hedeholm → Hedekøbing`

## 4. Algorithm Comparison

| Property | Dijkstra | A* |
|---|---|---|
| Priority | g | g + h |
| Heuristic | No | Yes |
| Worst case time | O((V + E) log V) | O((V + E) log V) |
| Auxiliary space | O(V + E) | O(V + E) |
| Optimal path in this project | Yes | Yes |

The complexity bounds apply to these implementations on simple graphs with a consistent heuristic for A*. Both implementations can keep multiple entries for the same node in the priority queue. On these grids, E is O(V), so the bounds simplify to O(V log V) time and O(V) auxiliary space.

A* can explore fewer nodes than Dijkstra by prioritizing promising routes. If the heuristic is always zero, A* behaves like Dijkstra.

## 5. Testing and Limitations

Both algorithms have been run successfully on their respective grids. The results above are from the recorded console runs.

The two runs use different graphs, so their total distances cannot be used to compare algorithm performance. A direct comparison should run both algorithms on the same graph with the same source and destination and compare distances and explored nodes.

The Dijkstra example currently uses numbered nodes rather than city names. The A* example uses generated city names.

Graphical visualization is not verified here. The console currently prints the final paths and distances.

## Conclusion

BFS finds shortest paths in unweighted graphs, while Dijkstra handles nonnegative edge weights. A* uses a heuristic to guide the search towards a specific destination while preserving optimality under the conditions used in this project.

The choice of graph representation, priority queue and heuristic affects the efficiency of the search.
