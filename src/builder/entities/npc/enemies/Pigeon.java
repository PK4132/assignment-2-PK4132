package builder.entities.npc.enemies;

import builder.GameState;
import builder.entities.npc.Expirable;
import builder.entities.resources.Cabbage;
import builder.entities.tiles.Tile;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;
import engine.timing.FixedTimer;

import java.util.Comparator;
import java.util.List;

/**
 * Pigeons will fly towards the closest cabbage in the world, if no cabbage exists,
 * they will fly back to their spawn. When the pigeon reaches a cabbage, it
 * steals the cabbage by removing it from the world. After successfully stealing a
 * cabbage, the pigeon returns to its spawn and removes itself from the world.
 */
public class Pigeon extends Enemy implements Expirable {

    private static final SpriteGroup art = SpriteGallery.pigeon;
    private FixedTimer lifespan = new FixedTimer(3000);

    /**
     * This is the constructor for the Pigeon Class
     * @param positionX - this is the x Coordinate where the pigeon spawns
     * @param positionY - this is the y Coordinate where the pigeon spawns
     * @param trackedTarget - this is the target of the pigeon.
     */
    public Pigeon(int positionX, int positionY, HasPosition trackedTarget) {
        super(positionX, positionY);
        this.setInitialSpawnX(positionX);
        this.setInitialSpawnY(positionY);
        this.setTrackedTarget(trackedTarget);
        this.setSpeed(1);
        this.setAttacking(true);
        this.setSprite(art.getSprite("default"));
    }

    /**
     * This is a private helper method to find the list of cabbages in the world.
     * @param game - the GameState of the game.
     * @return a list of tiles that have cabbages on them.
     */
    private List<Tile> findCabbages(GameState game) {
        return game.getWorld().tileSelector(tile ->
                tile.getStackedEntities().stream().anyMatch(Cabbage.class::isInstance));
    }

    /**
     * This method goes through all the tiles in the list and finds the closest one.
     * @param tiles - the list of tiles to go through
     * @return the closest tile.
     */
    private Tile findClosestTile(List<Tile> tiles) {
        return (tiles.stream()
                .min(Comparator.comparingInt(this::distanceFrom))
                .orElse(tiles.getFirst()));
    }

    /**
     * This marks the cabbage for removal on the designated Tile
     * @param tile - the Tile that the supposed cabbage should be on
     */
    private void removeCabbageOnTile(Tile tile) {
        tile.getStackedEntities().stream()
                .filter(Cabbage.class::isInstance)
                .map(Cabbage.class::cast)
                .forEach(cabbage -> {
                    cabbage.markForRemoval();
                    this.setAttacking(false);
                });
    }

    @Override
    public FixedTimer getLifespan() {
        return lifespan;
    }

    @Override
    public void setLifespan(FixedTimer timer) {
        this.lifespan = timer;
    }

    @Override
    public void tick(EngineState engine, GameState game) {
        super.tick(engine, game);
        final List<Tile> tiles = findCabbages(game);
        if (!this.isAttacking()) {
            returnToSpawn(engine, this.getSpawnX(), this.getSpawnY(), art);
        }
        this.move();
        if (this.isAttacking()) {
            if (this.getTrackedTarget() == null) {
                int middleCoordinate = engine.getDimensions().windowSize() / 2;
                changeDirection(middleCoordinate, middleCoordinate);
                changeSprite(middleCoordinate, art);
                return;
            }
            changeDirection(this.getTrackedTarget().getX(), this.getTrackedTarget().getY());
        }
        this.lifespan.tick();
        checkLifespan(this.lifespan);

        if (!tiles.isEmpty()) {
            Tile closestTile = this.findClosestTile(tiles);
            this.setTrackedTarget(closestTile);
            boolean withinRange = this.isClose(this.getTrackedTarget().getX(),
                    this.getTrackedTarget().getY(), engine);
            if (this.isAttacking() && withinRange) {
                this.removeCabbageOnTile(closestTile);
            }
        } else { // no cabbages to get
            this.setAttacking(false);
        }
    }
}
