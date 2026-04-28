import java.io.*;
import java.util.*;

/**
 * MusicApp is the central controller of the music streaming platform.
 * 
 * It integrates multiple data structures to efficiently manage songs,
 * user, playlists, and recommendations.
 * 
 * Data Structures Used:
 * - Binary Search Tree (BST): Stores songs in sorted order for efficient search (O(log n))
 * - Graph: Represents relationships between songs for recommendation generation
 * - HashMap: Stores users and playlists for constant-time access (O(1))
 * - Circular Doubly Linked List: Enables efficient playlist navigation (next/previous)
 * 
 * This class acts as the bridge between:
 * - Data storage
 * - Business logic
 * - User interaction (via GUI)
*/

public class MusicApp {

    // Central controller coordinating data structures, logic, and GUI interaction

    // ================= CORE DATA STRUCTURES =================

    /** BST for storing and searching songs efficiently */
    private SongBST bst = new SongBST();

    /** Graph for storing song relationships (recommendations) */
    private SongGraph graph = new SongGraph();

    /** User management system using HashMap */
    private Msystem users = new Msystem();

    // ================= PLAYLIST SYSTEM =================

    /** Stores all playlists by name */
    private HashMap<String, Playlist> playlists = new HashMap<>();

    /** Currently selected playlist */
    private Playlist currentPlaylist = null;

    // ================= ACTIVE USER =================

    /** Currently active user in the system */
    private String activeUser;

    // =========================================================
    // USER SYSTEM
    // =========================================================

    /**
     * Creates a new user and sets them as the active user.
     * Acts like an auto-login system.
     *
     * @param userId unique identifier of the user
     */
    public void createUser(String userId) {
        users.addUser(userId);          // Add user to HashMap system
        activeUser = userId;            // Set as current active user
        System.out.println("User created and logged in: " + userId);
    }

    /**
     * Switches active user (if user exists in system).
     *
     * @param userId user to switch to
     */
    public void switchUser(String userId) {
        if (users.getUser(userId) == null) {
            System.out.println("User not found!");
            return;
        }

        activeUser = userId;
        System.out.println("Switched to user: " + userId);
    }

    // =========================================================
    // FILE LOADING
    // =========================================================

    /**
     * Loads songs into BST and Graph from file.
     *
     * @param file path of song catalogue file
     */
    public void loadCatalogueFromFile(String file) {

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                // Split line into title and artists
                String[] p = line.split(",");

                // Validate correct format (title, artist)
                if (p.length == 2) {

                    // Create Song object
                    Song s = new Song(p[0].trim(), p[1].trim());

                    // Insert into BST from efficient searching
                    bst.root = bst.insert(bst.root, s);

                    // Add to graph for recommendation relationships
                    graph.addSong(s);
                }
            }

