import java.util.HashMap;

/**
 * Manages all users in the music streaming system.
 * 
 * This class stores user preferences using a HashMap,
 * where each user is identified by a unique user ID.
 * 
 * HashMap is used to provide fast access (O(1)) for:
 * - Adding users
 * - Retrieving user data
 * - Updating preferences
 */
public class Msystem {

    /**
     * Stores mapping from user ID to Preferences.
     * Each user has an associated Preferences object.
     */
    private HashMap<String, Preferences> users = new HashMap<>();

    /**
     * Adds a new user to the system if they do not already exist.
     * 
     * If the user ID is already present, no changes are made.
     * 
     * @param id unique identifier of the user
     */
    public void addUser(String id) {
        users.putIfAbsent(id, new Preferences());
    }

    /**
     * Retrieves a user's preferences.
     * 
     * @param id user ID
     * @return Preferences object if user exists, otherwise null
     */
    public Preferences getUser(String id) {
        return users.get(id);
    }

    /**
     * Adds a song to the user's list of liked songs.
     * 
     * If user does not exist, a new user is automatically created.
     *
     * @param userId the user ID
     * @param song the song title to be liked
     */
    public void likeSong(String userId, String song) {

        // Check if user exists; if not, create a new user
        if (!users.containsKey(userId)) {
            addUser(userId);
        }

        // Retrieve user's preferences and add the liked song
        users.get(userId).likeSong(song);
    }
}
