package app;

import java.util.*;

public class AStar {

    private static class NodeWithDist implements Comparable<NodeWithDist> {

        WeightedNode node;
        int g;
        int h;
        int f;


        public NodeWithDist(WeightedNode node, int g, int h) {
            this.node = node;
            this.g = g;
            this.h = h;
            this.f = g + h;
        }

        @Override
        public int compareTo(NodeWithDist other) {
            return Integer.compare(this.f, other.f);
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    public static int heuristic(WeightedNode current, WeightedNode destination) {

        // f(n) = g(n) + h(n)
        return Math.abs(current.getX() - destination.getX()) + Math.abs(current.getY() - destination.getY());
    }

    //------------------------------------------------------------------------------------------------------------------

    //A* algorithm for finding the shortest path
    public static void findShortestPath(WeightedNode source, WeightedNode destination) {

        Map<WeightedNode, WeightedNode> prev = new HashMap<>();
        Map<WeightedNode, Integer> dist = new HashMap<>();
        Set<WeightedNode> visited = new HashSet<>();

        PriorityQueue<NodeWithDist> queue = new PriorityQueue<>();

        queue.add(new NodeWithDist(source, 0, heuristic(source, destination)));

        dist.put(source, 0);

        while (!queue.isEmpty()) {

            AStar.NodeWithDist current =queue.poll();

            if (current.node.equals(destination)) {
                break;
            }

            if (visited.contains(current.node)) {
                continue;
            }

            visited.add(current.node);

            for (Map.Entry<WeightedNode, Integer> entry : current.node.getNeighbors().entrySet()) {

                WeightedNode neighbor = entry.getKey();
                int weight = entry.getValue();

                int newDist = current.g + weight;

                if (newDist < dist.getOrDefault(neighbor, Integer.MAX_VALUE)) {

                    dist.put(neighbor, newDist);
                    prev.put(neighbor, current.node);

                    queue.add(new NodeWithDist(neighbor, newDist, heuristic(neighbor, destination)));
                }
            }
        }


        Main.printShortestPath(destination, prev, dist);
    }
}
