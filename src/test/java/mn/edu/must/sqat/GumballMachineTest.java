package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.*;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/** Хэсэг B: шилжилт бүрд НЭГ тест (13 шилжилт + эхлэлийн 2 + refill(n<=0)). */
class GumballMachineTest {

    private GumballMachine idle(int g) {
        GumballMachine m = new GumballMachine(g);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    private GumballMachine ready(int g) {
        GumballMachine m = idle(g);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        return m;
    }

    private GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    @Test void init_positive_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test void init_zero_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test void idle_insertCoin_goesToReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test void idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test void idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void idle_refill_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test void ready_insertCoin_ignored() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test void ready_ejectCoin_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test void ready_turnCrank_manyLeft_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test void ready_turnCrank_lastOne_goesToSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test void ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test void soldOut_insertCoin_rejected() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test void soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test void soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test void soldOut_refill_goesToIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    @Test void any_refillNonPositive_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---- Хэсэг D: регресс тест (checker-ийн сөрөг жишээ: start=1, [insertCoin, turnCrank]) ----
    @Test void regression_start1_insertCoin_turnCrank_coinConsumed() {
        GumballMachine m = new GumballMachine(1);
        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }
}
