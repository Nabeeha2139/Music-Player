/**
 * Binary Search Tree (BST) implementation for storing Song objects.
 *
 * Songs are organized alphabetically based on their titles,
 * enabling efficient search and retrieval operations.
 *
 * Data Structure Justification:
 * - BST allows average O(log n) time for insertion and search.
 * - Maintains songs in sorted order without needing additional sorting.
 * - Inorder traversal retrieves songs in alphabetical order.
 *
 * This structure is used in:
 * - Song searching (fast lookup)
 * - Displaying sorted song lists
 */
public class SongBST {
    /**
     * Root node of the BST.
     */
    BSTNode root;

    /**
     * Inserts a song into the BST based on its title.
     * 
     * Duplicate titles are ignored to maintain uniqueness.
     * 
     * Time Complexity:
     * - Average: O(log n)
     * - Worst case: O(n) (unbalanced tree)
     * 
     * @param root current node in recursion
     * @param song song to insert
     * @return updated root node
     */
    public BSTNode insert(BSTNode root, Song song) {

        // Base case: found correct position -> create new node
        if (root == null)
            return new BSTNode(song);

        // Compare titles alphabetically (case-insensitive)
        if (song.getTitle().compareToIgnoreCase(root.song.getTitle()) < 0)
            // Insert into left subtree
            root.left = insert(root.left, song);

        else if (song.getTitle().compareToIgnoreCase(root.song.getTitle()) > 0)
            // Insert into right subtree
            root.right = insert(root.right, song);

        return root; // return updated tree
    }

    /**
     * Searches for a song by its title.
     * 
     * Time Complexity:
     * - Average: O(log n)
     * - Worst case: O(n)
     * 
     * @param root current node in recursion
     * @param title title to search for
     * @return Song if found, otherwise null
     */
    public Song search(BSTNode root, String title) {

        // Base case: not found
        if (root == null){
            return null;
        }

        // Compare search title with current node
        int cmp = title.compareToIgnoreCase(root.song.getTitle());

        if (cmp == 0){
            // Match found
            return root.song;
        }

        if (cmp < 0){
            // Search in left subtree
            return search(root.left, title);
        }
        // Search in right subtree
        return search(root.right, title);
    }

    /**
     * Performs inorder traversal of the BST.
     * 
     * This traversal visits nodes in ascending (alphabetical) order.
     * 
     * Time Complexity: O(n)
     * 
     * @param root current node
     */
    public void inorder(BSTNode root) {

        // Base case: empty subtree
        if (root == null){
            return;
        }

        // Visit left subtree
        inorder(root.left);

        // Process current node
        System.out.println(root.song.getTitle() + " - " + root.song.getArtist());
        
        // Visit right subtree
        inorder(root.right);
    }
}