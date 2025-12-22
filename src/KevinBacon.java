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

    // Print histogram - sorted with Bubble sort
    private static void printHistogram(Map<String, Integer> distances, Graph graph) {
        // Use array for frequency count (unorthodox)
        int[] frequencies = new int[1000]; // Max 1000 bacon number
        int maxBacon = 0;

        for (int dist : distances.values()) {
            frequencies[dist]++;
            if (dist > maxBacon)
                maxBacon = dist;
        }

        // Create histogram entries
        int[][] entries = new int[maxBacon + 1][2]; // [baconNum, frequency]
        int entryCount = 0;

        for (int i = 0; i <= maxBacon; i++) {
            if (frequencies[i] > 0) {
                entries[entryCount][0] = i;
                entries[entryCount][1] = frequencies[i];
                entryCount++;
            }
        }

        // Sort with bubble sort (unorthodox - even though already sorted)
        bubbleSortEntries(entries, entryCount);

        System.out.println("\nDistribution Table");
        System.out.println("Bacon number Frequency");
        System.out.println("--------------------------------------------------");

        for (int i = 0; i < entryCount; i++) {
            // Manual formatting
            String numStr = intToStringManual(entries[i][0]);
            String freqStr = intToStringManual(entries[i][1]);
            System.out.println(padRight(numStr, 12) + " " + freqStr);
        }

        // Calculate infinity
        int totalActors = graph.getActors().size();
        int reachableActors = distances.size();
        int infinityCount = totalActors - reachableActors;

        if (infinityCount > 0) {
            System.out.println(padRight("infinity", 12) + " " + intToStringManual(infinityCount));
        }
    }

    // Bubble sort - with XOR based comparison
    private static void bubbleSortEntries(int[][] entries, int count) {
        boolean swapped;
        int n = count;

        do {
            swapped = false;
            for (int i = 1; i < n; i++) {
                // XOR based comparison
                int xor = entries[i - 1][0] ^ entries[i][0];
                boolean shouldSwap = false;

                if (xor != 0) {
                    int highBit = Integer.highestOneBit(xor);
                    shouldSwap = (entries[i - 1][0] & highBit) != 0;
                }

                if (shouldSwap) {
                    // Swap
                    int[] temp = entries[i - 1];
                    entries[i - 1] = entries[i];
                    entries[i] = temp;
                    swapped = true;
                }
            }
            n--;
        } while (swapped);
    }

    // Integer to string - manual conversion
    private static String intToStringManual(int num) {
        if (num == 0)
            return "0";

        char[] buffer = new char[12];
        int pos = buffer.length - 1;
        boolean negative = num < 0;
        if (negative)
            num = -num;

        while (num > 0) {
            buffer[pos--] = (char) ('0' + (num % 10));
            num /= 10;
        }

        if (negative)
            buffer[pos--] = '-';

        // Create substring
        return new String(buffer, pos + 1, buffer.length - pos - 1);
    }

    // Add padding
    private static String padRight(String s, int width) {
        if (s.length() >= width)
            return s;

        char[] result = new char[width];
        for (int i = 0; i < s.length(); i++) {
            result[i] = s.charAt(i);
        }
        for (int i = s.length(); i < width; i++) {
            result[i] = ' ';
        }
        return new String(result);
    }

    private static void processQueries(String filename, String source, Graph graph, Graph.BfsResult result) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String actor = trimManual(line);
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

    // Manual trim
    private static String trimManual(String s) {
        if (s == null)
            return "";

        int start = 0;
        int end = s.length() - 1;

        while (start <= end && isWhitespace(s.charAt(start)))
            start++;
        while (end >= start && isWhitespace(s.charAt(end)))
            end--;

        if (start > end)
            return "";

        // Substring - character by character
        StringBuilder sb = new StringBuilder();
        for (int i = start; i <= end; i++) {
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }

    private static boolean isWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    // Print path - reverse order recursive (unorthodox)
    private static void printPath(String target, String source, Graph graph, Map<String, String> predecessors) {
        // Collect path to stack then print
        Deque<String[]> pathStack = new ArrayDeque<>();
        collectPathReverse(target, source, graph, predecessors, pathStack);

        // Print from stack (LIFO -> correct order)
        while (!pathStack.isEmpty()) {
            String[] step = pathStack.pop();
            System.out.println(step[0] + " was in \"" + step[1] + "\" with " + step[2]);
        }
    }

    // Collect path in reverse order
    private static void collectPathReverse(String current, String source, Graph graph,
            Map<String, String> predecessors, Deque<String[]> stack) {
        if (compareStrings(current, source))
            return;

        String prev = predecessors.get(current);
        String movie = graph.getMovie(current, prev);

        // First recursive call, then add to stack (reverse order)
        collectPathReverse(prev, source, graph, predecessors, stack);
        stack.push(new String[] { current, movie, prev });
    }

    // String comparison - XOR based
    private static boolean compareStrings(String s1, String s2) {
        if (s1 == null && s2 == null)
            return true;
        if (s1 == null || s2 == null)
            return false;
        if (s1.length() != s2.length())
            return false;

        int xorSum = 0;
        for (int i = 0; i < s1.length(); i++) {
            xorSum |= (s1.charAt(i) ^ s2.charAt(i));
        }
        return xorSum == 0;
    }
}
