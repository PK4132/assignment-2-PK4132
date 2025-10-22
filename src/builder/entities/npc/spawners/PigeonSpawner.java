package builder.entities.npc.spawners;

import builder.GameState;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Tile;

import engine.EngineState;
import engine.game.HasPosition;
import engine.timing.RepeatingTimer;
import engine.timing.TickTimer;

import java.util.List;

/**
 * This class is the spawner for the Pigeons. It spawns a new Pigeon whenever a set RepeatingTimer
 * is finished and if there are cabbages in the game.
 */
public class PigeonSpawner implements Spawner {
    private static final int DEFAULT_SPAWN_INTERVAL = SpawnerConstants.PIGEON_TIMER_INTERVAL;
    private int positionX = 0;
    private int positionY = 0;
    private final RepeatingTimer timer;

    /**
     * Another constructor which calls upon the first one but already has a constant timer interval
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner.
     */
    public PigeonSpawner(int x, int y, RepeatingTimer timer) {
        this.timer = timer;
        new PigeonSpawner(x, y, DEFAULT_SPAWN_INTERVAL);

    }
    /**
     * This is the constructor for the PigeonSpawner
     * @param x - the horizontal coordinate of the spawner
     * @param y - the vertical coordinate of the spawner
     * @param duration - the time between spawning each pigeon.
     */
    public PigeonSpawner(int x, int y, int duration) {
        this.positionX = x;
        this.positionY = y;
        this.timer = new RepeatingTimer(duration);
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

    @Override
    public TickTimer getTimer() {
        return this.timer;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.timer.tick();
        List<Tile> tiles = findCabbages(game);

        if (tiles.size() > 0) {
            int distance = this.distanceFrom(tiles.getFirst());
            Tile closest = tiles.getFirst();
            for (Tile tile : tiles) {
                if (this.distanceFrom(tile) < distance) {
                    closest = tile;
                }
            }

            if (this.getTimer().isFinished()) {
                game.getEnemies().setSpawnX(this.getX());
                game.getEnemies().setSpawnY(this.getY());
                game.getEnemies().getEnemyBirds().add(game.getEnemies().mkP(closest));
            }
        }
    }

    /**
     * Return how far away this npc is from the given position
     *
     * @param position the position we are measuring to from this npcs position!
     * @return integer representation for how far apart they are
     */
    public int distanceFrom(HasPosition position) {
        int deltaX = position.getX() - this.getX();
        int deltaY = position.getY() - this.getY();
        return (int) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }

    @Override
    public int getX() {
        return this.positionX;
    }

    @Override
    public void setX(int x) {
        this.positionX = x;
    }

    @Override
    public int getY() {
        return this.positionY;
    }

    @Override
    public void setY(int y) {
        this.positionY = y;
    }
}
