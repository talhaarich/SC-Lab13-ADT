package demo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import graph.ConcreteVerticesGraph;
import graph.Graph;

/**
 * Rawalpindi-Islamabad Metrobus (Red and Orange lines) built on Graph<String>.
 * Weight of an edge = 1 stop. Only uses the Graph interface.
 */
public class MetroMap {

    static final String[] RED_LINE = {
        "Pak Secretariat", "Parade Ground", "Shaheed-e-Millat", "7th Avenue",
        "Stock Exchange", "PIMS", "Kachehry", "Ibn-e-Sina", "Chaman",
        "Kashmir Highway", "Faiz Ahmad Faiz", "Khayaban-e-Johar", "Potohar", "IJP",
        "Faizabad", "Shamsabad", "6th Road", "Rehmanabad", "Chandni Chowk",
        "Waris Khan", "Committee Chowk", "Liaquat Bagh", "Marrir Chowk", "Saddar"
    };

    static final String[] ORANGE_LINE = {
        "Faiz Ahmad Faiz", "NHA", "G-10", "Police Foundation", "NUST", "G-13",
        "Golra Morr", "N-5", "Airport"
    };

    static void addLine(Graph<String> metro, String[] line) {
        for (int i = 0; i + 1 < line.length; i++) {
            metro.set(line[i], line[i + 1], 1);
            metro.set(line[i + 1], line[i], 1);
        }
    }

    /** Dijkstra using only vertices() and targets(). Empty list if no route. */
    static List<String> route(Graph<String> g, String from, String to) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> done = new HashSet<>();
        if (!g.vertices().contains(from)) {
            return new ArrayList<>();
        }
        dist.put(from, 0);
        while (true) {
            String u = null;
            for (String v : dist.keySet()) {
                if (!done.contains(v) && (u == null || dist.get(v) < dist.get(u))) {
                    u = v;
                }
            }
            if (u == null || u.equals(to)) {
                break;
            }
            done.add(u);
            for (Map.Entry<String, Integer> e : g.targets(u).entrySet()) {
                int d = dist.get(u) + e.getValue();
                if (d < dist.getOrDefault(e.getKey(), Integer.MAX_VALUE)) {
                    dist.put(e.getKey(), d);
                    prev.put(e.getKey(), u);
                }
            }
        }
        List<String> path = new ArrayList<>();
        if (!dist.containsKey(to)) {
            return path;
        }
        for (String at = to; at != null; at = prev.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    static void trip(Graph<String> g, String from, String to) {
        List<String> path = route(g, from, to);
        System.out.println("\n" + from + "  ->  " + to);
        if (path.isEmpty()) {
            System.out.println("  no route, you're taking a rickshaw");
            return;
        }
        System.out.println("  " + (path.size() - 1) + " stops: " + String.join(" > ", path));
    }

    public static void main(String[] args) {
        Graph<String> metro = new ConcreteVerticesGraph();
        addLine(metro, RED_LINE);
        addLine(metro, ORANGE_LINE);

        int edges = 0;
        for (String v : metro.vertices()) {
            edges += metro.targets(v).size();
        }
        System.out.println("Metro loaded: " + metro.vertices().size() + " stations, "
                + edges + " one-way links");

        for (String v : metro.vertices()) {
            if (metro.targets(v).size() > 2) {
                System.out.println("Interchange: " + v + " -> " + metro.targets(v).keySet());
            }
        }

        trip(metro, "Saddar", "NUST");
        trip(metro, "Pak Secretariat", "Airport");

        System.out.println("\n*** Faizabad closed (dharna) ***");
        metro.remove("Faizabad");
        trip(metro, "Saddar", "NUST");
        trip(metro, "Saddar", "Shamsabad");
        trip(metro, "IJP", "Airport");
    }
}
