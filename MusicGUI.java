import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * MusicGUI represents the graphical user interface (GUI)
 * of the Music Streaming Platform.
 *
 * Responsibilities:
 * - Displays songs, playlists, and recommendations
 * - Handles user interactions (clicks, input, navigation)
 * - Communicates with MusicApp (backend logic)
 *
 * Design:
 * - Uses CardLayout for screen navigation
 * - Uses custom components like SongCard and RoundedTextField
 * - Maintains playback state (queue, index, play/pause)
 *
 * Acts as the presentation layer between user and system.
 */

// This class acts as the bridge between:
// - User Interface (Swing components)
// - Backend logic (MusicApp)
// - Data structures (BST, Graph, HashMap)

public class MusicGUI extends JFrame {

    // --- COLOR PALETTE (From Pitch Deck) ---
    private final Color MAROON = new Color(74, 4, 4);
    private final Color OFF_WHITE = new Color(245, 245, 245);
    

    private MusicApp app = new MusicApp();
    private CardLayout cardLayout = new CardLayout();
    private JPanel contentPanel = new JPanel(cardLayout);

    // Containers for dynamic refreshing
    private JPanel catalogueList;
    private JPanel playlistList;
    private JPanel singlePlaylistPanel;
    private JPanel recList;
    private JTextField searchField;
    private JPanel nowPlayingBar;
    private JLabel nowPlayingLabel;
    private boolean isPlaying = false;

/**
 * Maintains the current playback queue.
 */
    private List<Song> currentQueue = new java.util.ArrayList<>();
    private int currentIndex = -1;

    private JButton playBtn;
    private JButton nextBtn;

/**
 * Stores the currently selected playlist name.
 */
    private String selectedPlaylist = null;

    public MusicGUI() {
        setTitle("Music Streaming Platform");
        setSize(400, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(MAROON);

        // Data Init
        app.loadCatalogueFromFile("MusicStreamingApp/songs.txt");
        app.loadRelationshipsFromFile("MusicStreamingApp/relations.txt");

        // Initial Login
        showLoginDialog();

        setupUI();
        refreshAll();
    }

    private void showLoginDialog() {
        UIManager.put("OptionPane.background", MAROON);
        UIManager.put("Panel.background", MAROON);

        UIManager.put("OptionPane.messageForeground", Color.WHITE);

        UIManager.put("TextField.background", Color.BLACK);
        UIManager.put("TextField.foreground", Color.WHITE);
        UIManager.put("TextField.caretForeground", Color.WHITE);

        UIManager.put("Button.background", OFF_WHITE);
        UIManager.put("Button.foreground", MAROON);

        UIManager.put("Button.font", new Font("Segoe UI Symbol", Font.BOLD, 12));
        UIManager.put("Label.font", new Font("Segoe UI Symbol", Font.BOLD, 13));
        String name = JOptionPane.showInputDialog(this, "Enter Username:", "Login", JOptionPane.PLAIN_MESSAGE);

        if (name == null || name.trim().isEmpty())
            name = "Guest";
        app.createUser(name);
    }
/**
 * Initializes the main UI layout.
 *
 * Sets up:
 * - Content screens (Home, Playlists, Recommendations)
 * - Bottom navigation bar
 * - Now playing bar
 */
    private void setupUI() {
        setLayout(new BorderLayout());

        // 2. Main Content Screens
        contentPanel.setOpaque(false);
        contentPanel.add(createHomeScreen(), "HOME");
        contentPanel.add(createScrollScreen(recList = createContainer()), "REC");
        contentPanel.add(createScrollScreen(playlistList = createContainer()), "PLAYLISTS");
        contentPanel.add(createScrollScreen(singlePlaylistPanel = createContainer()), "PLAYLIST_VIEW");

        add(contentPanel, BorderLayout.CENTER);
        JPanel bottomContainer = new JPanel();
        bottomContainer.setLayout(new BorderLayout());

        bottomContainer.add(nowPlayingBar = createNowPlayingBar(), BorderLayout.NORTH);
        bottomContainer.add(createBottomNav(), BorderLayout.SOUTH);

        add(bottomContainer, BorderLayout.SOUTH);
    }
/**
 * Creates the header section containing the search bar.
 *
 * @return JPanel representing the header UI
 */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(MAROON);
        header.setBorder(new EmptyBorder(25, 20, 15, 20));

        searchField = new RoundedTextField("");
        JButton go = createStyledButton("→", Color.BLACK, Color.WHITE);
        go.addActionListener(e -> performSearch());

        header.add(searchField, BorderLayout.CENTER);
        header.add(go, BorderLayout.EAST);
        return header;
    }

