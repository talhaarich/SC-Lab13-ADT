package graph;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.Result;
import org.junit.runner.manipulation.Filter;
import org.junit.runner.notification.Failure;

/**
 * Plants one bug at a time into ConcreteEdgesGraph and checks whether
 * GraphInstanceTest notices. Run as a Java Application.
 */
public class BugHunt {

    /** GraphInstanceTest pointed at whichever graph is currently on trial. */
    public static class OnTrial extends GraphInstanceTest {
        static Supplier<Graph<String>> current;

        @Override
        public Graph<String> emptyInstance() {
            return current.get();
        }
    }

    static void hunt(String bug, Supplier<Graph<String>> graph) {
        OnTrial.current = graph;
        Request tests = Request.aClass(OnTrial.class).filterWith(new Filter() {
            @Override
            public boolean shouldRun(Description d) {
                return !"testAssertionsEnabled".equals(d.getMethodName());
            }

            @Override
            public String describe() {
                return "skip the -ea check";
            }
        });
        Result r = new JUnitCore().run(tests);
        List<String> caughtBy = new ArrayList<>();
        for (Failure f : r.getFailures()) {
            caughtBy.add(f.getDescription().getMethodName());
        }
        System.out.printf("%-45s %s%n", bug, caughtBy.isEmpty()
                ? "all " + r.getRunCount() + " tests pass"
                : "CAUGHT by " + caughtBy);
    }

    public static void main(String[] args) {
        System.out.printf("%-45s %s%n%n", "Planted bug", "What GraphInstanceTest says");
        hunt("No bug (real ConcreteEdgesGraph)", ConcreteEdgesGraph::new);

        hunt("Edges secretly go both ways", () -> new ConcreteEdgesGraph() {
            @Override
            public int set(String s, String t, int w) {
                if (!s.equals(t)) {
                    super.set(t, s, w);
                }
                return super.set(s, t, w);
            }
        });

        hunt("set() returns new weight, not old one", () -> new ConcreteEdgesGraph() {
            @Override
            public int set(String s, String t, int w) {
                int old = super.set(s, t, w);
                return w == 0 ? old : w;
            }
        });

        hunt("set(a, b, 0) adds a and b anyway", () -> new ConcreteEdgesGraph() {
            @Override
            public int set(String s, String t, int w) {
                add(s);
                add(t);
                return super.set(s, t, w);
            }
        });

        hunt("remove() always says true", () -> new ConcreteEdgesGraph() {
            @Override
            public boolean remove(String v) {
                super.remove(v);
                return true;
            }
        });

        hunt("vertices() forgets lonely vertices", () -> new ConcreteEdgesGraph() {
            @Override
            public Set<String> vertices() {
                Set<String> all = new java.util.HashSet<>(super.vertices());
                all.removeIf(v -> sources(v).isEmpty() && targets(v).isEmpty());
                return all;
            }
        });

        hunt("add() refuses labels with a dash", () -> new ConcreteEdgesGraph() {
            @Override
            public boolean add(String v) {
                return !v.contains("-") && super.add(v);
            }
        });
    }
}
