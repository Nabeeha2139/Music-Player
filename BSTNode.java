/**
 * Represents a node in the Binary Search Tree (BST).
 * 
 * Each node stores a Song object and references to its left and right child nodes.
 * The BSt is used for efficient searching of songs based on a chosen key
 * (e.g., title or artist).
 * 
 * In a BST:
 * - Left subtress contains smaller elements 
 * - Right subtress contains larger elements
 * 
 * This structure allows efficient search, insert, and traversal operations.
 */
class BSTNode {

    // BSTNode is used internally by SongBST for efficient song storage and retrieval

    /** The song stores in this node */
    Song song;

    /** Reference to the left child node (contains smaller values) */
    BSTNode left;

    /** Reference to the right child node (contains larger values) */
    BSTNode right;

    /**
     * Constructor to create a new BST node.
     * 
     * Initializes the node with a given Song and sets
     * both child references to null (leaf node).
     * 
     * @param song the song stored in this node
     */
    public BSTNode(Song song) {
        this.song = song;   // store the song
        this.left = null;   // no left child initially
        this.right = null;  // no right child initially
    }
}