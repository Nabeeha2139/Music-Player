/**
  * Represents a Song entity in the music system.
  *
  * Each song is defined by:
  * - title (primary identifier)
  * - artist (metadata)
  *
  * Design Decisions:
  * - Equality is based on song title (case-insensitive) to avoid duplicates
  *   in collections such as HashSet or HashMap.
  * - Fields are immutable (no setters) to maintain data integrity once created.
  *
  * This class is used across:
  * - BST (for searching and sorting songs)
  * - Graph (for recommendations)
  * - Playlists and user preferences
  */
public class Song {
    /**
     * Title of the song (used as unique identifier).
     */
    private final String title;

    /**
     * Artist name of the song.
     */
    private final String artist;

    /**
     * Constructs a Song object with a title and artist.
     * 
     * Input values are trimmed to remove leading/trailing spaces
     * for consistency and reliable comparisons.
     * 
     * @param title  the title of the song
     * @param artist the artist of the song
     */
    public Song(String title, String artist) {
        // Normalize input to avoid issues in comparisons and storage
        this.title = title.trim();   
        this.artist = artist.trim();
    }

    /**
     * Returns the title of the song.
     * 
     * @return song title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the artist of the song.
     * 
     * @return artist name
     */
    public String getArtist() {
        return artist;
    }

    /**
     * Compares this Song with another object for equality.
     * 
     * Two Song objects are considered equal if their titles match
     * (case-insensitive comparison).
     * 
     * This ensures: 
     * - No duplicate songs in sets or maps
     * - Consistent behavior across data structures
     * 
     * @param o the object to compare
     * @return true if both songs have the same title, otherwise false
     */
    @Override
    public boolean equals(Object o) {
        // Check reference equality (fast path)
        if (this == o) return true;

        // Ensure object is of type Song
        if (!(o instanceof Song)) return false;

        Song s = (Song) o;

        // Compare titles ignoring case 
        return title.equalsIgnoreCase(s.title);
    }

    /**
     * Generates hash code for the song.
     * 
     * Must be consistent with equals():
     * - Since equals() uses title (case-insensitive),
     * hashCode() also uses lowercase title.
     * 
     * Time Complexity: O(1)
     * 
     * @return hash code of the song
     */
    @Override
    public int hashCode() {

        // Convert to lowercase to match case-insensitive equality logic
        return title.toLowerCase().hashCode();
    }

    /**
     * Returns a readable string representation of the song.
     * 
     * Useful for debugging and displaying songs in UI/logs.
     * 
     * @return formatted string "Title - Artist"
     */
    @Override
    public String toString() {
        return title + " - " + artist;
    }
}

