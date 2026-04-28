import java.util.*;

/**
 * Playlist implemented using a Circular Doubly Linked List.
 *
 * This data structure allows:
 * - Efficient traversal in both directions (next/previous)
 * - Seamless looping (last song connects to first)
 * - Constant-time insertion and removal (O(1)) at known positions
 *
 * Features:
 * - Add songs (avoiding duplicates)
 * - Remove songs (by title, first, last)
 * - Navigate songs (next/previous)
 * - Shuffle playlist randomly
 *
 * This structure is ideal for music playback systems where continuous looping is required.
 */

// This class manages playlist behavior using a circular doubly linked list,
// enabling continuous playback and efficient navigation (next/previous).

public class Playlist {

    private SongNode head, tail, current;
    private String name;

    /**
     * Constructor to create a playlist with a given name.
     */
    public Playlist(String name) {
        this.name = name;
    }

    /**
     * Returns playlist name.
     */
    public String getName() {
        return name;
    }

    // ================= ADD SONG =================

    /**
     * Adds a song to the end of the playlist.
     */
    public boolean add(Song song) {

        // Time Complexity: O(n)
        // Must traverse playlist to check for duplicate song titles
        if (head != null) {
            SongNode temp = head;

            do {
                if (temp.song.getTitle().equalsIgnoreCase(song.getTitle())) {
                    return false; //  duplicate
                }
                temp = temp.next;
            } while (temp != head);
        }

        SongNode node = new SongNode(song);

        // Case 1: Empty playlist
        if (head == null) {
            head = tail = current = node;
            node.next = node.prev = node;
            return true;
        }

        // Case 2: Insert at end

        // Maintain circular structure by connecting new node between tail and head
        node.next = head;
        node.prev = tail;
        tail.next = node;
        head.prev = node;
        tail = node;

        return true; //  song successfully added
    }


    // ================= PLAY ALL =================

    /**
     * Displays all songs in the playlist.
     */
    public void playAll() {

        if (head == null) {
            System.out.println("Playlist empty");
            return;
        }

        SongNode temp = head;

        do {
            System.out.println(temp.song.getTitle() + " - " + temp.song.getArtist());
            temp = temp.next;
        } while (temp != head);
    }

    // ================= NEXT =================

    /**
     * Plays the next song in the playlist.
     */
    public void playNext() {

        if (head == null) {
            System.out.println("Playlist empty");
            return;
        }

        // Move pointer forward; if no current song, start from head
        if (current == null){
            current = head;
        } else {
            current = current.next;
        }

        showCurrent();
    }

    // ================= PREVIOUS =================

    /**
     * Plays the previous song in the playlist.
     */
    public void playPrevious() {

        if (head == null) {
            System.out.println("Playlist empty");
            return;
        }

        if (current == null){
            current = tail;
        } else {
            current = current.prev;
        }

        showCurrent();
    }

    // ================= CURRENT SONG =================

    /**
     * Displays the currently playing song.
     */
    private void showCurrent() {
        System.out.println("Now Playing: " +
                current.song.getTitle() + " - " +
                current.song.getArtist());
    }

    // ================= REMOVE =================

    /**
     * Removes a song by title from the playlist.
     */
    public void remove(String title) {

        // Time Complexity: O(n)
        // Traverses the circular list to find the target song

        if (head == null) {
            System.out.println("Playlist empty");
            return;
        }

        SongNode temp = head;

        do {
            if (temp.song.getTitle().equalsIgnoreCase(title)) {

                // Case: Only one node
                if (head == tail) {
                    head = tail = current = null;
                    return;
                }

                // Update head/tail if needed
                if (temp == head) head = head.next;
                if (temp == tail) tail = tail.prev;

                // Remove node
                // Re-link neighboring nodes to remove the target node from the list
                temp.prev.next = temp.next;
                temp.next.prev = temp.prev;

                // Fix current pointer
                if (current == temp)
                    current = head;

                return;
            }

            temp = temp.next;

        } while (temp != head);

        System.out.println("Song not found!");
    }

    /**
     * Removes the first song.
     */
    public void removeFirst() {
        if (head != null)
            remove(head.song.getTitle());
    }

    /**
     * Removes the last song.
     */
    public void removeLast() {
        if (tail != null)
            remove(tail.song.getTitle());
    }

    // ================= SHUFFLE =================

    /**
     * Shuffles the playlist randomly.
     */
    public void shuffle() {

        // Time Complexity: O(n)
        // Steps:
        // 1. Traverse list → O(n)
        // 2. Shuffle array → O(n)
        // 3. Reconnect nodes → O(n)

        if (head == null || head.next == head) {
            System.out.println("Not enough songs to shuffle");
            return;
        }

        ArrayList<SongNode> list = new ArrayList<>();

        SongNode temp = head;

        // Store nodes in list
        do {
            list.add(temp);
            temp = temp.next;
        } while (temp != head);

        // Shuffle list
        Collections.shuffle(list);

        // Reconnect nodes
        for (int i = 0; i < list.size(); i++) {

            SongNode node = list.get(i);

            node.next = list.get((i + 1) % list.size());
            node.prev = list.get((i - 1 + list.size()) % list.size());
        }

        head = list.get(0);
        tail = list.get(list.size() - 1);
        current = head;

        System.out.println("Playlist shuffled!");
    }
    /**
     * Retrieves all songs in the playlist.
     * 
     * Traverses the circular linked list starting from head
     * and collects each song into a list.
     * 
     * @return list of songs in the playlist
     */

    public List<Song> getSongs() {

        // Time Complexity: O(n)
        // Iterates through all nodes to collect songs
        List<Song> list = new ArrayList<>();

        if (head == null) {
            return list;
        }
        SongNode temp = head;

        do {
            list.add(temp.song);
            temp = temp.next;
        } while (temp != head);

        return list;
    }
}