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
    private HasPosition trackedTarget;
    private Boolean attacking = true;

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
        this.trackedTarget = trackedTarget;
        this.setSpeed(1);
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
     * Accessor method for the boolean determining whether the pigeon attacks
     * @return True or False whether Pigeon is attacking or not.
     */
    public Boolean getAttacking() {
        return attacking;
    }

    /**
     * Setter method for the boolean determing whether the pigeon attacks
     * @param attacking - the new boolean for whether the pigeon attacks or not.
     */
    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    /**
     * This returns the pigeon's target
     * @return trackedTarget - the pigeon's target.
     */
    public HasPosition getTrackedTarget() {
        return trackedTarget;
    }

    private Tile findClosestTile(List<Tile> tiles) {
        return (tiles.stream()
                .min(Comparator.comparingInt(this::distanceFrom))
                .orElse(tiles.getFirst()));
    }

    private void removeCabbageOnTile(Tile tile) {
        tile.getStackedEntities().stream()
                .filter(Cabbage.class::isInstance)
                .map(Cabbage.class::cast)
                .forEach(cabbage -> {
                    cabbage.markForRemoval();
                    this.attacking = false;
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
        if (!this.attacking) {
            returnToSpawn(engine, this.getSpawnX(), this.getSpawnY(), art);
        }
        this.move();
        if (this.attacking) {
            if (this.trackedTarget == null) {
                int middleCoordinate = engine.getDimensions().windowSize() / 2;
                changeDirection(middleCoordinate, middleCoordinate);
                changeSprite(trackedTarget.getY(), art);
            }
            changeDirection(trackedTarget.getX(), trackedTarget.getY());
        }
        this.lifespan.tick();
        checkLifespan(this.lifespan);

        if (!tiles.isEmpty()) {
            Tile closestTile = this.findClosestTile(tiles);
            this.trackedTarget = closestTile;
            boolean withinRange = this.isClose(trackedTarget.getX(), trackedTarget.getY(), engine);
            if (this.attacking && withinRange) {
                this.removeCabbageOnTile(closestTile);
            }
        } else { // no cabbages to get
            this.attacking = false;
        }
    }
}
