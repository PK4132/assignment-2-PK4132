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
    private static final int UP_MIN = 230;
    private static final int UP_MAX = 310;
    private static final int DOWN_MIN = 40;
    private static final int DOWN_MAX = 140;
    private static final int RIGHT_MIN = 310;
    private static final int RIGHT_MAX = 40;
    private static final int LEFT_MIN = 140;
    private static final int LEFT_MAX = 230;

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

    /**
     * Getter method for the tracked target
     * @return the tracked target of the GuardBee.
     */
    public HasPosition getTrackedTarget() {
        return trackedTarget;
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
        boolean goingUp = (direction >= UP_MIN && direction < UP_MAX);
        boolean goingDown = (direction >= DOWN_MIN && direction < DOWN_MAX);
        boolean goingRight = (direction >= RIGHT_MIN || direction < RIGHT_MAX);
        boolean goingLeft = (direction >= LEFT_MIN && direction < LEFT_MAX);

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
                if (this.distanceFrom(enemy) < 300) {
                    // if a magpie is close enough to a bee it will lock onto it // TODO
                    changeDirection(enemy.getX(), enemy.getY());
                    changeSprite(enemy.getY(), art);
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
