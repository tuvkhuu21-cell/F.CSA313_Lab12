package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    // Эхлэлийн төлөвүүд

    @Test
    void initialState_idle() {
        GumballMachine m = new GumballMachine(3);

        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void initialState_soldOut() {
        GumballMachine m = new GumballMachine(0);

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    // IDLE төлөвийн 4 шилжилт

    @Test
    void idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_ejectCoin_staysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_turnCrank_staysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertFalse(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // READY төлөвийн 5 шилжилт

    @Test
    void ready_insertCoin_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertFalse(m.insertCoin());
        assertEquals(READY, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_ejectCoin_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.ejectCoin());
        assertEquals(IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void ready_turnCrank_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_toSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();

        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();

        assertTrue(m.refill(2));
        assertEquals(READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // SOLD_OUT төлөвийн 4 шилжилт

    @Test
    void soldOut_insertCoin_staysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.insertCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_ejectCoin_staysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.ejectCoin());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_turnCrank_staysSoldOut() {
        GumballMachine m = new GumballMachine(0);

        assertFalse(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_toIdle() {
        GumballMachine m = new GumballMachine(0);

        assertTrue(m.refill(2));
        assertEquals(IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // Хүчингүй refill үйлдэл

    @Test
    void refill_nonPositive_noChange() {
        GumballMachine idle = new GumballMachine(3);
        GumballMachine ready = new GumballMachine(3);
        GumballMachine soldOut = new GumballMachine(0);

        ready.insertCoin();

        for (int n : new int[]{0, -1}) {
            assertFalse(idle.refill(n));
            assertEquals(IDLE, idle.getState());
            assertEquals(3, idle.getGumballs());
            assertEquals(0, idle.getDispensed());
            assertFalse(idle.hasCoin());

            assertFalse(ready.refill(n));
            assertEquals(READY, ready.getState());
            assertEquals(3, ready.getGumballs());
            assertEquals(0, ready.getDispensed());
            assertTrue(ready.hasCoin());

            assertFalse(soldOut.refill(n));
            assertEquals(SOLD_OUT, soldOut.getState());
            assertEquals(0, soldOut.getGumballs());
            assertEquals(0, soldOut.getDispensed());
            assertFalse(soldOut.hasCoin());
        }
    }
        // D1: Сөрөг жишээнд суурилсан регресс тест

    @Test
    void regression_lastGumball_clearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());

        assertFalse(m.hasCoin(),
                "I3: SOLD_OUT төлөвт зоос үлдэх ёсгүй");
    }
}
