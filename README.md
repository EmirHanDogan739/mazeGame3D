# Labyrinth 3D

A maze game written in Java, brought into 3D with raycasting. Find the exit, and watch out for the enemy!

This is the 3D version of [LabirentGame](https://github.com/EmirHanDogan739/LabirentGame), which was originally developed in 2D.

## Features

- First-person 3D view using raycasting
- An enemy roaming the maze
- 4 hand-designed levels of increasing difficulty
- Random mode that generates a new maze every time using Depth-First Search (DFS)
- Time-limited gameplay

## What is raycasting?

The map is actually a 2D grid. For each column of the screen, a ray is cast across the player's field of view, and the distance to the wall it hits is calculated. The closer the wall, the taller that column is drawn, which creates the illusion of 3D depth.

## Installation

Requirements: JDK 21+

```bash
git clone https://github.com/EmirHanDogan739/mazeGame3D.git
```

## Controls

| Key | Action |
|-----|--------|
| W | Move forward |
| S | Move backward |
| A | Move left |
| D | Move right |
| Q / <- | Turn Left |
| E / -> | Turn Right |


## How to Play

1. Choose **Normal Oyun** (Normal Game) or **Random Üret** (Random Maze) from the menu.
2. Find the exit of the maze before time runs out.
3. Don't get caught by the enemy.

## Developers

- Emirhan Doğan
- Tahacan Demirbaş
