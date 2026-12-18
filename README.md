# CityPulse: Smart City Network Planner

**Course:** Data Structures Lab (CS 216L)  
**Name:** [Your Name]  
**Roll No:** [Your Roll Number]  
**Language:** Java

## Description

CityPulse is a console program that plans and manages a city's road network. The city is a weighted graph: locations (sectors, hospitals, markets, universities) are nodes, and two-way roads with their length in km are edges. The program helps the City Development Authority look up locations quickly, check the road network, lay internet cable at the lowest cost, send ambulances by the shortest route, and choose the best place for a new fire station.

## City Graph

My city has 17 locations and 28 roads, based on Islamabad. Red nodes are hospitals.

![City Graph](screenshots/city_graph.png)

## Project Structure

```
CityPulse/
├── src/
│   ├── Main.java            (menus and file loading)
│   ├── Graph.java           (graph, BFS, DFS, Kruskal, Prim, Dijkstra, Floyd-Warshall)
│   ├── CityHashTable.java   (hash table with separate chaining)
│   ├── DisjointSet.java     (Union-Find)
│   └── MinHeap.java         (Min-Heap)
├── data/
│   └── city.txt             (city input file)
├── screenshots/
└── README.md
```

## Input File Format

`data/city.txt` has this format:

```
<number of locations> <number of roads>
<location name> <H or N>        (one line per location)
<from> <to> <distance in km>    (one line per road)
```

## How to Run

**Using the terminal (VS Code or any editor):**

```
cd CityPulse
javac -d bin src/*.java
java -cp bin Main
```

**Using Eclipse:** Import the project, open `Main.java` and click Run.

Run the program from the project folder, or from `src`. It finds `data/city.txt` in both cases.

## Modules and Output

### Module 1: Location Directory (Hashing)
Stores every location in a hash table (own polynomial string hash, separate chaining). It supports search, add, delete, and displaying the buckets, collisions and load factor.

![Module 1](screenshots/module1.png)

### Module 2: City Map (Graph Representation)
Stores the city as an adjacency list and an adjacency matrix. Roads can be added or removed, and it shows the number of locations, roads and the busiest junction.

![Module 2](screenshots/module2.png)

### Module 3: Network Check (BFS and DFS)
Prints BFS and DFS order, checks whether the whole city is connected (listing separate areas if not), and finds the fewest roads between two locations.

![Module 3](screenshots/module3.png)

### Module 4: Fibre Network Planner (Kruskal and Prim)
Connects all locations with the lowest total cable length. Kruskal uses my own Disjoint Set and Prim uses my own Min-Heap. Both totals are the same.

![Module 4](screenshots/module4.png)

### Module 5: Emergency Dispatch (Dijkstra)
Finds the nearest hospital to an emergency and prints the full route and distance. A road can be closed to see the new, longer route. Unreachable locations show a clear message.

![Module 5](screenshots/module5.png)

### Module 6: Fire Station Planner (Floyd-Warshall)
Prints the shortest distance between every pair of locations (INF where there is no route), the shortest path between two chosen locations, and recommends the location whose farthest distance to any other location is the smallest.

![Module 6](screenshots/module6.png)

## Time Complexity

V = number of locations, E = number of roads.

| Algorithm | Module | Time Complexity |
|---|---|---|
| Hash table insert / search / delete | 1 | O(1) average, O(n) worst case |
| Adjacency list / matrix display | 2 | O(V + E) / O(V²) |
| BFS and DFS | 3 | O(V + E) |
| Connected areas check | 3 | O(V + E) |
| Kruskal (sorting + Union-Find) | 4 | O(E log E) |
| Prim (Min-Heap) | 4 | O(E log E) |
| Dijkstra (array version) | 5 | O(V²) |
| Floyd-Warshall | 6 | O(V³) |
