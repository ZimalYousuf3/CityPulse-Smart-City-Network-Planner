import java.util.*;

public class Graph {
    static final int MAX = 100;
    static final double INF = 1e9;

    static class Edge {
        int from, to;
        double w;

        Edge(int from, int to, double w) {
            this.from = from;
            this.to = to;
            this.w = w;
        }
    }

    int n = 0;       // number of location slots used (including deleted ones)
    int roads = 0;
    String[] names = new String[MAX];
    boolean[] hospital = new boolean[MAX];
    boolean[] active = new boolean[MAX];
    double[][] matrix = new double[MAX][MAX];                 // 0 = no road
    ArrayList<ArrayList<Edge>> adj = new ArrayList<>();       // adjacency list

    double[] dist;      // used by Dijkstra
    int[] parent;
    double[][] fw;      // used by Floyd-Warshall
    int[][] next;

    // ---------------- Module 2: building the graph ----------------

    int addLocation(String name, boolean isHospital) {
        names[n] = name;
        hospital[n] = isHospital;
        active[n] = true;
        adj.add(new ArrayList<Edge>());
        return n++;
    }

    void removeLocation(int i) {
        while (!adj.get(i).isEmpty()) {
            removeRoad(i, adj.get(i).get(0).to);
        }
        active[i] = false;
    }

    boolean hasRoad(int a, int b) {
        return matrix[a][b] > 0;
    }

    boolean addRoad(int a, int b, double w) {
        if (a == b || hasRoad(a, b) || w <= 0) return false;
        matrix[a][b] = w;
        matrix[b][a] = w;
        adj.get(a).add(new Edge(a, b, w));
        adj.get(b).add(new Edge(b, a, w));
        roads++;
        return true;
    }

    boolean removeRoad(int a, int b) {
        if (!hasRoad(a, b)) return false;
        matrix[a][b] = 0;
        matrix[b][a] = 0;
        adj.get(a).removeIf(e -> e.to == b);
        adj.get(b).removeIf(e -> e.to == a);
        roads--;
        return true;
    }

    int activeCount() {
        int c = 0;
        for (int i = 0; i < n; i++) if (active[i]) c++;
        return c;
    }

    void printLegend() {
        for (int i = 0; i < n; i++)
            if (active[i]) System.out.println(i + " = " + names[i]);
    }

