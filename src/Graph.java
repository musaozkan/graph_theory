import java.util.*;

public class Graph {
    // Adjacency list: Actor -> Set of co-stars
    private Map<String, Set<String>> adj = new HashMap<>();
    
    // Edge labels: Actor -> (Neighbor -> Movie Title)
    // Note: If multiple movies connect two actors, any one of them is sufficient for the path.
    // We store one movie title per connection.
    private Map<String, Map<String, String>> edgeLabels = new HashMap<>();

    /**
     * Adds an undirected edge between two actors with a movie label.
     */
    public void addEdge(String actor1, String actor2, String movie) {
        adj.computeIfAbsent(actor1, k -> new HashSet<>()).add(actor2);
        adj.computeIfAbsent(actor2, k -> new HashSet<>()).add(actor1);

        edgeLabels.computeIfAbsent(actor1, k -> new HashMap<>()).put(actor2, movie);
        edgeLabels.computeIfAbsent(actor2, k -> new HashMap<>()).put(actor1, movie);
    }

    /**
     * Returns the set of all actors in the graph.
     */
    public Set<String> getActors() {
        return adj.keySet();
    }

    /**
     * Performs BFS from the source actor.
     * Returns a Result object containing distances and predecessors.
     */
    public BfsResult bfs(String source) {
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> predecessors = new HashMap<>();
        
        if (!adj.containsKey(source)) {
            return new BfsResult(distances, predecessors);
        }

        Queue<String> queue = new LinkedList<>();
        queue.add(source);
        distances.put(source, 0);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            
            if (adj.containsKey(current)) {
                for (String neighbor : adj.get(current)) {
                    if (!distances.containsKey(neighbor)) {
                        distances.put(neighbor, distances.get(current) + 1);
                        predecessors.put(neighbor, current);
                        queue.add(neighbor);
                    }
                }
            }
        }
        
        return new BfsResult(distances, predecessors);
    }

    /**
     * Helper to get the movie connecting two actors.
     */
    public String getMovie(String actor1, String actor2) {
        if (edgeLabels.containsKey(actor1)) {
            return edgeLabels.get(actor1).get(actor2);
        }
        return null;
    }

    public static class BfsResult {
        public final Map<String, Integer> distances;
        public final Map<String, String> predecessors;

        public BfsResult(Map<String, Integer> distances, Map<String, String> predecessors) {
            this.distances = distances;
            this.predecessors = predecessors;
        }
    }
}
