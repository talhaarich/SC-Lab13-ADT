package graph;

import static org.junit.Assert.*;

import java.util.Map;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // Testing strategy for ConcreteVerticesGraph.toString()
    //   empty graph, vertices with no edges, one edge, many edges
    //   edges added out of order (output is still sorted)

    @Test
    public void testToStringEmpty() {
        assertEquals("vertices: []", emptyInstance().toString());
    }

    @Test
    public void testToStringNoEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("b");
        graph.add("a");
        assertEquals("vertices: [a, b]", graph.toString());
    }

    @Test
    public void testToStringOneEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals("vertices: [a, b]\na -> b (5)", graph.toString());
    }

    @Test
    public void testToStringManyEdgesSorted() {
        Graph<String> graph = emptyInstance();
        graph.set("b", "c", 2);
        graph.set("a", "c", 4);
        graph.set("a", "b", 1);
        assertEquals("vertices: [a, b, c]\na -> b (1)\na -> c (4)\nb -> c (2)",
                graph.toString());
    }

    // Testing strategy for Vertex
    //   Vertex(label): valid label, null label
    //   getLabel(): returns the constructor label
    //   setTarget(target, weight):
    //     new target, existing target (update), weight = 0 (remove)
    //     weight = 0 for a missing target, weight < 0, null target
    //   getTargets(): no targets, many targets, changing the result does not
    //     change the vertex
    //   toString(): no targets, many targets

    @Test
    public void testVertexLabel() {
        assertEquals("a", new Vertex("a").getLabel());
        assertTrue(new Vertex("a").getTargets().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }

    @Test
    public void testVertexSetNewTarget() {
        Vertex v = new Vertex("a");
        assertEquals(0, v.setTarget("b", 4));
        assertEquals(Map.of("b", 4), v.getTargets());
    }

    @Test
    public void testVertexUpdateTarget() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 4);
        assertEquals(4, v.setTarget("b", 6));
        assertEquals(Map.of("b", 6), v.getTargets());
    }

    @Test
    public void testVertexRemoveTarget() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 4);
        v.setTarget("c", 1);
        assertEquals(4, v.setTarget("b", 0));
        assertEquals(Map.of("c", 1), v.getTargets());
    }

    @Test
    public void testVertexRemoveMissingTarget() {
        Vertex v = new Vertex("a");
        assertEquals(0, v.setTarget("b", 0));
        assertTrue(v.getTargets().isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNegativeWeight() {
        new Vertex("a").setTarget("b", -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testVertexNullTarget() {
        new Vertex("a").setTarget(null, 1);
    }

    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("a");
        v.setTarget("b", 2);
        v.getTargets().put("z", 9);
        assertEquals(Map.of("b", 2), v.getTargets());
    }

    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("a");
        assertEquals("a -> {}", v.toString());
        v.setTarget("c", 3);
        v.setTarget("b", 1);
        assertEquals("a -> {b=1, c=3}", v.toString());
    }
}
