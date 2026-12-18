import java.util.ArrayList;

// Min-heap of edges, ordered by edge length
public class MinHeap {
    ArrayList<Graph.Edge> a = new ArrayList<>();

    boolean isEmpty() {
        return a.isEmpty();
    }

    void insert(Graph.Edge e) {
        a.add(e);
        int i = a.size() - 1;
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a.get(p).w <= a.get(i).w) break;
            swap(p, i);
            i = p;
        }
    }

    Graph.Edge extractMin() {
        Graph.Edge min = a.get(0);
        Graph.Edge last = a.remove(a.size() - 1);
        if (!a.isEmpty()) {
            a.set(0, last);
            int i = 0;
            while (true) {
                int l = 2 * i + 1, r = 2 * i + 2, s = i;
                if (l < a.size() && a.get(l).w < a.get(s).w) s = l;
                if (r < a.size() && a.get(r).w < a.get(s).w) s = r;
                if (s == i) break;
                swap(i, s);
                i = s;
            }
        }
        return min;
    }

    void swap(int i, int j) {
        Graph.Edge t = a.get(i);
        a.set(i, a.get(j));
        a.set(j, t);
    }
}