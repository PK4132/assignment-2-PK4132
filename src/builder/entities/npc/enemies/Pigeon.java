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

    public Pigeon(int xCoordinate, int yCoordinate, HasPosition trackedTarget) {
        super(xCoordinate, yCoordinate);
        this.spawnX = xCoordinate;
        this.spawnY = yCoordinate;
        this.trackedTarget = trackedTarget;
        this.setSpeed(1);
        this.setSprite(art.getSprite("default"));
    }

    private List<Tile> findCabbages(GameState game) {
        return game.getWorld().tileSelector(tile ->
                tile.getStackedEntities().stream().anyMatch(Cabbage.class::isInstance));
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
        List<Tile> tiles = findCabbages(game);
        if (!this.attacking) {
            returnToSpawn(engine, this.spawnX, this.spawnY, art);
        }
        this.move();
        if (this.trackedTarget == null
                && this.attacking) {
            int middleCoordinate = engine.getDimensions().windowSize() / 2;
            changeDirection(middleCoordinate, middleCoordinate);
            changeSprite(trackedTarget.getY(), art);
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
