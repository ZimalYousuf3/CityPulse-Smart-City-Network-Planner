// Hash table with separate chaining. Key = location name, value = graph index.
public class CityHashTable {

    static class Entry {
        String name;
        int index;
        Entry next;

        Entry(String name, int index) {
            this.name = name;
            this.index = index;
        }
    }

    int m;            // table size
    int count = 0;    // number of keys stored
    Entry[] table;

    CityHashTable(int m) {
        this.m = m;
        table = new Entry[m];
    }

    // Own string hash: polynomial (Horner's rule), base 31
    int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = (h * 31 + key.charAt(i)) % m;
        }
        return h;
    }

    void put(String name, int index) {
        int i = hash(name);
        Entry e = new Entry(name, index);
        if (table[i] == null) {
            table[i] = e;
        } else {
            Entry cur = table[i];
            while (cur.next != null) cur = cur.next;
            cur.next = e;
        }
        count++;
    }

    // Returns graph index, or -1 if not found
    int get(String name) {
        Entry cur = table[hash(name)];
        while (cur != null) {
            if (cur.name.equals(name)) return cur.index;
            cur = cur.next;
        }
        return -1;
    }

    boolean remove(String name) {
        int i = hash(name);
        Entry cur = table[i], prev = null;
        while (cur != null) {
            if (cur.name.equals(name)) {
                if (prev == null) table[i] = cur.next;
                else prev.next = cur.next;
                count--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    void display() {
        int collisions = 0;
        for (int i = 0; i < m; i++) {
            System.out.print("Bucket " + i + " : ");
            int len = 0;
            for (Entry c = table[i]; c != null; c = c.next) {
                System.out.print(c.name + " -> ");
                len++;
            }
            System.out.println("null");
            if (len > 1) collisions += len - 1;
        }
        System.out.println("Locations stored : " + count);
        System.out.println("Collisions       : " + collisions);
        System.out.printf("Load factor      : %d/%d = %.2f%n", count, m, (double) count / m);
    }
}