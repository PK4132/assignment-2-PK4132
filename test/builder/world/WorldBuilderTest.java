package builder.world;

import builder.entities.tiles.Tile;
import engine.renderer.Dimensions;
import engine.renderer.TileGrid;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class WorldBuilderTest {
    private static final int SIZE = 800;
    private static final int TILE_SIZE = 25;
    private static final int TILES_PER_ROW = 32;
    private Dimensions dimensions = new TileGrid(TILE_SIZE, SIZE);


    @Test
    public void WrongNumberOfTiles() {
        StringBuilder invalidWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW - 1; i++) {
            for (int j = 0; j < TILES_PER_ROW - 10; j++) {
                invalidWorld.append('.');
            }
            if (i < TILES_PER_ROW - 11) {
                invalidWorld.append(System.lineSeparator());
            }
        }
        assertThrows(
                WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, invalidWorld.toString())
        );
    }

    @Test
    public void fromStringHasCorrectNumberOfLines() {
        StringBuilder validWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW; i++) {
            for (int j = 0; j < TILES_PER_ROW; j++) {
                validWorld.append('.');
            }
            if (i < TILES_PER_ROW - 1) {
                validWorld.append(System.lineSeparator());
            }

        }
    }

    @Test
    public void fromStringHasTooFewLines() {
        StringBuilder invalidWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW - 1; i++) {
            for (int j = 0; j < TILES_PER_ROW; j++) {
                invalidWorld.append('.');
            }
            if (i < TILES_PER_ROW - 2) {
                invalidWorld.append(System.lineSeparator());
            }
        }

        assertThrows(
                WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, invalidWorld.toString())
        );
    }

    @Test
    public void fromStringHasTooManyLines() {
        StringBuilder invalidWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW + 1; i++) {
            for (int j = 0; j < TILES_PER_ROW; j++) {
                invalidWorld.append('.');
            }
            if (i < TILES_PER_ROW) {
                invalidWorld.append(System.lineSeparator());
            }
        }

        assertThrows(
                WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, invalidWorld.toString())
        );
    }

    @Test
    public void testCorrectLineLength() {
        StringBuilder validWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW; i++) {
            for (int j = 0; j < TILES_PER_ROW; j++) {
                validWorld.append('.');
            }
            if (i < TILES_PER_ROW - 1) {
                validWorld.append(System.lineSeparator());
            }
        }
    }

    @Test
    public void testOneLineTooShort() {
        StringBuilder world = new StringBuilder();
        int newTilesPerRow = TILES_PER_ROW;
        for (int i = 0; i < newTilesPerRow; i++) {
            if (i == 5) {
                newTilesPerRow = 30;
            } else {
                newTilesPerRow = TILES_PER_ROW;
            }
            for (int j = 0; j < newTilesPerRow; j++) {
                world.append('.');
            }
            if (i < TILES_PER_ROW - 1) {
                world.append(System.lineSeparator());
            }
        }
        assertThrows(WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, world.toString()));
    }

    @Test
    public void testOneLineTooLong() {
        StringBuilder world = new StringBuilder();
        int newTilesPerRow = TILES_PER_ROW;
        for (int i = 0; i < newTilesPerRow; i++) {
            if (i == 5) {
                newTilesPerRow = 35;
            } else {
                newTilesPerRow = TILES_PER_ROW;
            }
            for (int j = 0; j < newTilesPerRow; j++) {
                world.append('.');
            }
            if (i < TILES_PER_ROW - 1) {
                world.append(System.lineSeparator());
            }
        }
        assertThrows(WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, world.toString()));
    }

    @Test
    public void InvalidSymbol_ThrowsException() {
        StringBuilder invalidWorld = new StringBuilder();
        for (int i = 0; i < TILES_PER_ROW; i++) {
            for (int j = 0; j < TILES_PER_ROW; j++) {
                if (i == 7 && j == 15) {
                    invalidWorld.append('?'); // Invalid symbol
                } else {
                    invalidWorld.append('.');
                }
            }
            if (i < TILES_PER_ROW - 1) {
                invalidWorld.append(System.lineSeparator());
            }
        }
       assertThrows(WorldLoadException.class,
                () -> WorldBuilder.fromString(dimensions, invalidWorld.toString()));
    }
}

