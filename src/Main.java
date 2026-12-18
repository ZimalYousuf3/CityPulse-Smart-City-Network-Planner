import java.io.File;
import java.util.*;

public class Main {
    static Graph g = new Graph();
    static CityHashTable hash = new CityHashTable(13);
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String path = "data/city.txt";
        if (!new File(path).exists()) path = "../data/city.txt";   // when run from inside src/
loadCity(path);
        while (true) {
            System.out.println("\n===== CityPulse: Smart City Network Planner =====");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph)");
            System.out.println("3. Network Check (BFS / DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal / Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            int c = readInt("Choose: ");
            if (c == 0) {
                System.out.println("Goodbye!");
                break;
            }
            if (c == 1) module1();
            else if (c == 2) module2();
            else if (c == 3) module3();
            else if (c == 4) module4();
            else if (c == 5) module5();
            else if (c == 6) module6();
            else System.out.println("Invalid choice.");
        }
    }

    // ---------- helpers ----------

    static String ask(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static int readInt(String prompt) {
        try {
            return Integer.parseInt(ask(prompt));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Asks for a location name and returns its graph index (-1 if not found)
    static int find(String prompt) {
        String name = ask(prompt).replace(' ', '_');
        int i = hash.get(name);
        if (i == -1) System.out.println("Location not found: " + name);
        return i;
    }

    static void loadCity(String path) {
        try {
            Scanner f = new Scanner(new File(path));
            f.useLocale(Locale.US);
            int n = f.nextInt();
            int m = f.nextInt();
            for (int i = 0; i < n; i++) {
                String name = f.next();
                String type = f.next();
                int idx = g.addLocation(name, type.equalsIgnoreCase("H"));
                hash.put(name, idx);              // name -> graph index
            }
            for (int i = 0; i < m; i++) {
                int a = hash.get(f.next());       // look up indexes using the hash table
                int b = hash.get(f.next());
                double w = f.nextDouble();
                if (a == -1 || b == -1) System.out.println("Skipped a road with an unknown location.");
                else g.addRoad(a, b, w);
            }
            f.close();
            System.out.println("City loaded: " + g.activeCount() + " locations, " + g.roads + " roads.");
        } catch (Exception e) {
            System.out.println("Could not read " + path + ": " + e.getMessage());
            System.exit(1);
        }
    }

    // ---------- Module 1 ----------

    static void module1() {
        while (true) {
            System.out.println("\n--- Location Directory ---");
            System.out.println("1. Search location");
            System.out.println("2. Add location");
            System.out.println("3. Delete location");
            System.out.println("4. Display hash table");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int i = find("Location name: ");
                if (i == -1) continue;
                System.out.println("Name: " + g.names[i]);
                System.out.println("Type: " + (g.hospital[i] ? "Hospital" : "Normal"));
                System.out.println("Roads:");
                if (g.adj.get(i).isEmpty()) System.out.println("  (none)");
                for (Graph.Edge e : g.adj.get(i))
                    System.out.println("  " + g.names[e.to] + " (" + e.w + " km)");
            } else if (c == 2) {
                String name = ask("New location name: ").replace(' ', '_');
                if (name.isEmpty() || hash.get(name) != -1) {
                    System.out.println("Name is empty or already exists.");
                    continue;
                }
                if (g.n >= Graph.MAX) {
                    System.out.println("The city is full.");
                    continue;
                }
                boolean h = ask("Type (H = hospital, N = normal): ").equalsIgnoreCase("H");
                int idx = g.addLocation(name, h);
                hash.put(name, idx);
                System.out.println("Added " + name + ". Add roads from the City Map module.");
            } else if (c == 3) {
                String name = ask("Location to delete: ").replace(' ', '_');
                int i = hash.get(name);
                if (i == -1) {
                    System.out.println("Location not found.");
                    continue;
                }
                g.removeLocation(i);
                hash.remove(name);
                System.out.println("Deleted " + name + " and all its roads.");
            } else if (c == 4) {
                hash.display();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Module 2 ----------

    static void module2() {
        while (true) {
            System.out.println("\n--- City Map ---");
            System.out.println("1. Show adjacency list");
            System.out.println("2. Show adjacency matrix");
            System.out.println("3. Add road");
            System.out.println("4. Remove road");
            System.out.println("5. City statistics");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                g.displayList();
            } else if (c == 2) {
                g.displayMatrix();
            } else if (c == 3) {
                int a = find("From location: ");
                if (a == -1) continue;
                int b = find("To location: ");
                if (b == -1) continue;
                try {
                    double w = Double.parseDouble(ask("Distance in km: "));
                    if (g.addRoad(a, b, w)) System.out.println("Road added.");
                    else System.out.println("Could not add road (already exists, same place, or bad distance).");
                } catch (NumberFormatException e) {
                    System.out.println("Invalid distance.");
                }
            } else if (c == 4) {
                int a = find("From location: ");
                if (a == -1) continue;
                int b = find("To location: ");
                if (b == -1) continue;
                if (g.removeRoad(a, b)) System.out.println("Road removed.");
                else System.out.println("There is no road between them.");
            } else if (c == 5) {
                g.stats();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Module 3 ----------

    static void module3() {
        while (true) {
            System.out.println("\n--- Network Check ---");
            System.out.println("1. BFS and DFS order");
            System.out.println("2. Is the city connected?");
            System.out.println("3. Fewest roads between two locations");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int s = find("Start location: ");
                if (s == -1) continue;
                g.bfs(s);
                g.dfs(s);
            } else if (c == 2) {
                g.checkConnected();
            } else if (c == 3) {
                int a = find("From location: ");
                if (a == -1) continue;
                int b = find("To location: ");
                if (b == -1) continue;
                g.fewestRoads(a, b);
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Module 4 ----------

    static void module4() {
        int s = find("Central office location: ");
        if (s == -1) return;
        double k = g.kruskal();
        System.out.println();
        double p = g.prim(s);
        System.out.println();
        if (Math.abs(k - p) < 0.0001) System.out.println("Both totals are the same: " + String.format("%.1f", k) + " km");
        else System.out.println("Totals differ (the city may be disconnected).");
    }

    // ---------- Module 5 ----------

    static void module5() {
        while (true) {
            System.out.println("\n--- Emergency Dispatch ---");
            System.out.println("1. Send ambulance from nearest hospital");
            System.out.println("2. Close a road and re-route");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                int e = find("Emergency location: ");
                if (e == -1) continue;
                g.dispatch(e);
            } else if (c == 2) {
                int e = find("Emergency location: ");
                if (e == -1) continue;
                System.out.println("Current route:");
                double before = g.dispatch(e);
                int a = find("Road to close - from: ");
                if (a == -1) continue;
                int b = find("Road to close - to: ");
                if (b == -1) continue;
                if (!g.hasRoad(a, b)) {
                    System.out.println("There is no road between them.");
                    continue;
                }
                double w = g.matrix[a][b];
                g.removeRoad(a, b);
                System.out.println("Road closed. New route:");
                double after = g.dispatch(e);
                if (before >= 0 && after >= 0)
                    System.out.printf("The new route is %.1f km longer.%n", after - before);
                g.addRoad(a, b, w);   // reopen the road so the city stays unchanged
                System.out.println("(Road reopened after the test.)");
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Module 6 ----------

    static void module6() {
        while (true) {
            System.out.println("\n--- Fire Station Planner ---");
            System.out.println("1. Distance table (all pairs)");
            System.out.println("2. Shortest path between two locations");
            System.out.println("3. Recommend fire station location");
            System.out.println("0. Back");
            int c = readInt("Choose: ");
            if (c == 0) return;
            if (c == 1) {
                g.printDistanceTable();
            } else if (c == 2) {
                int a = find("From location: ");
                if (a == -1) continue;
                int b = find("To location: ");
                if (b == -1) continue;
                g.shortestPath(a, b);
            } else if (c == 3) {
                g.recommendStation();
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
