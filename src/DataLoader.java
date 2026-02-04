import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Data loading class
 * Unorthodox: Uses recursive descent parser for line parsing
 */
public class DataLoader {

    // Load movies and actors
    public void loadMovies(String filename, Graph graph) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (isEmptyLine(line, 0))
                    continue;

                // Parse with recursive descent parser
                ParseResult result = parseMovieLine(line.toCharArray(), 0);
                if (result == null || result.movieTitle == null)
                    continue;

                // Add edges between actors
                String[] actors = result.actors;
                int actorCount = result.actorCount;

                // Add edge for all pairs
                for (int i = 0; i < actorCount; i++) {
                    for (int j = i + 1; j < actorCount; j++) {
                        graph.addEdge(actors[i], actors[j], result.movieTitle);
                    }
                }
            }
        }
    }

    // Check if line is empty - recursive check
    private boolean isEmptyLine(String line, int index) {
        if (line == null)
            return true;
        if (index >= line.length())
            return true;

        char c = line.charAt(index);
        if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
            return false;
        }
        return isEmptyLine(line, index + 1);
    }

    // Recursive descent parser
    private ParseResult parseMovieLine(char[] chars, int startPos) {
        if (chars == null || chars.length == 0)
            return null;

        ParseResult result = new ParseResult();

        // Get movie title (until first / character)
        int pos = startPos;
        StringBuilder titleBuilder = new StringBuilder();

        while (pos < chars.length && chars[pos] != '/') {
            titleBuilder.append(chars[pos]);
            pos++;
        }

        result.movieTitle = titleBuilder.toString();
        pos++; // Skip / character

        // Parse actors
        result.actors = new String[10000]; // Fixed size array
        result.actorCount = 0;

        while (pos < chars.length) {
            StringBuilder actorBuilder = new StringBuilder();

            while (pos < chars.length && chars[pos] != '/') {
                actorBuilder.append(chars[pos]);
                pos++;
            }

            String actor = trimRecursive(actorBuilder.toString(), 0, actorBuilder.length() - 1);
            if (actor != null && !actor.isEmpty()) {
                result.actors[result.actorCount++] = actor;
            }

            pos++; // Skip / character
        }

        return result;
    }

    // Recursive trim
    private String trimRecursive(String s, int start, int end) {
        if (s == null || start > end)
            return "";

        // Leading whitespace
        if (start < s.length() && isWhitespace(s.charAt(start))) {
            return trimRecursive(s, start + 1, end);
        }

        // Trailing whitespace
        if (end >= 0 && end < s.length() && isWhitespace(s.charAt(end))) {
            return trimRecursive(s, start, end - 1);
        }

        if (start > end)
            return "";

        // Build substring - recursive
        return buildSubstring(s, start, end + 1, new StringBuilder());
    }

    // Build substring
    private String buildSubstring(String s, int current, int end, StringBuilder sb) {
        if (current >= end || current >= s.length()) {
            return sb.toString();
        }
        sb.append(s.charAt(current));
        return buildSubstring(s, current + 1, end, sb);
    }

    // Whitespace check
    private boolean isWhitespace(char c) {
        // Check with ASCII values
        int ascii = (int) c;
        return ascii == 32 || ascii == 9 || ascii == 10 || ascii == 13;
    }

    // Parse result
    private static class ParseResult {
        String movieTitle;
        String[] actors;
        int actorCount;
    }
}