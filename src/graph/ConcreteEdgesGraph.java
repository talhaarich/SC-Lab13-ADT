package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * An implementation of Graph.
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices, edges) = a weighted directed graph whose vertices are the
    //   labels in vertices, and which has an edge s -> t with weight w for every
    //   e in edges where e.getSource() = s, e.getTarget() = t, e.getWeight() = w
    // Representation invariant:
    //   vertices and edges are non-null, no element is null
    //   every edge's source and target are in vertices
    //   no two edges have the same source and the same target
    //   every edge's weight > 0 (guaranteed by Edge)
    // Safety from rep exposure:
    //   both fields are private and final
    //   Edge and String are immutable, so edges can be shared safely
    //   vertices() returns an unmodifiable copy of the set
    //   sources() and targets() return new maps built on every call

    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null && edges != null;
        assert !vertices.contains(null);
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            assert e != null;
            assert vertices.contains(e.getSource()) && vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            for (int j = i + 1; j < edges.size(); j++) {
                Edge other = edges.get(j);
                assert !(e.getSource().equals(other.getSource())
                        && e.getTarget().equals(other.getTarget()));
            }
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex can't be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                int previous = e.getWeight();
                if (weight == 0) {
                    edges.remove(i);
                } else {
                    edges.set(i, new Edge(source, target, weight));
                }
                checkRep();
                return previous;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return 0;
    }

    @Override
    public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    /**
     * Get a readable view of this graph.
     *
     * @return "vertices: [v1, v2, ...]" with labels in sorted order, followed by
     *         one line per edge in the form "source -> target (weight)", edges
     *         sorted by source and then by target
     */
    @Override
    public String toString() {
        List<Edge> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparing(Edge::getSource).thenComparing(Edge::getTarget));
        StringBuilder sb = new StringBuilder("vertices: " + new TreeSet<>(vertices));
        for (Edge e : sorted) {
            sb.append("\n").append(e);
        }
        return sb.toString();
    }
}

/**
 * Immutable weighted directed edge between two vertices labeled with Strings.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   AF(source, target, weight) = a directed edge from vertex source to
    //   vertex target with weight weight
    // Representation invariant:
    //   source and target are non-null, weight > 0
    // Safety from rep exposure:
    //   all fields are private and final, String and int are immutable,
    //   and there are no mutators

    /**
     * Make a new edge.
     *
     * @param source label of the source vertex, not null
     * @param target label of the target vertex, not null
     * @param weight weight of the edge, must be positive
     * @throws IllegalArgumentException if source or target is null or weight <= 0
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null || weight <= 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null && target != null;
        assert weight > 0;
    }

    /** @return label of the source vertex */
    public String getSource() {
        return source;
    }

    /** @return label of the target vertex */
    public String getTarget() {
        return target;
    }

    /** @return weight of this edge */
    public int getWeight() {
        return weight;
    }

    /** @return this edge as "source -> target (weight)" */
    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