            System.out.println("Catalogue loaded!");

        } catch (Exception e) {
            System.out.println("Error loading catalogue: " + e.getMessage());
        }
    }

    /**
     * Loads song relationships for recommendation graph.
     *
     * @param file path of relationship file
     */
    public void loadRelationshipsFromFile(String file) {

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] p = line.split(",");

                if (p.length == 2) {

                    Song a = search(p[0].trim());
                    Song b = search(p[1].trim());

                    // Add undirected relationship
                    if (a != null && b != null)
                        graph.addRelation(a, b);
                }
            }

            System.out.println("Relationships loaded!");

        } catch (Exception e) {
            System.out.println("Error loading relations: " + e.getMessage());
        }
    }

    // =========================================================
    // CATALOGUE
    // =========================================================

    /**
     * Displays all songs in sorted order (BST inorder traversal).
     */
    public void viewCatalogue() {
        bst.inorder(bst.root);
    }

    /**
     * Searches for a song in BST.
     *
     * @param title song title
     * @return Song object if found, else null
     */
    public Song search(String title) {
        return bst.search(bst.root, title);
    }

    // =========================================================
    // PLAYLIST SYSTEM
    // =========================================================

    /**
     * Creates a new playlist and sets it as current.
     *
     * @param name playlist name
     */
    public void createPlaylist(String name) {

        if (playlists.containsKey(name)) {
            System.out.println("Playlist already exists!");
            return;
        }

        Playlist pl = new Playlist(name);
        playlists.put(name, pl);
        currentPlaylist = pl;

        System.out.println("Playlist created: " + name);
    }

    /**
     * Retrieves all playlists in the system.
     * 
     * @return list of all Playlist objects
     */

    public List<Playlist> getAllPlaylists(){
        return new ArrayList<>(playlists.values());
    }

    /**
     * Selects an existing playlist.
     *
     * @param name playlist name
     */
    public void selectPlaylist(String name) {

        Playlist pl = playlists.get(name);

        if (pl == null) {
            System.out.println("Playlist not found!");
            return;
        }

        currentPlaylist = pl;
        System.out.println("Selected playlist: " + name);
    }


    /**
     * Displays all available playlists.
     */
    public void viewPlaylists() {

        if (playlists.isEmpty()) {
            System.out.println("No playlists available.");
            return;
        }

        System.out.println("Playlists:");
        for (String p : playlists.keySet()) {
            System.out.println("- " + p);
        }
    }

    /**
     * Adds a song to the currently selected playlist.
     *
     * @param songTitle title of the song
     */
    public void addToCurrentPlaylist(String songTitle) {

        // Ensure a playlist is selected before adding songs
        if (currentPlaylist == null) {
            System.out.println("Select a playlist first!");
            return;
        }

        // BST search ensures efficient lookup (O(log n))
        Song s = search(songTitle);

        if (s != null) {

            //Attempt to add song (prevents duplicates)
            boolean added = currentPlaylist.add(s);

            if (added) {
                System.out.println("Added to " + currentPlaylist.getName());
            } else {
                System.out.println("Song already exists in playlist!");
            }
        } else {
            System.out.println("Song not found!");
        }
    }

    public void deletePlaylist(String name) {
        if (!playlists.containsKey(name)) {
            System.out.println("Playlist not found!");
            return;
        }

        // Remove playlist from HashMap (O(1) operation)
        playlists.remove(name);

        // Prevent dangling reference if deleted playlist was active
        if (currentPlaylist != null && currentPlaylist.getName().equals(name)) {
            currentPlaylist = null;
        }

        System.out.println("Playlist deleted: " + name);
    }

    // =========================================================
    // PLAYLIST CONTROLS
    // =========================================================

    public void playNext() {
        if (currentPlaylist != null) currentPlaylist.playNext();
        else System.out.println("Select a playlist first!");
    }

    public void playPrevious() {
        if (currentPlaylist != null) currentPlaylist.playPrevious();
        else System.out.println("Select a playlist first!");
    }

    public void shuffle() {
        if (currentPlaylist != null) currentPlaylist.shuffle();
        else System.out.println("Select a playlist first!");
    }

    public void playAll() {
        if (currentPlaylist != null) currentPlaylist.playAll();
        else System.out.println("Select a playlist first!");
    }

    public void remove(String title) {
        if (currentPlaylist != null) currentPlaylist.remove(title);
        else System.out.println("Select a playlist first!");
    }

    /**
     * Removes the first song in the playlist.
     */
    public void removeFirst() {
        if (currentPlaylist != null) 
            currentPlaylist.removeFirst();
        else 
            System.out.println("Select a playlist first!");
    }

    /**
     * Removes the last song in the playlist.
     */
    public void removeLast() {
        if (currentPlaylist != null) 
            currentPlaylist.removeLast();
        else 
            System.out.println("Select a playlist first!");
    }

    // =========================================================
    // USER FEATURES
    // =========================================================

    /**
     * Likes a song for the active user.
     *
     * @param title song title
     */
    public void likeSong(String title) {

        if (activeUser == null) {
            System.out.println("No active user!");
            return;
        }

        Song s = search(title);

        if (s != null) {
            users.likeSong(activeUser, title);
            System.out.println("Liked by " + activeUser);
        } else {
            System.out.println("Song not found!");
        }
    }

    public Set<String> getLikedSongs(){
        if (activeUser == null) return new HashSet<>();

        Preferences p = users.getUser(activeUser);
        if (p == null) return new HashSet<>();

        return p.getLikedSongs();
    }

/**
 * Generates song recommendations for the active user.
 * 
 * This method:
 * - Retrieves liked songs from user preferences
 * - Searches each song in the BST
 * - Uses Graph traversal to find related songs
 * 
 * Recommendation logic is based on song similarity relationships.
 */
public void recommendForActiveUser() {
        if (activeUser == null) {
            System.out.println("No active user!");
            return;
        }

        Preferences p = users.getUser(activeUser);

        if (p == null || p.getLikedSongs().isEmpty()) {
            System.out.println("No liked songs yet!");
            return;
        }

        System.out.println("\nRecommendations for " + activeUser + ":");

        for (String title : p.getLikedSongs()) {

            Song s = search(title);

            if (s != null) {
                // Graph traversal used to find related songs (recommendation engine)
                graph.recommend(s);
            }
        }
    }
/**
 * Retrieves recommended songs based on a given song.
 * 
 * @param song the base song
 * @return list of related/recommended songs
 */
    public List<Song> getRecommendations(Song song) {
    return graph.getNeighbors(song);
}

/**
 * Returns all songs in the catalogue.
 * 
 * Songs are retrieved using inorder traversal of the BST,
 * ensuring sorted order.
 * 
 * @return list of all songs
 */
public List<Song> getAllSongs() {
    List<Song> list = new ArrayList<>();
    collectSongs(bst.root, list);
    return list;
}

/**
 * Performs an inorder traversal of the Binary Search Tree (BST)
 * to collect songs in sorted order.
 * 
 * Inorder traversal ensures songs are retriieved alphabetically
 * (or based on BST ordering logic).
 * 
 * @param node current BST node being visited
 * @param list list used to store collected songs
 */

private void collectSongs(BSTNode node, List<Song> list) {
    if (node == null) return;

    collectSongs(node.left, list);
    list.add(node.song);
    collectSongs(node.right, list);
}

public List<Song> getPlaylistSongs() {

    if (currentPlaylist == null)
        return new ArrayList<>();

    return currentPlaylist.getSongs();
}

/**
 * Retrieves songs from a specific playlist.
 * 
 * @param playlistName name of the playlist.
 * @return list of songs in the playlist (empty if not found)
 */
public List<Song> getPlaylistSongs(String playlistName) {
    Playlist p = playlists.get(playlistName);

    if (p == null)
        return new ArrayList<>();

    return p.getSongs();
}

/**
 * Returns the currently selected playlist.
 * 
 * @return current Playlist or null if none selected
 */
public Playlist getCurrentPlaylist() {
    return currentPlaylist;
}
}