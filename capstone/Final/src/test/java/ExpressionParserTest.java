import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionParserTest {
    @ParameterizedTest
    @CsvSource({
        "'2+3', 5", "'10-4', 6", "'4*7', 28", "'12/4', 3",
        "'2+3*4', 14", "'(2+3)*4', 20", "'-5+2', -3",
        "'2*-3', -6", "'0.1+0.2', 0.3", "' 3 + 4 ', 7",
        "'6÷2×3', 9", "'8−3', 5", "'8/2/2', 2",
        "'1/3', 0.3333333333333333", "'+.5', 0.5"
    })
    void bothEnginesCalculate(String expression, String expected) {
        BigDecimal answer = new BigDecimal(expected);
        assertEquals(0, answer.compareTo(new AppServer.ExpressionParser(expression).parse()));
        assertEquals(0, answer.compareTo(new NotesLogsApp.ExpressionParser(expression).parse()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "2+", "(2+3", "2+3)", "abc", "2.3.4", "3^6", "2 3"})
    void invalidExpressionsAreRejected(String expression) {
        assertThrows(IllegalArgumentException.class, () -> new AppServer.ExpressionParser(expression).parse());
        assertThrows(IllegalArgumentException.class, () -> new NotesLogsApp.ExpressionParser(expression).parse());
    }

    @Test
    void divisionByZeroIsRejected() {
        assertThrows(ArithmeticException.class, () -> new AppServer.ExpressionParser("1/0").parse());
        assertThrows(ArithmeticException.class, () -> new NotesLogsApp.ExpressionParser("1/0").parse());
    }

    @Test
    void jsonEscapesControlCharacters() {
        assertEquals("a\\tb\\r\\n\\\"\\\\\\u0001", AppServer.json("a\tb\r\n\"\\\u0001"));
    }
}
