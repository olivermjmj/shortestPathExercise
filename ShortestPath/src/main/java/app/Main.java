package app;

import java.util.*;

public class Main {

    private static class NodeWithDist implements Comparable<NodeWithDist> {
        WeightedNode node;
        int dist;

        public NodeWithDist(WeightedNode node, int dist) {
            this.node = node;
            this.dist = dist;
        }

        @Override
        public int compareTo(NodeWithDist other) {
            return Integer.compare(this.dist, other.dist);
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    //Dijkstra algorithm for finding the shortest path
    public static void findShortestPath(WeightedNode source, WeightedNode destination) {

        Map<WeightedNode, WeightedNode> prev = new HashMap<>();
        Map<WeightedNode, Integer> dist = new HashMap<>();
        Set<WeightedNode> visited = new HashSet<>();

        PriorityQueue<NodeWithDist> queue = new PriorityQueue<>();

        queue.add(new NodeWithDist(source, 0));
        dist.put(source, 0);

        while (!queue.isEmpty()) {

            NodeWithDist current =queue.poll();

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

                int newDist = current.dist + weight;

                if (newDist < dist.getOrDefault(neighbor, Integer.MAX_VALUE)) {

                    dist.put(neighbor, newDist);
                    prev.put(neighbor, current.node);

                    queue.add(new NodeWithDist(neighbor, newDist));
                }
            }
        }

        printShortestPath(destination, prev, dist);
    }

    //------------------------------------------------------------------------------------------------------------------

    public static void printShortestPath(
            WeightedNode destination,
            Map<WeightedNode, WeightedNode> prev,
            Map<WeightedNode, Integer> dist) {

        if (!dist.containsKey(destination)) {
            System.out.println("No path found");
            return;
        }

        List<WeightedNode> path = new ArrayList<>();
        WeightedNode current = destination;

        while (current != null) {
            path.add(current);
            current = prev.get(current);
        }

        Collections.reverse(path);

        System.out.println("Shortest path:");

        for (WeightedNode node : path) {
            System.out.print(node.getName() + " ");
        }

        System.out.println();
        System.out.println("Total distance: " + dist.get(destination));
    }

    //------------------------------------------------------------------------------------------------------------------

    //Creates a grid of x * y
    public static WeightedNode[][] gridCreator(int x, int y, boolean namedCities) {

        WeightedNode[][] grid = new WeightedNode[y][x];
        int counter = 1;

        String[] prefixes = {
                "Nord", "Syd", "Øster", "Vester",
                "Skov", "Sø", "Bakke", "Hede"
        };

        String[] suffixes = {
                "by", "borg", "sted", "dal",
                "lund", "havn", "holm", "købing"
        };

        for (int row = 0; row < y; row++) {
            for (int col = 0; col < x; col++) {

                String name = String.valueOf(counter++);

                if (namedCities) {
                    name = prefixes[row % prefixes.length]
                            + suffixes[col % suffixes.length];
                }

                grid[row][col] = new WeightedNode(name, col, row);
            }
        }

        return grid;
    }

    //------------------------------------------------------------------------------------------------------------------

    //Adds the connections between the grid, such that 1 has 2 & 5 as it's neighbors if it is a 4 * 4 grid
    public static void connectNodes(WeightedNode[][] grid) {

        //Using a seed to make debugging and exam explanations easier
        Random random = new Random(42);

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {

                WeightedNode current = grid[row][col];

                // Up
                if (row > 0) {
                    current.addNeighbor(grid[row - 1][col], random.nextInt(10) + 1);
                }

                // Down
                if (row < grid.length - 1) {
                    current.addNeighbor(grid[row + 1][col], random.nextInt(10) + 1);
                }

                // Left
                if (col > 0) {
                    current.addNeighbor(grid[row][col - 1], random.nextInt(10) + 1);
                }

                // Right
                if (col < grid[row].length - 1) {
                    current.addNeighbor(grid[row][col + 1], random.nextInt(10) + 1);
                }
            }
        }
    }

    //------------------------------------------------------------------------------------------------------------------

    public static void main(String[] args) {

        WeightedNode[][] dijkstraGrid = gridCreator(4,4, false);
        WeightedNode[][] aStarGrid = Main.gridCreator(8, 8, true);

        connectNodes(dijkstraGrid);
        connectNodes(aStarGrid);

        //Dijkstra
        System.out.println("Dijkstra");
        findShortestPath(dijkstraGrid[0][0], dijkstraGrid[dijkstraGrid.length - 1][dijkstraGrid[0].length - 1]);

        //A*
        System.out.println("\nA*:");
        AStar.findShortestPath(aStarGrid[0][0], aStarGrid[aStarGrid.length - 1][aStarGrid[0].length - 1]);
    }
}