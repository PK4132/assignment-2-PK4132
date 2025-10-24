package builder.world;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class OverlayTest {
    @Test
    public void collectsLinesBetweenLabelAndEnd() throws IOException {
        String contents = ":testLabel:\n  First Line \nSecond Line\nend;\n:other:\nignore\nend;\n";
        List<String> section = OverlayBuilder.getSection("testLabel", contents);
        assertEquals(2, section.size());
        assertEquals("first line", section.get(0));
        assertEquals("second line", section.get(1));
    }
    @Test
    public void extractSpawnDetailsFromLineAndParsesValues() throws IOException {
        String line = "x:10 y:20 duration:30";
        SpawnerDetails details = OverlayBuilder.extractSpawnDetailsFromLine(line);
        assertNotNull(details);
        assertEquals(10, details.getX());
        assertEquals(20, details.getY());
        assertEquals(30, details.getDuration());

        String content = ":magpiespawner:\n" + line + "\nend;\n";
        List<SpawnerDetails> parsed = OverlayBuilder.getEnemySpawnDetailsFromString("magpiespawner", content);
        assertEquals(1, parsed.size());
        assertEquals(10, parsed.get(0).getX());
        assertEquals(20, parsed.get(0).getY());
        assertEquals(30, parsed.get(0).getDuration());
    }

    @Test
    public void extractPlayerDetailsFromLineAndParsesValues() throws IOException {
        String line = "x:5 y:6 coins:7 food:8";
        PlayerDetails pd = OverlayBuilder.extractPlayerDetailsFromLine(line);
        assertNotNull(pd);
        assertEquals(5, pd.getX());
        assertEquals(6, pd.getY());
        assertEquals(7, pd.getStartingCoins());
        assertEquals(8, pd.getStartingFood());

        String content = ":chickenFarmer:\n" + line + "\nend;\n";
        PlayerDetails fromFile = OverlayBuilder.getPlayerDetailsFromFile(content);
        assertNotNull(fromFile);
        assertEquals(5, fromFile.getX());
        assertEquals(6, fromFile.getY());
        assertEquals(7, fromFile.getStartingCoins());
        assertEquals(8, fromFile.getStartingFood());
    }

    @Test
    public void getCabbageSpawnDetailsFromString() throws IOException {
        String line = "x:3 y:4";
        String content = ":cabbages:\n" + line + "\nend;\n";
        List<CabbageDetails> cabbages = OverlayBuilder.getCabbageSpawnDetailsFromString(content);
        assertEquals(1, cabbages.size());
        assertEquals(3, cabbages.get(0).getX());
        assertEquals(4, cabbages.get(0).getY());
    }
}