    private JPanel createHomeScreen() {
        JPanel home = new JPanel(new BorderLayout());
        home.setBackground(MAROON);

        home.add(createHeader(), BorderLayout.NORTH);

        catalogueList = createContainer();
        home.add(createScrollScreen(catalogueList), BorderLayout.CENTER);

        return home;

    }
/**
 * Wraps a panel inside a scrollable container.
 *
 * @param panel content panel
 * @return JScrollPane containing the panel
 */
    private JScrollPane createScrollScreen(JPanel panel) {
        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        return sp;
    }
/**
 * Creates a vertically aligned container panel.
 *
 * Used for dynamic content such as lists of songs or playlists.
 *
 * @return JPanel container
 */
    private JPanel createContainer() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(MAROON);
        p.setBorder(new EmptyBorder(10, 20, 10, 20));
        return p;
    }

    // ================= DATA LOADING =================
/**
 * Refreshes all major UI sections.
 *
 * Ensures that:
 * - Catalogue is updated
 * - Playlists are reloaded
 * - Recommendations are refreshed
 */    
    private void refreshAll() {
        loadHome();
        loadPlaylists();
        loadRecs();
    }

/**
 * Loads all songs into the home catalogue view.
 *
 * Each song is displayed using a SongCard component.
 */
    private void loadHome() {
        catalogueList.removeAll();
        currentQueue = app.getAllSongs();
        for (Song s : currentQueue) {
            catalogueList.add(new SongCard(s, true, true));
            catalogueList.add(Box.createVerticalStrut(10));
        }
        repaintAndValidate(catalogueList);
    }
/**
 * Loads and displays all playlists.
 *
 * Allows:
 * - Creating playlists
 * - Selecting playlists
 * - Deleting playlists
 * - Viewing songs inside playlists
 */
    
    private void loadPlaylists() {
        playlistList.removeAll();
        playlistList.setOpaque(false);

        // Header for Playlists
        JLabel title = new JLabel("MY PLAYLISTS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT); 
        playlistList.add(Box.createVerticalStrut(15));
        playlistList.add(title);
        playlistList.add(Box.createVerticalStrut(20));

        // Top Controls (Create & View)
        JPanel topControls = new JPanel(new GridLayout(1, 2, 12, 0));
        topControls.setOpaque(false);
        topControls.setMaximumSize(new Dimension(360, 45));
        
        JButton createBtn = createStyledButton("+ CREATE", new Color(30, 0, 0), Color.WHITE);
        JButton viewBtn = createStyledButton("VIEW PLAYLIST", new Color(30, 0, 0), Color.WHITE);

        // CREATE action
        createBtn.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(this, "Playlist Name:");
            if (n != null && !n.trim().isEmpty()) {
                app.createPlaylist(n);
                this.selectedPlaylist = n; 
                loadPlaylists();
            }
        });

        // VIEW action
        viewBtn.addActionListener(e -> {
            if (this.selectedPlaylist != null) {
                openPlaylist(this.selectedPlaylist);
            } else {
                JOptionPane.showMessageDialog(this, "Select a playlist first!");
            }
        });

        topControls.add(createBtn);
        topControls.add(viewBtn);
        topControls.setAlignmentX(Component.CENTER_ALIGNMENT);
        playlistList.add(topControls);
        playlistList.add(Box.createVerticalStrut(25));

        // Playlists
        List<Playlist> allPlaylists = app.getAllPlaylists();
        for (Playlist p : allPlaylists) {
            final String currentName = p.getName();
            final boolean isSelected = currentName.equals(this.selectedPlaylist);

            JPanel row = new JPanel(new BorderLayout(10, 0)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    if (isSelected) {
                        g2.setColor(new Color(253, 225, 225)); 
                    } else {
                        g2.setColor(Color.WHITE);
                    }
                    
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(360, 60)); 
            row.setBorder(new EmptyBorder(5, 15, 5, 10));
            row.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel plName = new JLabel(currentName.toUpperCase());
            plName.setFont(new Font("Segoe UI", Font.BOLD, 14));
            plName.setForeground(Color.BLACK);

            JButton deleteBtn = new JButton("×");
            deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
            deleteBtn.setForeground(MAROON); 
            deleteBtn.setContentAreaFilled(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.setFocusPainted(false);
            
            deleteBtn.addActionListener(e -> {
                app.deletePlaylist(currentName);
                if (currentName.equals(this.selectedPlaylist)) this.selectedPlaylist = null;
                loadPlaylists();
            });

            row.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mousePressed(java.awt.event.MouseEvent evt) {
                    selectedPlaylist = currentName; 
                    loadPlaylists(); 
                }
            });

            row.add(plName, BorderLayout.CENTER);
            row.add(deleteBtn, BorderLayout.EAST);
            
            row.setAlignmentX(Component.CENTER_ALIGNMENT);
            playlistList.add(row);
            playlistList.add(Box.createVerticalStrut(12));
        }

        playlistList.revalidate();
        playlistList.repaint();
    }

