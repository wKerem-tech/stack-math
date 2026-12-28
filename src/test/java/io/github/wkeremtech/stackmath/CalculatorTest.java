package io.github.wkeremtech.stackmath;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CalculatorTest {
    private static void is(String expected, String text) {
        assertEquals(expected, Calculator.show(Calculator.solve(text, 7)), text);
    }

    private static void fails(String key, String text) {
        assertEquals(key, assertThrows(Calculator.Problem.class, () -> Calculator.solve(text, 0), text).key, text);
    }

    @Test
    void knowsTheUsualRules() {
        is("773", "12*64+5");
        is("14", "2 + 3 * 4");
        is("20", "(2 + 3) * 4");
        is("512", "2^3^2");
        is("-9", "-3^2");
        is("0.125", "2^-3");
        is("0.3", "0.1+0.2");
        is("1.5", "1,5");
        is("2", "17 % 5");
    }

    @Test
    void knowsMinecraftUnits() {
        is("204", "3s+12");
        is("1728", "1b");
        is("384", "2b/9");
        is("3456", "1c");
        is("2500", "10k/4");
        is("256", "(3+1)s");
        is("14", "ans*2");
    }

    @Test
    void explainsWhatIsWrong() {
        fails("zero", "5/0");
        fails("open", "(5+1");
        fails("bad", "5 apples");
        fails("bad", "5+");
        fails("bad", "1.2.3");
        fails("big", "9^999");
        fails("big", "-".repeat(500) + "1");
    }
}
