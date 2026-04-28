import java.util.*;

/**
 * Graph implementation for representing song similarity relationships.
 * 
 * Each Song is modeled as a node, and edges represent similarity
 * between songs (e.g., same genre, artist, or user preference).
 * 
 * Data Structure Justification:
 *  - Uses an adjacency list (HashMap<Song, List<Song>>) for efficient storage.
 *  - HashMap provides O(1) average time for node access.
 * - ArrayList allows efficient traversal of neighbors.
 * 
 * This graph is used for:
 * - Generating song recommendations
 * - Exploring related songs
 * - Supporting recommendation algorithms
 */

// Core structure for recommendation system based on song relationships
public class SongGraph {

    /**
     * Adjacency list representation:
     * Each key is a song, and the value is a list of similar songs.
     */
    private HashMap<Song, List<Song>> graph = new HashMap<>();

    /**
     * Adds a song as a node in the graph if not already present.
     * 
     * Time Complexity: O(1) average
     * 
     * @param song the song to add
     */
    public void addSong(Song song) {
        // Ensure each song has an adjacency list
        graph.putIfAbsent(song, new ArrayList<>());
    }

    /**
     * Creates a bidirectional (undirected) relationship between two songs.
     * 
     * This means:
     * - If A is similar to B, then B is also similar to A
     * 
     * Time Complexity: O(1) average
     * 
     * @param a first song
     * @param b second song
     */
    public void addRelation(Song a, Song b) {
        
        // Ensure both songs exist in the graph
        addSong(a);
        addSong(b);
        
        // Add edge in both directions (undirected graph)
        graph.get(a).add(b);
        graph.get(b).add(a);
    }

    /**
     * Displays recommended songs based on similarity.
     * 
     * Retrieves neighboring nodes (similar songs) from the graph.
     * 
     * Time Complexity: O(k), where k = number of similar songs
     * 
     * @param song the base song for recommendations
     */
    public void recommend(Song song) {
       
        // Check if song exists in graph
        if (!graph.containsKey(song)) {
            System.out.println("No recommendations available.");
            return;
        }

        List<Song> similarSongs = graph.get(song);
        
        // Handle case with no neighbors
        if (similarSongs.isEmpty()) {
            System.out.println("No similar songs found for " + song.getTitle());
            return;
        }

        System.out.println("Recommended for '" + song.getTitle() + "':");
        
        // Traverse adjacency list to display recommendations 
        for (Song s : similarSongs) {
            System.out.println("- " + s.getTitle() + " - " + s.getArtist());
        }
    }
    /**
     * Retrieves neighboring (similar) songs for a given song.
     * 
     * If the song does not exist, an empty list is returned.
     * 
     * Time Complexity: O(1) average
     * 
     * @param song the song whose neighbors are requested
     * @return list of similar songs
     */
    public List<Song> getNeighbors(Song song) {
        
        // Return neighbors or empty list to avoid null checks    
        return graph.getOrDefault(song, new ArrayList<>());
    }
}