/**
 * Opens a specific playlist view.
 *
 * Displays:
 * - Playlist title
 * - Songs inside playlist
 * - Controls (Play, Shuffle, Remove First/Last)
 *
 * @param playlistName name of the playlist to open
 */    
    private void openPlaylist(String playlistName) {
        singlePlaylistPanel.removeAll();
        List<Song> songs = app.getPlaylistSongs(playlistName);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(5, 15, 5, 15));

        JButton backBtn = new JButton("←");
        backBtn.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        backBtn.setForeground(Color.WHITE);
        backBtn.setBackground(MAROON);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "PLAYLISTS");
        });

        JLabel title = new JLabel(playlistName.toUpperCase());
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(backBtn);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        center.setOpaque(false);
        center.add(title);

        topBar.add(left, BorderLayout.WEST);
        topBar.add(center, BorderLayout.CENTER);

        JPanel headerSection = new JPanel();
        headerSection.setLayout(new BoxLayout(headerSection, BoxLayout.Y_AXIS));
        headerSection.setOpaque(false);

        headerSection.add(topBar);
        headerSection.add(Box.createVerticalStrut(10));

        JButton playBtnLocal = createStyledButton("▶ Play", new Color(30, 0, 0), Color.WHITE);
        JButton shuffleBtnLocal = createStyledButton("⟳ Shuffle", new Color(30, 0, 0), Color.WHITE);
        Font iconFont = new Font("Segoe UI Symbol", Font.BOLD, 12);

        playBtnLocal.setFont(iconFont);
        shuffleBtnLocal.setFont(iconFont);

        JPanel controlsWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        controlsWrapper.setOpaque(false);

        JButton removeFirstBtn = createStyledButton("Remove First", new Color(30, 0, 0), Color.WHITE);
        JButton removeLastBtn  = createStyledButton("Remove Last", new Color(30, 0, 0), Color.WHITE);

        controlsWrapper.add(playBtnLocal);
        controlsWrapper.add(shuffleBtnLocal);
        controlsWrapper.add(removeFirstBtn);
        controlsWrapper.add(removeLastBtn);

        removeFirstBtn.addActionListener(e -> {
            if (app.getCurrentPlaylist() == null){
                JOptionPane.showMessageDialog(this, "Select a playlist first!");
                return;
            }

            app.removeFirst();
            openPlaylist(app.getCurrentPlaylist().getName());
        });

        removeLastBtn.addActionListener(e -> {
            if (app.getCurrentPlaylist() == null){
                JOptionPane.showMessageDialog(this, "Select a playlist first!");
                return;
            }

            app.removeLast();
            openPlaylist(app.getCurrentPlaylist().getName());
        });

        headerSection.add(controlsWrapper);
        headerSection.add(Box.createVerticalStrut(10));

        // separator
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(120,120,120));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        headerSection.add(sep);
        headerSection.add(Box.createVerticalStrut(10));

        singlePlaylistPanel.add(headerSection);
        singlePlaylistPanel.add(Box.createVerticalStrut(10));
        
        // Maintain currentQueue to synchronize playback controls with selected playlist
        currentQueue = new java.util.ArrayList<>(songs);

        playBtnLocal.addActionListener(e -> {
            if (currentQueue.isEmpty())
                return;

           currentQueue = new java.util.ArrayList<>(songs);
           currentIndex = 0;
            
            Song s = currentQueue.get(0);
            nowPlayingLabel.setText(s.getTitle() + " - " + s.getArtist());
            isPlaying = true;
            playBtn.setText("⏸");
        });

        shuffleBtnLocal.addActionListener(e -> {
            if (currentQueue.isEmpty())
                return;

            // Randomize playlist order for shuffle functionality
            java.util.Collections.shuffle(currentQueue);
    
            currentIndex = 0;
            Song s = currentQueue.get(0);
            
            nowPlayingLabel.setText(s.getTitle() + " - " + s.getArtist() + " (Shuffled)");
            isPlaying = true;
            playBtn.setText("⏸");
        });

        JPanel songsWrapper = new JPanel();
        songsWrapper.setLayout(new BoxLayout(songsWrapper, BoxLayout.Y_AXIS));
        songsWrapper.setOpaque(false);
        songsWrapper.setBorder(new EmptyBorder(10, 10, 20, 10)); // side spacing

        for (Song s : songs) {

            SongCard card = new SongCard(s, false, false);

            card.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                   
                    // Copy playlist songs into queue to manage playback independently
                    currentQueue = new java.util.ArrayList<>(songs);

                    // Set current index to the clicked song for the playback
                    currentIndex = currentQueue.indexOf(s);

                    nowPlayingLabel.setText(
                            s.getTitle() + " - " + s.getArtist());

                    isPlaying = true;
                    playBtn.setText("⏸");
                }
            });

            songsWrapper.add(card);
            songsWrapper.add(Box.createVerticalStrut(10));
        }

        singlePlaylistPanel.add(songsWrapper);

        repaintAndValidate(singlePlaylistPanel);

        cardLayout.show(contentPanel, "PLAYLIST_VIEW");
    }

