import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    /**
     * Loads movies and actors from the specified file into the graph.
     * File format: Movie Title (Year)/Actor1/Actor2/...
     */
    public void loadMovies(String filename, Graph graph) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;

                String[] parts = line.split("/");
                if (parts.length < 2)
                    continue; // Need at least movie title and one actor (though 1 actor makes no edges)

                String movieTitle = parts[0];
                List<String> actors = new ArrayList<>();
                for (int i = 1; i < parts.length; i++) {
                    actors.add(parts[i].trim());
                }

                // Add edges between all pairs of actors in this movie
                for (int i = 0; i < actors.size(); i++) {
                    for (int j = i + 1; j < actors.size(); j++) {
                        graph.addEdge(actors.get(i), actors.get(j), movieTitle);
                    }
                }
            }
        }
    }
}
