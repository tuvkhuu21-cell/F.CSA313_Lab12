package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    @Test
    void checkAllSequences() {
        String[] events = {
            "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
        };

        int checked = 0;
        int violations = 0;
        String firstCounterexample = null;

        for (int depth = 0, combinations = 1;
             depth <= 5; depth++, combinations *= 4) {

            for (int initial : new int[]{0, 1, 3}) {
                for (int sequence = 0; sequence < combinations; sequence++) {

                    GumballMachine m = new GumballMachine(initial);
                    List<String> path = new ArrayList<>();
                    int code = sequence;

                    for (int step = 0; step < depth; step++) {
                        int event = code % 4;
                        code /= 4;
                        path.add(events[event]);

                        switch (event) {
                            case 0 -> m.insertCoin();
                            case 1 -> m.ejectCoin();
                            case 2 -> m.turnCrank();
                            case 3 -> m.refill(2);
                        }
                    }

                    checked++;

                    List<String> broken = new ArrayList<>();

                    if (m.getGumballs() < 0)
                        broken.add("I1");

                    if ((m.getState() == SOLD_OUT)
                            != (m.getGumballs() == 0))
                        broken.add("I2");

                    if (m.hasCoin() != (m.getState() == READY))
                        broken.add("I3");

                    if (!broken.isEmpty()) {
                        violations++;

                        if (firstCounterexample == null) {
                            firstCounterexample =
                                "Initial gumballs: " + initial
                                + ", Sequence: " + path
                                + ", Violated: " + broken;
                        }
                    }
                }
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);
        System.out.println("Shortest counterexample: "
                + (firstCounterexample == null
                   ? "None" : firstCounterexample));

        assertEquals(4095, checked);
        assertEquals(0, violations, firstCounterexample);
    }
}