/**
 * Loads liked songs and generates recommendations.
 *
 * Recommendations are based on graph relationships
 * between songs using the backend system.
 */
    private void loadRecs() {
    recList.removeAll();
   
    recList.setOpaque(false);
    recList.setBorder(new EmptyBorder(10, 20, 30, 20)); // Padding on sides and bottom

    // =========================
    // LIKED SONGS SECTION
    // =========================
    recList.add(createSectionTitle("LIKED SONGS ❤️"));
    recList.add(Box.createVerticalStrut(15));

    Set<String> liked = app.getLikedSongs();

    // In your MusicApp, we get recs based on liked songs
    // Here we just pull a generic list for display
    if (liked.isEmpty()) {
        
        JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        emptyPanel.setOpaque(false);
        
        JLabel empty = new JLabel(" No Liked Songs Yet!");
        empty.setForeground(new Color(255, 255, 255, 180)); 
        empty.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        
        emptyPanel.add(empty);
        recList.add(emptyPanel);
    } else {
        for (String songTitle : liked) {
            Song s = app.search(songTitle);
            if (s != null) {
                recList.add(new SongCard(s, false, true)); 
                recList.add(Box.createVerticalStrut(10));
            }
        }
    }
    
    
    recList.add(Box.createVerticalStrut(30));
    JSeparator sep = new JSeparator();
    sep.setForeground(new Color(255, 255, 255, 50));
    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
    recList.add(sep);
    recList.add(Box.createVerticalStrut(25));

    // =========================
    // RECOMMENDATIONS SECTION
    // =========================
    recList.add(createSectionTitle("RECOMMENDED SONGS 🎯"));
    recList.add(Box.createVerticalStrut(15));

    Set<Song> recommendedSet = new HashSet<>();

    // Time Complexity: O(n * k)
    // n = number of liked songs, k = average recommendations per song
    for (String songTitle : liked) {
        Song base = app.search(songTitle);
        if (base != null) {
            List<Song> recs = app.getRecommendations(base);
            recommendedSet.addAll(recs);
        }
    }

    // Avoid recommending songs the user already likes
    recommendedSet.removeIf(s -> liked.contains(s.getTitle()));

    if (recommendedSet.isEmpty()) {
        JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        emptyPanel.setOpaque(false);
        
        JLabel empty = new JLabel("No Recommendations Yet!");
        empty.setForeground(new Color(255, 255, 255, 180));
        empty.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        
        emptyPanel.add(empty);
        recList.add(emptyPanel);
    } 
    else {
    // Time Complexity is O(n) where n is the number of songs displayed
        for (Song r : recommendedSet) {
            // White Card with Black "+" button
            recList.add(new SongCard(r, true, false)); 
            recList.add(Box.createVerticalStrut(10));
        }
    }

    repaintAndValidate(recList);
}

