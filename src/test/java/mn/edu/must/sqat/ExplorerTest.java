package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/** Хэсэг C: гүн 0..5 хүртэл БҮХ дарааллыг (iterative deepening) шалгах bounded model checker. */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] STARTS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            case 3 -> m.refill(2);
            default -> throw new IllegalArgumentException();
        }
    }

    static List<String> violations(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0)) v.add("I1");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) v.add("I2");
        if (m.hasCoin() != (m.getState() == State.READY)) v.add("I3");
        return v;
    }

    static String describe(int[] seq) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < seq.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(EVENTS[seq[i]]);
        }
        return sb.append("]").toString();
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0, nonEmpty = 0, bad = 0;
        String shortest = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int total = (int) Math.pow(EVENTS.length, depth);
            for (int start : STARTS) {
                for (int code = 0; code < total; code++) {
                    int[] seq = new int[depth];
                    for (int i = depth - 1, c = code; i >= 0; i--, c /= EVENTS.length) {
                        seq[i] = c % EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(start);
                    for (int e : seq) apply(m, e);
                    checked++;
                    if (depth > 0) nonEmpty++;

                    List<String> v = violations(m);
                    if (!v.isEmpty()) {
                        bad++;
                        if (shortest == null) {
                            shortest = "start=" + start + ", depth=" + depth + ", seq=" + describe(seq)
                                    + " -> state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ", violated=" + v;
                        }
                    }
                }
            }
        }

        System.out.println("=== Bounded model checker (depth 0.." + MAX_DEPTH + ", starts {0,1,3}) ===");
        System.out.println("Checked runs (incl. empty)   : " + checked);
        System.out.println("Checked non-empty sequences  : " + nonEmpty);
        System.out.println("Violating sequences          : " + bad);
        System.out.println("Shortest counterexample      : " + (shortest == null ? "none" : shortest));
        if (bad == 0) System.out.println("No violations up to depth " + MAX_DEPTH);

        assertEquals(0, bad, "Invariant violated. Shortest counterexample: " + shortest);
    }
}
