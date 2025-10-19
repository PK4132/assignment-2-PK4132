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

public class Pigeon extends Enemy implements Expirable {

    private static final SpriteGroup art = SpriteGallery.pigeon;
    private FixedTimer lifespan = new FixedTimer(3000);
    private HasPosition trackedTarget;
    public Boolean attacking = true;
    private int spawnX = 0;
    private int spawnY = 0;

    public Pigeon(int xCoordinate, int yCoordinate, HasPosition trackedTarget) {
        super(xCoordinate, yCoordinate);
        this.spawnX = xCoordinate;
        this.spawnY = yCoordinate;
        this.trackedTarget = trackedTarget;
        this.setSpeed(1);
        this.setSprite(art.getSprite("default"));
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
        List<Tile> tiles = game.getWorld().tileSelector(
                tile -> tile.getStackedEntities().stream().anyMatch(entity ->
                        entity instanceof  Cabbage));
        if (!this.attacking) {
            returnToSpawn(engine, this.spawnX, this.spawnY);
            changeSprite(this.spawnY, art);
        }
        this.move();
        if (this.trackedTarget == null
                && this.attacking) {
            // if the pigeon has no target, it should go to the center of
            // the screen if its hunting
            int middleCoordinate = (int) engine.getDimensions().windowSize() / 2;
            changeDirection(middleCoordinate, middleCoordinate);
            //Need to check this.
            if (trackedTarget.getY() > this.getY()) {
                this.setSprite(art.getSprite("down"));
            } else {
                this.setSprite(art.getSprite("up"));
            }
        }
        if (this.trackedTarget != null && this.attacking) {
            changeDirection(trackedTarget.getX(), trackedTarget.getY());
        }
        this.lifespan.tick();
        if (this.lifespan.isFinished()) {
            this.markForRemoval();
        }

        if (!tiles.isEmpty()) {
            Tile closestTile = tiles.stream()
                    .min(Comparator.comparingInt(this::distanceFrom)).
                    orElse(tiles.getFirst());

            this.trackedTarget = closestTile;
            boolean withinRange = this.distanceFrom(this.trackedTarget) <
                    engine.getDimensions().tileSize();
            if (this.attacking && withinRange) {
                closestTile.getStackedEntities().stream()
                        .filter(Cabbage.class::isInstance)
                        .map(Cabbage.class::cast)
                        .forEach(cabbage -> {
                            cabbage.markForRemoval();
                            this.attacking = false;
                        });
            }
        } else { // no cabbages to get
            this.attacking = false;
        }
    }
}