/**
 * Searches for a song in the catalogue.
 *
 * Displays:
 * - Matching result if found
 * - Error message if no result found
 */
    private void performSearch() {
        String query = searchField.getText();
        Song result = app.search(query);
        catalogueList.removeAll();
        
        if (result != null) {
            catalogueList.add(new SongCard(result, true, true));
        } else {
            JLabel err = new JLabel("No Results Found");
            err.setForeground(Color.WHITE);
            err.setAlignmentX(Component.CENTER_ALIGNMENT);
            catalogueList.add(err);
        }

        catalogueList.add(Box.createVerticalStrut(20));

        JButton back = createStyledButton("VIEW ALL", new Color(30, 0, 0), Color.WHITE);
        back.setAlignmentX(Component.CENTER_ALIGNMENT); 
        back.addActionListener(e -> {
            searchField.setText("");
            loadHome();
        });
        
        catalogueList.add(back);
        catalogueList.add(Box.createVerticalGlue()); 
        repaintAndValidate(catalogueList);
    }

/**
 * Revalidates and repaints a panel after UI updates.
 *
 * @param p panel to refresh
 */
    private void repaintAndValidate(JPanel p) {
        p.revalidate();
        p.repaint();
    }

    // ================= CUSTOM COMPONENTS =================
/**
 * SongCard represents a reusable UI component for displaying a song.
 *
 * It encapsulates:
 * - Song metadata (title, artist)
 * - Context-based actions (add, like, remove)
 * - Click-to-play interaction
 *
 * This component improves modularity and reusability in the GUI layer.
 */
    class SongCard extends JPanel {
        public SongCard(Song s, boolean canAdd, boolean showLike) {
            setLayout(new BorderLayout());
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
            setOpaque(false);
            setBorder(new EmptyBorder(10, 15, 10, 15));

            JLabel name = new JLabel(s.getTitle().toUpperCase() + " - " + s.getArtist().toUpperCase());
            name.setForeground(MAROON);
            name.setFont(new Font("Segoe UI", Font.BOLD, 13));

            FlowLayout layout = new FlowLayout(FlowLayout.RIGHT);
            layout.setHgap(10);

            JPanel btns = new JPanel(layout);
            btns.setOpaque(false);

            if (canAdd) {
                JButton add = new JButton("+");
                add.setFont(new Font("Dialog", Font.BOLD, 19));

                add.setBackground(Color.WHITE);
                add.setBorderPainted(false);
                add.setFocusPainted(false);
                add.setCursor(new Cursor(Cursor.HAND_CURSOR));
                add.setOpaque(true);

                add.addActionListener(e -> {
                    List<Playlist> playlists = app.getAllPlaylists();

                    if (playlists.isEmpty()) {
                        String playlistName = JOptionPane.showInputDialog(this, "No playlists found. Create one:");

                        if (playlistName != null && !playlistName.trim().isEmpty()) {
                            app.createPlaylist(playlistName);
                            app.selectPlaylist(playlistName);
                            boolean added = app.getCurrentPlaylist().add(s);
                            if (added) {
                                JOptionPane.showMessageDialog(
                                    this, "\u2714 Added to " + playlistName,"Success",
                                    JOptionPane.PLAIN_MESSAGE
                                );
                            } else {
                                JOptionPane.showMessageDialog(
                                    this, "\u2716 Already added to playlist",
                                    "Warning",
                                    JOptionPane.PLAIN_MESSAGE
                                );
                            }
                            loadPlaylists();

                        }

                    } else {
                        String[] options = playlists.stream().map(Playlist::getName).toArray(String[]::new);
                        String selected = (String) JOptionPane.showInputDialog(
                                this, "Select playlist:", "Add Song", JOptionPane.PLAIN_MESSAGE, null, options,
                                options[0]);

                        if (selected != null) {
                            app.selectPlaylist(selected);

                            boolean added = app.getCurrentPlaylist().add(s);

                            if (added) {
                                JOptionPane.showMessageDialog(
                                    this,
                                    "\u2714 Added successfully",
                                    "Success",
                                    JOptionPane.PLAIN_MESSAGE
                                );
                            } else {
                                JOptionPane.showMessageDialog(
                                    this,
                                    "\u2716 Already added to playlist",
                                    "Warning",
                                    JOptionPane.PLAIN_MESSAGE
                                );
                            }

                            loadPlaylists();
                        }
                    }
                });

                btns.add(add);
            }

            if (showLike) {
                JButton like = new JButton("♡");
                like.setFont(new Font("Dialog", Font.BOLD, 19));
                like.setForeground(MAROON);

                like.setBackground(Color.WHITE);
                like.setBorderPainted(false);
                like.setFocusPainted(false);
                like.setCursor(new Cursor(Cursor.HAND_CURSOR));
                like.setOpaque(true);

                like.addActionListener(e -> {
                    app.likeSong(s.getTitle());
                    like.setText("❤️");
                    MusicGUI.this.loadRecs();
                });

                btns.add(like);
            }

            if (!canAdd && !showLike) { // this means playlist view

                JButton remove = new JButton("❌");
                remove.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));

                remove.setBackground(Color.WHITE);
                remove.setBorderPainted(false);
                remove.setFocusPainted(false);
                remove.setCursor(new Cursor(Cursor.HAND_CURSOR));
                remove.setOpaque(true);

                remove.addActionListener(e -> {
                    app.remove(s.getTitle());
                    MusicGUI.this.openPlaylist(selectedPlaylist); // refresh
                });

                btns.add(remove);
            }
            add(name, BorderLayout.WEST);
            add(btns, BorderLayout.EAST);

            this.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {

                    // Find index of clicked song to sync playback position
                    currentIndex = currentQueue.indexOf(s);

                    if (currentIndex == -1) {
                        if (selectedPlaylist == null)
                            return;

                        currentQueue = app.getPlaylistSongs(selectedPlaylist);
                        currentIndex = currentQueue.indexOf(s);

                    }

                    nowPlayingLabel.setText(
                            s.getTitle() + " - " + s.getArtist());

                    isPlaying = true;
                    playBtn.setText("⏸");
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);

            super.paintComponent(g);

            g2.dispose();
        }
    }

    private JPanel createSectionTitle(String text) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        wrapper.add(label, BorderLayout.WEST); // forces LEFT alignment

        return wrapper;
    }
