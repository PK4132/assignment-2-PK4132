package builder.entities.npc.spawners;

import builder.GameState;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Tile;
import engine.EngineState;

import java.util.List;

/**
 * This class is the spawner for the Pigeons. It spawns a new Pigeon whenever a set RepeatingTimer
 * is finished and if there are cabbages in the game.
 */
public class PigeonSpawner extends HelpSpawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.PIGEON_TIMER_INTERVAL;

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public PigeonSpawner(int x, int y) {
        this(x, y, DEFAULT_SPAWN_INTERVAL);
    }

    /**
     * This is the constructor for the PigeonSpawner
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner
     * @param duration - the time between spawning each pigeon.
     */
    public PigeonSpawner(int x, int y, int duration) {
        super(x, y, duration);
    }

    /**
     * Gets the default spawn interval for the Eagle Spawner
     * @return - the default spawn interval
     */
    public int getDefaultSpawnInterval() {
        return DEFAULT_SPAWN_INTERVAL;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.getTimer().tick();
        List<Tile> tiles = findCabbages(game);

        if (!tiles.isEmpty() && this.getTimer().isFinished()) {
            Tile closest = findClosestTile(tiles);
            game.getEnemies().setSpawnX(this.getX());
            game.getEnemies().setSpawnY(this.getY());
            game.getEnemies().getEnemyBirds().add(game.getEnemies().mkP(closest));
        }
    }

    @Override
    protected void spawn(GameState game) {
        // Not used for pigeons since they override tick()
    }

    /**
     * This is a helper method for finding Cabbages in the world. It does so by checking
     * each tile's stacked entities and checking if they're an instance of Cabbage.
     * @param game - the current state of the game
     * @return - a list of tiles with cabbages on them
     */
    private List<Tile> findCabbages(GameState game) {
        return game.getWorld().tileSelector(tile ->
                tile.getStackedEntities().stream().anyMatch(Cabbage.class::isInstance));
    }

    /**
     * Finds the closest tile to this spawner from a list of tiles
     * @param tiles - the list of tiles to search through
     * @return - the closest tile to this spawner
     */
    private Tile findClosestTile(List<Tile> tiles) {
        Tile closest = tiles.getFirst();
        int minDistance = distanceFrom(closest);
        for (Tile tile : tiles) {
            int distance = distanceFrom(tile);
            if (distance < minDistance) {
                minDistance = distance;
                closest = tile;
            }
        }
        return closest;
    }
}