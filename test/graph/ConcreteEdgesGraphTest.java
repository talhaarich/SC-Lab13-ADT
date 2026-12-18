package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // Testing strategy for ConcreteEdgesGraph.toString()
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

    // Testing strategy for Edge
    //   Edge(source, target, weight):
    //     valid input, source = target
    //     null source, null target, weight = 0, weight < 0
    //   getSource(), getTarget(), getWeight(): return the constructor values
    //   toString(): "source -> target (weight)"

    @Test
    public void testEdgeObservers() {
        Edge edge = new Edge("a", "b", 3);
        assertEquals("a", edge.getSource());
        assertEquals("b", edge.getTarget());
        assertEquals(3, edge.getWeight());
    }

    @Test
    public void testEdgeSelfLoop() {
        Edge edge = new Edge("a", "a", 1);
        assertEquals("a", edge.getSource());
        assertEquals("a", edge.getTarget());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "b", 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("a", null, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeZeroWeight() {
        new Edge("a", "b", 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("a", "b", -2);
    }

    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (7)", new Edge("a", "b", 7).toString());
    }
}
