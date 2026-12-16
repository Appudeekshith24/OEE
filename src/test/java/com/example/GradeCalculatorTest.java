package com.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class GradeCalculatorTest {

    @Test
    public void testCalculateTotal() {
        assertEquals(225,
            GradeCalculator.calculateTotal(75, 68, 82));
    }

    @Test
    public void testCalculateAverage() {
        assertEquals(75.0,
            GradeCalculator.calculateAverage(75, 68, 82), 0.001);
    }

    @Test
    public void testPass() {
        assertTrue(GradeCalculator.isPass(75));
    }

    @Test
    public void testFail() {
        assertFalse(GradeCalculator.isPass(35));
    }
}
