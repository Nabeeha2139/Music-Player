import java.util.HashSet;
import java.util.Set;

/**
 * The Preferences class manages user-specific preferences in the music system.
 *
 * Currently, it stores the list of liked songs for a user.
 *
 * Design Choice:
 * - A HashSet is used to store liked songs to ensure:
 *   • No duplicate songs are stored
 *   • Fast insertion and lookup operations (average O(1))
 *
 * This class can be extended in the future to include:
 * - Recently played songs
 * - Favorite artists
 * - Listening history
 */

// This class integrates with the user management system to store and retrieve user-specific preferences.
public class Preferences {
    /**
     * Stores unique liked song titles.
     * 
     * HashSet ensures:
     * - No duplicate entries
     * - Constant-time performance for add and search operations
     */

    private Set<String> likedSongs = new HashSet<>();

    /**
     * Adds a song to the liked songs collection.
     * 
     * If the song already exists, it will not be duplicated
     * due to the properties of HashSet.
     * 
     * @param songTitle the title of the song to be liked
     */
    public void likeSong(String songTitle) {
        // Time Complexity: O(1) average
        // HashSet automatically prevents duplicates
        likedSongs.add(songTitle);
    }

    /**
     * Retrieves all liked songs for the user.
     * 
     * @return a Set containing unique liked song titles
     */
    public Set<String> getLikedSongs() {
        // Returns the internal set; external modification should be avoided to maintain data integrity
        return likedSongs;
    }
}