import java.util.*;

/**
 * Graph class - actor connections
 * Unorthodox: Uses Doubly Linked List and Two-Stack Queue
 */
public class Graph {

    // Doubly Linked List node - instead of adjacency list
    private static class ActorNode {
        String name;
        ActorNode next;
        ActorNode prev;
        EdgeNode edgeHead; // Edge list for this actor
        EdgeNode edgeTail;

        ActorNode(String name) {
            this.name = name;
        }
    }

    // Edge node - neighbor info
    private static class EdgeNode {
        String targetActor;
        String movieTitle;
        EdgeNode next;
        EdgeNode prev;

        EdgeNode(String target, String movie) {
            this.targetActor = target;
            this.movieTitle = movie;
        }
    }

    // Main list
    private ActorNode head;
    private ActorNode tail;
    private int actorCount;

    public Graph() {
        this.head = null;
        this.tail = null;
        this.actorCount = 0;
    }

    // Find or create actor node
    private ActorNode findOrCreateActor(String name) {
        ActorNode node = findActorNode(name);
        if (node != null)
            return node;

        // Create new node and add to tail
        ActorNode newNode = new ActorNode(name);
        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        actorCount++;
        return newNode;
    }

    // Find actor node - linear search
    private ActorNode findActorNode(String name) {
        ActorNode current = head;
        while (current != null) {
            // Character by character comparison
            if (compareStringsRecursive(current.name, name, 0)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    // Recursive string comparison (unorthodox)
    private boolean compareStringsRecursive(String s1, String s2, int index) {
        if (s1 == null && s2 == null)
            return true;
        if (s1 == null || s2 == null)
            return false;
        if (s1.length() != s2.length())
            return false;
        if (index >= s1.length())
            return true;

        // XOR based character comparison
        if ((s1.charAt(index) ^ s2.charAt(index)) != 0)
            return false;

        return compareStringsRecursive(s1, s2, index + 1);
    }

    // Add edge
    public void addEdge(String actor1, String actor2, String movie) {
        ActorNode node1 = findOrCreateActor(actor1);
        ActorNode node2 = findOrCreateActor(actor2);

        // Check if edge already exists
        if (!hasEdge(node1, actor2)) {
            addEdgeToNode(node1, actor2, movie);
        }
        if (!hasEdge(node2, actor1)) {
            addEdgeToNode(node2, actor1, movie);
        }
    }

    // Check if edge exists
    private boolean hasEdge(ActorNode node, String target) {
        EdgeNode edge = node.edgeHead;
        while (edge != null) {
            if (compareStringsRecursive(edge.targetActor, target, 0)) {
                return true;
            }
            edge = edge.next;
        }
        return false;
    }

    // Add edge to node
    private void addEdgeToNode(ActorNode node, String target, String movie) {
        EdgeNode newEdge = new EdgeNode(target, movie);
        if (node.edgeTail == null) {
            node.edgeHead = node.edgeTail = newEdge;
        } else {
            node.edgeTail.next = newEdge;
            newEdge.prev = node.edgeTail;
            node.edgeTail = newEdge;
        }
    }

    // Return all actors as Set
    public Set<String> getActors() {
        Set<String> actors = new HashSet<>();
        ActorNode current = head;
        while (current != null) {
            actors.add(current.name);
            current = current.next;
        }
        return actors;
    }

    // BFS - using Two Stack Queue (unorthodox)
    public BfsResult bfs(String source) {
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> predecessors = new HashMap<>();

        ActorNode sourceNode = findActorNode(source);
        if (sourceNode == null) {
            return new BfsResult(distances, predecessors);
        }

        // Two Stack Queue - queue simulation with two stacks
        Deque<String> inStack = new ArrayDeque<>();
        Deque<String> outStack = new ArrayDeque<>();

        // Enqueue
        inStack.push(source);
        distances.put(source, 0);

        while (!inStack.isEmpty() || !outStack.isEmpty()) {
            // Dequeue - if outStack empty, transfer from inStack
            if (outStack.isEmpty()) {
                while (!inStack.isEmpty()) {
                    outStack.push(inStack.pop());
                }
            }

            String current = outStack.pop();
            ActorNode currentNode = findActorNode(current);

            if (currentNode != null) {
                EdgeNode edge = currentNode.edgeHead;
                while (edge != null) {
                    String neighbor = edge.targetActor;
                    if (!distances.containsKey(neighbor)) {
                        distances.put(neighbor, distances.get(current) + 1);
                        predecessors.put(neighbor, current);
                        // Enqueue
                        inStack.push(neighbor);
                    }
                    edge = edge.next;
                }
            }
        }

        return new BfsResult(distances, predecessors);
    }

    // Get movie info
    public String getMovie(String actor1, String actor2) {
        ActorNode node = findActorNode(actor1);
        if (node == null)
            return null;

        EdgeNode edge = node.edgeHead;
        while (edge != null) {
            if (compareStringsRecursive(edge.targetActor, actor2, 0)) {
                return edge.movieTitle;
            }
            edge = edge.next;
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
