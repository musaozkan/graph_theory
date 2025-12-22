# Kevin Bacon Number Calculator

A Java implementation of the "Six Degrees of Kevin Bacon" game that computes the shortest path between actors through their movie co-appearances.

## How to Compile and Run

### Prerequisites
- Java 17 or later

### Compilation
```bash
javac -d bin src/*.java
```

### Running the Program
```bash
java -cp bin KevinBacon
```

The program will:
1. Load movie data from `movies.txt`
2. Prompt for a source actor (press Enter for default: "Bacon, Kevin")
3. Display a distribution table of Bacon numbers
4. Process queries from `test-sample.txt` and display the shortest path for each actor

### Input Files

**movies.txt** - Movie and cast data in format:
```
Movie Title (Year)/Actor1, Firstname/Actor2, Firstname/...
```

**test-sample.txt** - List of actors to query (one per line):
```
Cruise, Tom
Hanks, Tom
...
```

## Design Choices

### Graph Representation (Graph.java)

The graph uses a linked list structure with ActorNode and EdgeNode classes to represent the co-appearance network. Each actor node maintains its own edge list for neighbor connections. BFS traversal is implemented using a dual-stack approach for queue operations.

### Data Loading (DataLoader.java)

The parser processes movie lines character by character, extracting the movie title and actor names. Whitespace handling is done through recursive trimming functions.

### Main Program (KevinBacon.java)

The histogram is built using frequency arrays and sorted with bubble sort. Path reconstruction collects the chain in a stack before printing to ensure correct ordering.

## Example Output

```
Distribution Table
Bacon number Frequency
--------------------------------------------------
0            1
1            58
2            70
3            60
4            19
infinity     21

Cruise, Tom has a Bacon number of 1
Cruise, Tom was in "A Few Good Men (1992)" with Bacon, Kevin

DiCaprio, Leonardo has a Bacon number of 2
DiCaprio, Leonardo was in "Titanic (1997)" with Paxton, Bill
Paxton, Bill was in "Apollo 13 (1995)" with Bacon, Kevin
```

## File Structure

```
graph_theory/
├── src/
│   ├── KevinBacon.java    # Main program
│   ├── Graph.java         # Graph data structure
│   └── DataLoader.java    # File parser
├── bin/                   # Compiled classes
├── movies.txt             # Movie database
├── test-sample.txt        # Query actors
└── README.md
```

## Author

CSE4030 Graph Theory and Applications - Project