package builder.entities.npc;

import builder.GameState;
import builder.entities.npc.enemies.Enemy;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;
import engine.timing.FixedTimer;

/**
 * A highly trained Guard Bee... don't think about that too much. This is our projectile class,
 * basically a bullet.
 */
public class GuardBee extends Npc implements Expirable {
    private final int spawnX;
    private final int spawnY;
    private static final int SPEED = 2;
    private static final SpriteGroup art = SpriteGallery.bee;
    private FixedTimer lifespan = new FixedTimer(300);
    private final HasPosition trackedTarget;

    /**
     * This is the constructor of the GuardBee
     * @param positionX horizontal spawning position
     * @param positionY vertical spawning position
     * @param trackedTarget target with a position we want this to track
     */
    public GuardBee(int positionX, int positionY, HasPosition trackedTarget) {
        super(positionX, positionY);
        this.setSprite(art.getSprite("default"));
        this.trackedTarget = trackedTarget;

        this.spawnX = positionX;
        this.spawnY = positionY;

        changeDirection(trackedTarget.getX(), trackedTarget.getY());
        this.setSpeed(GuardBee.SPEED);
    }

    @Override
    public FixedTimer getLifespan() {
        return lifespan;
    }

    @Override
    public void setLifespan(FixedTimer timer) {
        this.lifespan = timer;
    }

    /**
     * This function just sets the sprite of the GuardBee depending on its direction.
     * If the angle is greater than 229 and less than 310, it will go up.
     * If the angle is greater than 39 and less than 140, it will go down.
     * If the angle is greater than 309 and less than 40, it will go right.
     * If the angle is greater than 139 and less than 230, it will go left.
     */
    public void updateArtBasedOnDirection() {
        int direction = this.getDirection();
        boolean goingUp = (direction >= 230 && direction < 310);
        boolean goingDown = (direction >= 40 && direction < 140);
        boolean goingRight = (direction >= 310 || direction < 40);
        boolean goingLeft = (direction >= 140 && direction < 230);

        if (goingDown) {
            this.setSprite(art.getSprite("down"));
        } else if (goingUp) {
            this.setSprite(art.getSprite("up"));
        } else if (goingRight) {
            this.setSprite(art.getSprite("right"));
        } else if (goingLeft) {
            this.setSprite(art.getSprite("left"));
        }
    }

    @Override
    public void tick(EngineState state, GameState game) {
        super.tick(state);
        this.move();

        if (this.trackedTarget == null) {
            changeDirection(this.spawnX, this.spawnY);
            return;
        }
        if (!game.getEnemies().getEnemyBirds().isEmpty()) {
            for (Enemy enemy : game.getEnemies().getEnemyBirds()) {
                if (this.distanceFrom(enemy)
                        < 300) { // if a magpie is close enough to a bee it will lock onto it // TODO
                    changeDirection(enemy.getX(), enemy.getY());
                    break;
                }
            }
            for (Enemy enemy : game.getEnemies().getEnemyBirds()) {
                if (isClose(enemy.getX(), enemy.getY(), state)) {
                    enemy.markForRemoval();
                    this.markForRemoval();
                }
            }
        } else {
            this.markForRemoval();
        }
        this.updateArtBasedOnDirection();
        lifespan.tick();
        checkLifespan(this.lifespan);
    }
}
