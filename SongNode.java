/**
 * SongNode represents a node in a Circular Doubly Linked List
 * used to implement the Playlist.
 *
 * Each node stores:
 * - A Song object (data)
 * - A reference to the next node
 * - A reference to the previous node
 *
 * Data Structure Role:
 * - Enables bidirectional traversal (next and previous)
 * - Supports efficient insertion and deletion operations
 * - Forms a circular structure where the last node links back to the first
 *
 * This node is used internally by the Playlist class.
 */

// Internal node structure for playlist management 
class SongNode {

    /**
     * The Song stored in this node.
     */
    Song song;   
    
    /**
     * Reference to the next node in the list.
     */
    SongNode next;

    /**
     * Reference to the previous node in the list.
     */
    SongNode prev;

    /**
     * Constructs a SongNode with the given song.
     * 
     * Time Complexity: O(1)
     * 
     * @param song the Song object to store in the node
     */
    public SongNode(Song song) {
        // Store reference to Song object (assumes non-null input)
        this.song = song;

        // Initially no links; they are set when inserted into the list
        this.next = null;
        this.prev = null;
    }

    /**
     * Retrieves the song stored in this node.
     * 
     * @return the Song object contained in this node
     */
    public Song getSong() {
        return song;
    }
}