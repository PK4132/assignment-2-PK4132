package builder.world;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WorldLoadExceptionTest {

    @Test
    public void testConstructor() {
        WorldLoadException exception = new WorldLoadException("Message");
        assertEquals("Message", exception.getMessage());
    }

    @Test
    public void testConstructorRow() {
        WorldLoadException exception = new WorldLoadException("Error", 5);
        String message = exception.getMessage();
        assertTrue(message.contains("Error"));
        assertTrue(message.contains("line 6"));
    }

    @Test
    public void testConstructorColumn() {
        WorldLoadException exception = new WorldLoadException("Error", 5, 5);
        String message = exception.getMessage();
        assertTrue(message.contains("Error"));
        assertTrue(message.contains("line 6"));
    }
}