/**
 * Creates a styled button with custom colors and hover effects.
 *
 * @param text button label
 * @param bg background color
 * @param fg text color
 * @return styled JButton
 */
    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 20, 8, 20));
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Rounded look
        b.setContentAreaFilled(false);
        b.setOpaque(true);

        // Hover effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(bg.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(bg);
            }
        });

        return b;
    }
/**
 * Creates the now playing bar.
 *
 * Displays:
 * - Current song
 * - Playback controls (Play, Next, Previous)
 */
    private JPanel createNowPlayingBar() {
        JPanel bar = new JPanel();
        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.setBackground(Color.BLACK);
        bar.setPreferredSize(new Dimension(400, 60));

        nowPlayingLabel = new JLabel("No Song Playing");
        nowPlayingLabel.setForeground(Color.WHITE);
        nowPlayingLabel.setBorder(new EmptyBorder(10, 15, 10, 10));

        playBtn = new JButton("▶");
        nextBtn = new JButton("⏩");
        JButton prevBtn = new JButton("⏪");

        Font iconFont = new Font("Segoe UI Symbol", Font.PLAIN, 16);

        prevBtn.setFont(iconFont);
        playBtn.setFont(iconFont);
        nextBtn.setFont(iconFont);

        Dimension size = new Dimension(40, 30);
        for (JButton b : new JButton[] { prevBtn, playBtn, nextBtn }) {
            b.setFocusPainted(false);
            b.setBorder(null);
            b.setBackground(Color.BLACK);
            b.setForeground(Color.WHITE);
            b.setPreferredSize(size);
        }

        playBtn.addActionListener(e -> {
            if (currentIndex == -1)
                return;
            isPlaying = !isPlaying;
            if (isPlaying) {
                playBtn.setText("⏸");
            } else {
                playBtn.setText("▶");
            }
        });

        
        nextBtn.addActionListener(e -> {
            if (currentQueue.isEmpty())
                return;

            currentIndex++;

            if (currentIndex >= currentQueue.size()) {
                currentIndex = 0; // loop
            }

            Song nextSong = currentQueue.get(currentIndex);

            nowPlayingLabel.setText(
                    nextSong.getTitle() + " - " + nextSong.getArtist());

            isPlaying = true;
            playBtn.setText("⏸");
        });

        prevBtn.addActionListener(e -> {
            if (currentQueue.isEmpty())
                return;

            currentIndex--;

            if (currentIndex < 0) {
                currentIndex = currentQueue.size() - 1; // loop back
            }

            Song prevSong = currentQueue.get(currentIndex);

            nowPlayingLabel.setText(
                    prevSong.getTitle() + " - " + prevSong.getArtist());

            isPlaying = true;
            playBtn.setText("⏸");
        });

        bar.setLayout(new BoxLayout(bar, BoxLayout.X_AXIS));
        bar.add(Box.createHorizontalStrut(10)); // left padding
        bar.add(nowPlayingLabel);
        bar.add(Box.createHorizontalGlue()); // pushes buttons to right

        bar.add(prevBtn);
        bar.add(Box.createHorizontalStrut(10));

        bar.add(playBtn);
        bar.add(Box.createHorizontalStrut(15));

        bar.add(nextBtn);
        bar.add(Box.createHorizontalStrut(10));

        return bar;
    }
