package redactedrice.universalrandomizer.condition;


import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ComparisonTests {
    @Test
    void getSymbol() {
        assertEquals("==", Comparison.EQUAL.getSymbol());
        assertEquals("!=", Comparison.NOT_EQUAL.getSymbol());
        assertEquals(">", Comparison.GREATER_THAN.getSymbol());
        assertEquals("<", Comparison.LESS_THAN.getSymbol());
        assertEquals(">=", Comparison.GREATER_THAN_OR_EQUAL.getSymbol());
        assertEquals("<=", Comparison.LESS_THAN_OR_EQUAL.getSymbol());
    }
}
