package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * An implementation of Graph.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   AF(vertices) = a weighted directed graph whose vertices are the labels of
    //   the Vertex objects in vertices, and which has an edge s -> t with weight w
    //   whenever the vertex labeled s has target t with weight w
    // Representation invariant:
    //   vertices is non-null and has no null elements
    //   no two Vertex objects have the same label
    //   every target label of every vertex is the label of some vertex in vertices
    // Safety from rep exposure:
    //   vertices is private and final
    //   Vertex objects are mutable but never returned to clients
    //   vertices(), sources() and targets() return new collections built from
    //   immutable Strings and Integers

    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert labels.add(v.getLabel());
        }
        for (Vertex v : vertices) {
            assert labels.containsAll(v.getTargets().keySet());
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex can't be null");
        }
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        Vertex from = find(source);
        if (weight == 0) {
            return from == null ? 0 : from.setTarget(target, 0);
        }
        if (from == null) {
            from = new Vertex(source);
            vertices.add(from);
        }
        if (find(target) == null) {
            vertices.add(new Vertex(target));
        }
        int previous = from.setTarget(target, weight);
        checkRep();
        return previous;
    }

    @Override
    public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return v == null ? new HashMap<>() : v.getTargets();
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
        Map<String, Vertex> byLabel = new TreeMap<>();
        for (Vertex v : vertices) {
            byLabel.put(v.getLabel(), v);
        }
        StringBuilder sb = new StringBuilder("vertices: " + new TreeSet<>(byLabel.keySet()));
        for (Vertex v : byLabel.values()) {
            for (Map.Entry<String, Integer> t : new TreeMap<>(v.getTargets()).entrySet()) {
                sb.append("\n").append(v.getLabel()).append(" -> ")
                  .append(t.getKey()).append(" (").append(t.getValue()).append(")");
            }
        }
        return sb.toString();
    }
}

/**
 * Mutable vertex labeled with a String, which keeps track of its outgoing
 * weighted edges.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();

    // Abstraction function:
    //   AF(label, targets) = a vertex named label that has a directed edge to
    //   every key t in targets, with weight targets.get(t)
    // Representation invariant:
    //   label is non-null, targets has no null keys, every weight > 0
    // Safety from rep exposure:
    //   fields are private and final, label is an immutable String
    //   getTargets() returns a copy of the map, never the map itself

    /**
     * Make a vertex with no outgoing edges.
     *
     * @param label label of the vertex, not null
     * @throws IllegalArgumentException if label is null
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label can't be null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }

    /** @return label of this vertex */
    public String getLabel() {
        return label;
    }

    /**
     * @return map from each target label of this vertex to the weight of the
     *         edge to it; changing the map does not change this vertex
     */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }

    /**
     * Add, update or remove the edge from this vertex to target.
     *
     * @param target label of the target vertex, not null
     * @param weight new weight, or 0 to remove the edge; must be nonnegative
     * @return previous weight of the edge, or 0 if there was no such edge
     * @throws IllegalArgumentException if target is null or weight < 0
     */
    public int setTarget(String target, int weight) {
        if (target == null || weight < 0) {
            throw new IllegalArgumentException("invalid edge");
        }
        Integer previous = weight == 0 ? targets.remove(target) : targets.put(target, weight);
        checkRep();
        return previous == null ? 0 : previous;
    }

    /** @return this vertex as "label -> {t1=w1, t2=w2, ...}" with targets sorted */
    @Override
    public String toString() {
        return label + " -> " + new TreeMap<>(targets);
    }
}
