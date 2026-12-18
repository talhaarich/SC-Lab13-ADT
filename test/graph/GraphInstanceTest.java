package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 */
public abstract class GraphInstanceTest {

    // Testing strategy
    //   add(vertex):
    //     vertex is new, vertex is already in the graph
    //     graph has 0, 1, many vertices
    //   set(source, target, weight):
    //     weight > 0, weight = 0
    //     edge already exists, edge does not exist
    //     source/target already in the graph or not
    //     source = target (self loop), source != target
    //   remove(vertex):
    //     vertex in the graph or not
    //     vertex has no edges, outgoing edges, incoming edges
    //   vertices():
    //     graph has 0, 1, many vertices
    //     changing the returned set does not change the graph
    //   sources(target), targets(source):
    //     0, 1, many edges
    //     vertex not in the graph
    //     changing the returned map does not change the graph

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // add()

    @Test
    public void testAddNewVertex() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertEquals(Set.of("a"), graph.vertices());
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse(graph.add("a"));
        assertEquals(Set.of("a"), graph.vertices());
    }

    @Test
    public void testAddManyVertices() {
        Graph<String> graph = emptyInstance();
        assertTrue(graph.add("a"));
        assertTrue(graph.add("b"));
        assertTrue(graph.add("c"));
        assertEquals(Set.of("a", "b", "c"), graph.vertices());
    }

    // set()

    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 5));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals(Map.of("b", 5), graph.targets("a"));
        assertEquals(Map.of("a", 5), graph.sources("b"));
    }

    @Test
    public void testSetNewEdgeExistingVertices() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertEquals(0, graph.set("a", "b", 2));
        assertEquals(Set.of("a", "b"), graph.vertices());
        assertEquals(Map.of("b", 2), graph.targets("a"));
    }

    @Test
    public void testSetUpdatesWeight() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals(5, graph.set("a", "b", 7));
        assertEquals(Map.of("b", 7), graph.targets("a"));
        assertEquals(Map.of("a", 7), graph.sources("b"));
    }

    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 5);
        assertEquals(5, graph.set("a", "b", 0));
        assertTrue(graph.targets("a").isEmpty());
        assertTrue(graph.sources("b").isEmpty());
        assertEquals(Set.of("a", "b"), graph.vertices());
    }

    @Test
    public void testSetZeroNoEdge() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "b", 0));
        assertEquals(Collections.emptySet(), graph.vertices());
    }

    @Test
    public void testSetIsDirected() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 3);
        assertTrue(graph.targets("b").isEmpty());
        assertTrue(graph.sources("a").isEmpty());
        assertEquals(0, graph.set("b", "a", 4));
        assertEquals(Map.of("b", 3), graph.targets("a"));
        assertEquals(Map.of("a", 4), graph.targets("b"));
    }

    @Test
    public void testSetSelfLoop() {
        Graph<String> graph = emptyInstance();
        assertEquals(0, graph.set("a", "a", 2));
        assertEquals(Set.of("a"), graph.vertices());
        assertEquals(Map.of("a", 2), graph.targets("a"));
        assertEquals(Map.of("a", 2), graph.sources("a"));
    }

    // remove()

    @Test
    public void testRemoveMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertFalse(graph.remove("x"));
        assertEquals(Set.of("a"), graph.vertices());
    }

    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        graph.add("b");
        assertTrue(graph.remove("a"));
        assertEquals(Set.of("b"), graph.vertices());
    }

    @Test
    public void testRemoveVertexRemovesItsEdges() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("b", "c", 2);
        graph.set("c", "a", 3);
        assertTrue(graph.remove("b"));
        assertEquals(Set.of("a", "c"), graph.vertices());
        assertTrue(graph.targets("a").isEmpty());
        assertTrue(graph.sources("c").isEmpty());
        assertEquals(Map.of("a", 3), graph.targets("c"));
        assertEquals(Map.of("c", 3), graph.sources("a"));
    }

    // vertices()

    @Test
    public void testVerticesCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        Set<String> vertices = graph.vertices();
        try {
            vertices.add("z");
            vertices.remove("a");
        } catch (UnsupportedOperationException e) {
            // unmodifiable set is fine too
        }
        assertEquals(Set.of("a"), graph.vertices());
    }

    // sources() and targets()

    @Test
    public void testSourcesMany() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "c", 1);
        graph.set("b", "c", 2);
        graph.set("c", "d", 3);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("a", 1);
        expected.put("b", 2);
        assertEquals(expected, graph.sources("c"));
    }

    @Test
    public void testTargetsMany() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        graph.set("a", "c", 2);
        graph.set("d", "a", 3);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("b", 1);
        expected.put("c", 2);
        assertEquals(expected, graph.targets("a"));
    }

    @Test
    public void testSourcesTargetsNoEdges() {
        Graph<String> graph = emptyInstance();
        graph.add("a");
        assertTrue(graph.sources("a").isEmpty());
        assertTrue(graph.targets("a").isEmpty());
    }

    @Test
    public void testSourcesTargetsMissingVertex() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        assertTrue(graph.sources("x").isEmpty());
        assertTrue(graph.targets("x").isEmpty());
    }

    @Test
    public void testReturnedMapsCannotModifyGraph() {
        Graph<String> graph = emptyInstance();
        graph.set("a", "b", 1);
        try {
            graph.targets("a").put("z", 9);
            graph.sources("b").clear();
        } catch (UnsupportedOperationException e) {
            // unmodifiable map is fine too
        }
        assertEquals(Map.of("b", 1), graph.targets("a"));
        assertEquals(Map.of("a", 1), graph.sources("b"));
        assertEquals(Set.of("a", "b"), graph.vertices());
    }
}
