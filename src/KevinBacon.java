import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class KevinBacon {

    public static void main(String[] args) {
        Graph graph = new Graph();
        DataLoader loader = new DataLoader();

        System.out.println("Loading movies...");
        try {
            loader.loadMovies("movies.txt", graph);
        } catch (IOException e) {
            System.err.println("Error loading movies.txt: " + e.getMessage());
            return;
        }
        System.out.println("Movies loaded.");

        Scanner scanner = new Scanner(System.in);
        String sourceActor = "Bacon, Kevin";

        System.out.print("Enter the source actor (default: Bacon, Kevin): ");
        String input = scanner.nextLine().trim();
        if (!input.isEmpty()) {
            sourceActor = input;
        }
        scanner.close();

        if (!graph.getActors().contains(sourceActor)) {
            System.out.println("Actor '" + sourceActor + "' not found in the database.");
            return;
        }

        System.out.println("Computing numbers for " + sourceActor + "...");
        Graph.BfsResult result = graph.bfs(sourceActor);

        printHistogram(result.distances, graph);

        System.out.println("\nProcessing queries from test-sample.txt...");
        processQueries("test-sample.txt", sourceActor, graph, result);
    }

    private static void printHistogram(Map<String, Integer> distances, Graph graph) {
        Map<Integer, Integer> histogram = new TreeMap<>();
        int infinityCount = 0;

        // Count frequencies
        // Note: distances only contains reachable actors.
        // We need to know the total number of actors to calculate infinity count?
        // The graph object has all actors.

        // Actually, let's pass the graph to this method or just use the distances size
        // vs total actors.
        // But wait, the graph object is not passed here.
        // Let's assume for now we only care about reachable ones for the histogram
        // numbers,
        // and "infinity" is the count of actors NOT in the distances map.

        // Refactoring: I need the total count of actors to calculate infinity.
        // I will just iterate over the distances values.

        for (int dist : distances.values()) {
            histogram.put(dist, histogram.getOrDefault(dist, 0) + 1);
        }

        System.out.println("\nDistribution Table");
        System.out.println("Bacon number Frequency");
        System.out.println("--------------------------------------------------");

        for (Map.Entry<Integer, Integer> entry : histogram.entrySet()) {
            System.out.printf("%-12d %d%n", entry.getKey(), entry.getValue());
        }

        int totalActors = graph.getActors().size();
        int reachableActors = distances.size();
        infinityCount = totalActors - reachableActors;

        if (infinityCount > 0) {
            System.out.printf("%-12s %d%n", "infinity", infinityCount);
        }
    }

    private static void processQueries(String filename, String source, Graph graph, Graph.BfsResult result) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String actor = line.trim();
                if (actor.isEmpty())
                    continue;

                if (!graph.getActors().contains(actor)) {
                    System.out.println(actor + " is not in the database.");
                    continue;
                }

                if (!result.distances.containsKey(actor)) {
                    System.out.println(actor + " has a Bacon number of infinity");
                } else {
                    int distance = result.distances.get(actor);
                    System.out.println(actor + " has a Bacon number of " + distance);
                    printPath(actor, source, graph, result.predecessors);
                }
                System.out.println();
            }
        } catch (IOException e) {
            System.err.println("Error reading " + filename + ": " + e.getMessage());
        }
    }

    private static void printPath(String target, String source, Graph graph, Map<String, String> predecessors) {
        String current = target;
        while (!current.equals(source)) {
            String prev = predecessors.get(current);
            String movie = graph.getMovie(current, prev);
            System.out.println(current + " was in \"" + movie + "\" with " + prev);
            current = prev;
        }
    }
}