    void displayList() {
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            System.out.print(names[i] + " : ");
            for (Edge e : adj.get(i))
                System.out.print(names[e.to] + "(" + e.w + ") ");
            System.out.println();
        }
    }

    void displayMatrix() {
        printLegend();
        System.out.print("      ");
        for (int j = 0; j < n; j++) if (active[j]) System.out.printf("%6d", j);
        System.out.println();
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            System.out.printf("%4d |", i);
            for (int j = 0; j < n; j++) {
                if (!active[j]) continue;
                if (matrix[i][j] > 0) System.out.printf("%6.1f", matrix[i][j]);
                else System.out.printf("%6s", "-");
            }
            System.out.println();
        }
    }

    void stats() {
        System.out.println("Locations: " + activeCount());
        System.out.println("Roads    : " + roads);
        int best = -1;
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            if (best == -1 || adj.get(i).size() > adj.get(best).size()) best = i;
        }
        if (best != -1)
            System.out.println("Busiest junction: " + names[best] + " (" + adj.get(best).size() + " roads)");
    }

    // ---------------- Module 3: BFS and DFS ----------------

    void bfs(int start) {
        boolean[] seen = new boolean[n];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(start);
        seen[start] = true;
        System.out.print("BFS order: ");
        while (!q.isEmpty()) {
            int u = q.poll();
            System.out.print(names[u] + " ");
            for (Edge e : adj.get(u)) {
                if (!seen[e.to]) {
                    seen[e.to] = true;
                    q.add(e.to);
                }
            }
        }
        System.out.println();
    }

    void dfs(int start) {
        System.out.print("DFS order: ");
        dfsVisit(start, new boolean[n]);
        System.out.println();
    }

    void dfsVisit(int u, boolean[] seen) {
        seen[u] = true;
        System.out.print(names[u] + " ");
        for (Edge e : adj.get(u))
            if (!seen[e.to]) dfsVisit(e.to, seen);
    }

    void checkConnected() {
        boolean[] seen = new boolean[n];
        ArrayList<String> areas = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!active[i] || seen[i]) continue;
            String line = "";
            ArrayDeque<Integer> q = new ArrayDeque<>();
            q.add(i);
            seen[i] = true;
            while (!q.isEmpty()) {
                int u = q.poll();
                line += names[u] + " ";
                for (Edge e : adj.get(u)) {
                    if (!seen[e.to]) {
                        seen[e.to] = true;
                        q.add(e.to);
                    }
                }
            }
            areas.add(line);
        }
        if (areas.size() <= 1) {
            System.out.println("The whole city is connected.");
        } else {
            System.out.println("The city is NOT connected. Separate areas: " + areas.size());
            for (int i = 0; i < areas.size(); i++)
                System.out.println("Area " + (i + 1) + ": " + areas.get(i));
        }
    }

    void fewestRoads(int a, int b) {
        int[] par = new int[n];
        Arrays.fill(par, -1);
        boolean[] seen = new boolean[n];
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.add(a);
        seen[a] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            for (Edge e : adj.get(u)) {
                if (!seen[e.to]) {
                    seen[e.to] = true;
                    par[e.to] = u;
                    q.add(e.to);
                }
            }
        }
        if (!seen[b]) {
            System.out.println("There is no route between " + names[a] + " and " + names[b] + ".");
            return;
        }
        ArrayList<String> path = new ArrayList<>();
        for (int v = b; v != -1; v = par[v]) path.add(0, names[v]);
        System.out.println("Fewest roads: " + (path.size() - 1));
        System.out.println("Route: " + String.join(" -> ", path));
    }

    // ---------------- Module 4: Kruskal and Prim ----------------

    double kruskal() {
        ArrayList<Edge> list = new ArrayList<>();
        for (int u = 0; u < n; u++)
            for (int v = u + 1; v < n; v++)
                if (hasRoad(u, v)) list.add(new Edge(u, v, matrix[u][v]));
        list.sort((x, y) -> Double.compare(x.w, y.w));

        DisjointSet ds = new DisjointSet(n);
        double total = 0;
        int taken = 0;
        System.out.println("--- Kruskal's algorithm ---");
        for (Edge e : list) {
            String road = names[e.from] + " - " + names[e.to] + " (" + e.w + " km)";
            if (ds.union(e.from, e.to)) {
                System.out.println("ACCEPTED: " + road + "  -> joins two separate groups");
                total += e.w;
                taken++;
            } else {
                System.out.println("REJECTED: " + road + "  -> would make a cycle");
            }
        }
        System.out.printf("Kruskal total cable: %.1f km (%d roads)%n", total, taken);
        if (taken != activeCount() - 1)
            System.out.println("Note: the city is not connected, so this is a forest.");
        return total;
    }

    double prim(int start) {
        boolean[] inTree = new boolean[n];
        MinHeap heap = new MinHeap();
        inTree[start] = true;
        for (Edge e : adj.get(start)) heap.insert(e);

        double total = 0;
        int taken = 0;
        System.out.println("--- Prim's algorithm (central office: " + names[start] + ") ---");
        while (!heap.isEmpty()) {
            Edge e = heap.extractMin();
            if (inTree[e.to]) continue;
            inTree[e.to] = true;
            System.out.println("SELECTED: " + names[e.from] + " - " + names[e.to] + " (" + e.w + " km)");
            total += e.w;
            taken++;
            for (Edge f : adj.get(e.to))
                if (!inTree[f.to]) heap.insert(f);
        }
        System.out.printf("Prim total cable: %.1f km (%d roads)%n", total, taken);
        if (taken != activeCount() - 1)
            System.out.println("Note: some locations cannot be reached from the central office.");
        return total;
    }

    // ---------------- Module 5: Dijkstra ----------------

    void dijkstra(int src) {
        dist = new double[n];
        parent = new int[n];
        boolean[] done = new boolean[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[src] = 0;
        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (active[i] && !done[i] && dist[i] < INF && (u == -1 || dist[i] < dist[u])) u = i;
            if (u == -1) break;
            done[u] = true;
            for (Edge e : adj.get(u)) {
                if (dist[u] + e.w < dist[e.to]) {
                    dist[e.to] = dist[u] + e.w;
                    parent[e.to] = u;
                }
            }
        }
    }

    // Finds the nearest hospital, prints the route, returns the distance (-1 if none)
    double dispatch(int emergency) {
        dijkstra(emergency);
        int best = -1;
        for (int i = 0; i < n; i++)
            if (active[i] && hospital[i] && dist[i] < INF && (best == -1 || dist[i] < dist[best])) best = i;
        if (best == -1) {
            System.out.println("No hospital can reach " + names[emergency] + "!");
            return -1;
        }
        // parent[] points back toward the emergency, so this prints hospital -> emergency
        String route = "";
        for (int v = best; v != -1; v = parent[v]) {
            route += names[v];
            if (parent[v] != -1) route += " -> ";
        }
        System.out.printf("%s : %.1f km%n", route, dist[best]);
        return dist[best];
    }

    // ---------------- Module 6: Floyd-Warshall ----------------

    void floyd() {
        fw = new double[n][n];
        next = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                fw[i][j] = (i == j) ? 0 : INF;
                next[i][j] = -1;
                if (hasRoad(i, j)) {
                    fw[i][j] = matrix[i][j];
                    next[i][j] = j;
                }
            }
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (fw[i][k] < INF && fw[k][j] < INF && fw[i][k] + fw[k][j] < fw[i][j]) {
                        fw[i][j] = fw[i][k] + fw[k][j];
                        next[i][j] = next[i][k];
                    }
    }

    void printDistanceTable() {
        floyd();
        printLegend();
        System.out.print("      ");
        for (int j = 0; j < n; j++) if (active[j]) System.out.printf("%6d", j);
        System.out.println();
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            System.out.printf("%4d |", i);
            for (int j = 0; j < n; j++) {
                if (!active[j]) continue;
                if (fw[i][j] >= INF) System.out.printf("%6s", "INF");
                else System.out.printf("%6.1f", fw[i][j]);
            }
            System.out.println();
        }
    }

    void shortestPath(int a, int b) {
        floyd();
        if (fw[a][b] >= INF) {
            System.out.println("There is no route between " + names[a] + " and " + names[b] + ".");
            return;
        }
        String route = names[a];
        int cur = a;
        while (cur != b) {
            cur = next[cur][b];
            route += " -> " + names[cur];
        }
        System.out.printf("%s : %.1f km%n", route, fw[a][b]);
    }

    void recommendStation() {
        floyd();
        int best = -1;
        double bestFar = INF;
        for (int i = 0; i < n; i++) {
            if (!active[i]) continue;
            double far = 0;
            for (int j = 0; j < n; j++)
                if (active[j] && j != i) far = Math.max(far, fw[i][j]);
            if (far >= INF) System.out.println(names[i] + " : farthest = INF");
            else System.out.printf("%s : farthest = %.1f km%n", names[i], far);
            if (far < bestFar) {
                bestFar = far;
                best = i;
            }
        }
        if (best == -1) {
            System.out.println("The city is not connected, so no single location can reach every other.");
        } else {
            System.out.printf("RECOMMENDED fire station: %s (farthest location is %.1f km away)%n",
                    names[best], bestFar);
        }
    }
}