/**
 * Creates the bottom navigation bar.
 *
 * Provides navigation between:
 * - Home
 * - Recommendations
 * - Playlists
 */
    private JPanel createBottomNav() {
        JPanel nav = new JPanel(new GridLayout(1, 3));
        nav.setBackground(new Color(30, 0, 0));
        nav.setPreferredSize(new Dimension(400, 60));

        JButton b1 = createNavButton("🏠");
        JButton b2 = createNavButton("❤️");
        JButton b3 = createNavButton("🎵");

        b1.addActionListener(e -> cardLayout.show(contentPanel, "HOME"));
        b2.addActionListener(e -> cardLayout.show(contentPanel, "REC"));
        b3.addActionListener(e -> cardLayout.show(contentPanel, "PLAYLISTS"));

        nav.add(b1);
        nav.add(b2);
        nav.add(b3);
        return nav;
    }

    // Text field helper
    private JButton createNavButton(String icon) {
        JButton b = new JButton(icon);

        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        b.setFocusPainted(false);
        b.setBorder(null);
        b.setBackground(new Color(30, 0, 0));
        b.setForeground(Color.WHITE);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(60, 0, 0));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(30, 0, 0));
            }
        });

        return b;
    }

    class RoundedTextField extends JTextField {
        public RoundedTextField(String t) {
            super(t);
            setOpaque(false);
            setForeground(Color.WHITE);
            setCaretColor(Color.WHITE);
            setBorder(new EmptyBorder(5, 35, 5, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.BLACK);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);

            g2.setColor(Color.LIGHT_GRAY);
            int x = 12;
            int y = getHeight() / 2 - 6;

            g2.drawOval(x, y, 12, 12);
            g2.drawLine(x + 10, y + 10, x + 16, y + 16);

            super.paintComponent(g);
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MusicGUI().setVisible(true));
    }
}