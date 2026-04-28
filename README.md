# Music Streaming Platform with Playlist Management

## Team Information

| Name          | ID          | Role                                |
|---------------|-------------|-------------------------------------|
| Maya Alashkar | 20240004575 | Developer & GUI Designer            |
| Nabeeha Tariq | 20240004637 | Data Structures & Critical Reviewer |
| Rand AlSalaq  | 20240005487 | Performance & complexity analyzer   |
| Zainab Zahid  | 20240005416 | Project planning & testing
| Yaseena Bibi  | 20230004351 | Problem Analysis & Documentation  |


---

# Project Overview

This project implements a **Music Streaming Platform** using Java, integrating multiple data structures to efficiently manage songs, playlists, and recommendations.

The system allows users to:
- Browse and search songs
- Create and manage playlists
- Like songs and store preferences
- Get song recommendations based on similarity
- Play, shuffle, remove first, remove last, and navigate songs

---
# File Structure

MusicStreamingApp/
├── MainApp.java
├── MusicGUI.java
├── MusicApp.java
├── Song.java
├── SongBST.java
├── SongGraph.java
├── Playlist.java
├── SongNode.java
├── Preferences.java
├── Msystem.java

---

# Problem Statement

Traditional music systems lack efficient handling of:
- Large song collections
- Personalized recommendations
- Fast searching and sorting
- Dynamic playlist management

This project solves these issues using **optimized data structures and algorithms**.

---

# Motivation

The goal is to demonstrate how core data structures can be applied in a **real-world system** like a music streaming application.

It showcases:
- Efficient data storage
- Fast retrieval and searching
- Personalized user experience 
- Scalable system design

---

# Data Structures & Algorithms Used

### 1. Binary Search Tree (BST)
- Stores songs in sorted order (by title)
- Enables efficient search
- Complexity: Insert/Search: O(log n) average, O(n) worst

---

### 2. HashMap
- Stores user preferences and playlists
- Provides fast lookup and retrieval
- Complexity: O(1) average

---

### 3. Circular Doubly Linked List
- Used for playlist management
- Enables:
  - Forward & backward navigation
  - Continuous looping (circular structure)
- Complexity: Insert/Delete: O(1)

---

### 4. Graph (Adjacency List)
- Represents song similarity
- Used for recommendation system
- Complexity:
  - Add relation: O(1)
  - Get recommendations: O(k)

---

# System Architecture & Design

The system follows a modular design:

- **GUI Layer (Swing)** -> User interaction
- **Controller (MusicApp)** -> Handles logic
- **Data Layer**:
  - BST -> song storage
  - Graph -> recommendations
  - HashMap -> users & playlists
  - Linked List -> playlist structure

  This separation ensures:

  - Maintainability
  - Scalability
  - Clean code structure

---

## Architecture Diagram

GUI (Swing)
     ↓
MusicApp (Controller)
     ↓
-----------------------------------
| BST | Graph | HashMap | Linked List |
-----------------------------------

---

# Main Features

- Efficient song searching using BST  
- Playlist management using circular linked list  
- Personalized recommendations using graph  
- Fast user preference handling with HashMap  
- Interactive GUI using Java Swing  

---

# Live Demonstration

The application was successfully tested through the GUI. The following actions were demonstrated:

- Creating and selecting playlists
- Adding and removing songs dynamically
- Using "Remove First" and "Remove Last" operations
- Playing and shuffling songs
- Displaying recommendations based on song similarity
- Managing liked songs per user

The system responds in real-time, confirming correct integration between GUI and backend logic.

---

# Performance Analysis

| Operation           | Data Structure              | Time Complexity |
|-------------------- |-----------------------------|-----------------|
| Search Song         | Binary Search Tree (BST)    | O(log n)        |
| Add Song            | Binary Search Tree (BST)    | O(log n)        |
| Like Song           | HashMap                     | O(1)            |
| Playlist Add        | Circular Doubly Linked List | O(1)            |
| Playlist Remove     | Circular Doubly Linked List | O(1)            |
| Get Recommendations | Graph (Adjacency List)      | O(k)            |


---

# System Requirements

## Hardware Requirements

| Component | Requirement                         |
|-----------|-------------------------------------|
| RAM       | Minimum 256 MB (recommended 512 MB) |
| Processor | Intel i7 or higher                  |
| Storage   | Approximately 100 MB free space     |

---

## Software Requirements

| Component        | Requirement                                  |
|-----------       |----------------------------------------------|
| Operating System | Windows 10/11 or macOS 12+                   |
| Java version     | JDK 17 or higher                             |
| IDE              | IntelliJ IDEA / Eclipse / NetBeans / VS Code |

---

## Libraries

| Library                    | Purpose                 |
|----------------------------|-------------------------|
| Java Collections Framework | Efficient data handling |
| Java Swing                 | GUI development         | 

---

# Installation & Setup

### 1. Clone or Download Project
Download ZIP or clone repository.

----

### 2. Open in IDE
Open the project folder in:
- VS Code / IntelliJ / Eclipse

---

### 3. Run the Application

Run the main file in IDE:

```java
MainApp.java
```
---

# How to Use

1. Launch the application  
2. Browse available songs  
3. Create a playlist  
4. Add songs to playlist  
5. Play or shuffle songs  
6. Like songs  
7. View recommendations 

---

# Challenges Faced

- Managing multiple data structures together
- Synchronizing GUI with backend logic
- Avoiding duplicate data (songs & relations)
- Handling edge cases (empty playlist, null values)

---

# Lessons Learned

- Importance of choosing the right data structure
- Real-world application of BST, Graph, HashMap
- GUI integration with backend logic
- Writing clean, maintainable, and documented code

---

# Future Improvements

- Add database integration
- Improve recommendation algorithm (AI-based)
- Add music playback (audio support)
- User authentication system
- Better UI/UX design

---

# Conclusion

This project demonstrates how fundamental data structures can be combined to build a **functional, efficient, and scalable music streaming system**. It highlights the practical integration of multiple data structures into a cohesive real-world application.

---