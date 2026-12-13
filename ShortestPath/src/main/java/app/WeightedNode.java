package app;

import java.util.HashMap;
import java.util.Map;

public class WeightedNode {

    private String name;
    private Map<WeightedNode, Integer> neighbors;

    //A*
    private int x;
    private int y;

    public WeightedNode(String name) {
        this.name = name;
        this.neighbors = new HashMap<>();
    }

    //A*
    public WeightedNode(String name, int x, int y) {
        this.name = name;
        this.neighbors = new HashMap<>();
        this.x = x;
        this.y = y;
    }

    //------------------------------------------------------------------------------------------------------------------

    public void setName(String name) {
        this.name = name;
    }

    //------------------------------------------------------------------------------------------------------------------

    public String getName() {
        return name;
    }

    //------------------------------------------------------------------------------------------------------------------

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    //------------------------------------------------------------------------------------------------------------------

    public Map<WeightedNode, Integer> getNeighbors() {
        return neighbors;
    }

    //------------------------------------------------------------------------------------------------------------------

    public void addNeighbor(WeightedNode neighbor, int weight) {

        if (neighbor == null) {
            throw new IllegalArgumentException("Neighbor cannot be null");
        }

        if (weight < 0) {
            throw new IllegalArgumentException("Weight cannot be negative");
        }

        neighbors.put(neighbor, weight);
    }
}