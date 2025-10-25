package builder.entities.npc.enemies;

import builder.GameState;
import builder.entities.npc.Npc;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;

/**
 * This is the class of the Enemies.
 */
public class Enemy extends Npc {
    private int initialSpawnX;
    private int initialSpawnY;
    private boolean attacking = true;
    private HasPosition trackedTarget;

    /**
     * This is the constructor of the enemy
     * @param x - the horizontal coordinate of the enemy
     * @param y - the vertical coordinate of the enemy
     */
    public Enemy(int x, int y) {
        super(x, y);
    }

    /**
     * Getter method for trackedTarget
     * @return trackedTarget
     */
    public HasPosition getTrackedTarget() {
        return trackedTarget;
    }

    /**
     * Setter method for trackedTarget
     * @param trackedTarget - the new trackedTarget
     */
    public void setTrackedTarget(HasPosition trackedTarget) {
        this.trackedTarget = trackedTarget;
    }

    /**
     * Getter method for attacking
     * @return - the attacking boolean
     */
    public boolean isAttacking() {
        return attacking;
    }

    /**
     * Setter method for attacking
     * @param attacking - the new attacking boolean
     */
    public void setAttacking(boolean attacking) {
        this.attacking = attacking;
    }

    /**
     * Getter method of SpawnX
     * @return spawnX
     */
    public int getSpawnX() {
        return initialSpawnX;
    }

    /**
     * Getter method of SpawnY
     * @return spawnY
     */
    public int getSpawnY() {
        return initialSpawnY;
    }

    /**
     * Setter method for SpawnX
     * @param initialSpawnX - the new SpawnX must be positive
     * <p>
     *    initialSpawnX >= 0
     * </p>
     */
    public void setInitialSpawnX(int initialSpawnX) {
        if (initialSpawnX < 0) {
            throw new IllegalArgumentException("Cannot have a negative value");
        }
        this.initialSpawnX = initialSpawnX;
    }

    /**
     * Setter method for SpawnY
     * @param initialSpawnY - the new SpawnY
     * <p>
     *    initialSpawnY >= 0
     * </p>
     */
    public void setInitialSpawnY(int initialSpawnY) {
        if (initialSpawnY < 0) {
            throw new IllegalArgumentException("Cannot have a negative value");
        }
        this.initialSpawnY = initialSpawnY;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        super.tick(state, game);
    }

    /**
     * This function uses the attack code for the enemy and targets an Entity
     * @param trackedTarget - the target it is tracking
     * @param art - the SpriteGroup of the enemy
     */
    public void attack(HasPosition trackedTarget, SpriteGroup art) {
        changeDirection(trackedTarget.getX(), trackedTarget.getY());
        changeSprite(trackedTarget.getY(), art);
    }
}
