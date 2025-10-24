package builder.world;

import builder.entities.tiles.Dirt;
import builder.entities.tiles.Tile;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class BeanworldTest {
    private BeanWorld beanWorld;
    private static final int SIZE = 800;
    private static final int TILES_PER_ROW = 10;
    private static final Dimensions dimensions = new TileGrid(TILES_PER_ROW, SIZE);

    @Before
    public void setUp() {
        beanWorld = new BeanWorld();
    }

    @Test
    public void allTilesWorks() {
        Dirt dirt = new Dirt(10, 10);
        beanWorld.place(dirt);
        assertEquals(1, beanWorld.allTiles().size());
        assertTrue(beanWorld.allTiles().contains(dirt));
    }

    @Test
    public void testTileRenderSize() {
        Dirt dirt1 = new Dirt(10, 10);
        Dirt dirt2 = new Dirt(80, 80);
        beanWorld.place(dirt1);
        beanWorld.place(dirt2);
        int expectedListLength = dirt1.render().size() + dirt2.render().size();
        int actualListLength = beanWorld.render().size();
        assertEquals(expectedListLength, actualListLength);
    }

    @Test
    public void tilesAtPositionfindsTilesByCoordinates() {
        Dirt at = new Dirt(15, 25);
        beanWorld.place(at);
        List<Tile> found = beanWorld.tilesAtPosition(15, 25, dimensions);
        assertEquals(1, found.size());
        assertTrue(found.contains(at));

        List<Tile> notFound = beanWorld.tilesAtPosition(0, 0, dimensions);
        assertFalse(notFound.contains(at));
    }

}
