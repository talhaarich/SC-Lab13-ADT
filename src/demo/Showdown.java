package demo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import graph.ConcreteEdgesGraph;
import graph.ConcreteVerticesGraph;
import graph.Graph;

/**
 * Times both Graph implementations on the same randomly generated graphs.
 * Run without -ea, otherwise checkRep() dominates the timings.
 */
public class Showdown {

    static final int EDGES_PER_VERTEX = 4;

    static long[] time(Supplier<Graph<String>> make, int n, long seed) {
        Random rnd = new Random(seed);
        List<String> names = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            names.add("v" + i);
        }
        Graph<String> g = make.get();
        long[] t = new long[4];

        long start = System.nanoTime();
        for (String v : names) {
            g.add(v);
        }
        for (int i = 0; i < n * EDGES_PER_VERTEX; i++) {
            g.set(names.get(rnd.nextInt(n)), names.get(rnd.nextInt(n)), 1 + rnd.nextInt(9));
        }
        t[0] = System.nanoTime() - start;

        start = System.nanoTime();
        for (String v : names) {
            g.targets(v);
        }
        t[1] = System.nanoTime() - start;

        start = System.nanoTime();
        for (String v : names) {
            g.sources(v);
        }
        t[2] = System.nanoTime() - start;

        start = System.nanoTime();
        for (int i = 0; i < n / 10; i++) {
            g.remove(names.get(i));
        }
        t[3] = System.nanoTime() - start;
        return t;
    }

    public static void main(String[] args) {
        int[] sizes = {1000, 2000, 4000};
        String[] ops = {"build", "targets() x all", "sources() x all", "remove 10%"};

        System.out.println("Warming up...");
        time(ConcreteEdgesGraph::new, 300, 1);
        time(ConcreteVerticesGraph::new, 300, 1);

        for (int n : sizes) {
            System.out.printf("%nGraph with %d vertices and %d edges (running...)%n", n, n * EDGES_PER_VERTEX);
            System.out.printf("  %-18s %12s %12s   %s%n", "operation", "edges (ms)", "vertices (ms)", "faster");
            long[] e = time(ConcreteEdgesGraph::new, n, 42);
            long[] v = time(ConcreteVerticesGraph::new, n, 42);
            for (int i = 0; i < ops.length; i++) {
                double em = e[i] / 1e6, vm = v[i] / 1e6;
                String winner = em < vm
                        ? String.format("edges, %.1fx", vm / em)
                        : String.format("vertices, %.1fx", em / vm);
                System.out.printf("  %-18s %12.1f %12.1f   %s%n", ops[i], em, vm, winner);
            }
        }
    }
}
