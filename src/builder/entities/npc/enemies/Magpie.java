package builder.entities.npc.enemies;

import builder.GameState;
import builder.entities.npc.Expirable;
import builder.player.Player;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;
import engine.timing.FixedTimer;
import engine.timing.RepeatingTimer;

/**
 * Magpies fly towards the player and attempt to steal a single coin once they reach
 * the player. After robbing the player, the magpies return to their spawn and
 * remove themselves from the world. If the magpie is removed before reaching
 * its spawn, it returns the coin to the player.
 */
public class Magpie extends Enemy implements Expirable {

    private static final SpriteGroup art = SpriteGallery.magpie;
    private FixedTimer lifespan = new FixedTimer(10000);
    private HasPosition trackedTarget;
    private Boolean attacking;
    private int coins = 0;

    private RepeatingTimer directionalUpdateTimer = new RepeatingTimer(30);

    private final int spawnX;
    private final int spawnY;

    /**
     * This is the constructor for the Magpie
     * @param positionX - the X coordinate of the Magpie
     * @param positionY - the Y coordinate of the Magpie
     * @param trackedTarget - the tracked target of the Magpie
     */
    public Magpie(int positionX, int positionY, HasPosition trackedTarget) {
        super(positionX, positionY);
        this.spawnX = positionX;
        this.spawnY = positionY;
        this.trackedTarget = trackedTarget;
        this.setSprite(art.getSprite("down"));
        this.attacking = true;

        changeDirection(trackedTarget.getX(), trackedTarget.getY());
    }

    /**
     Accessor method for target the Magpie is tracking.
     * @return the tracked target
     */
    public HasPosition getTrackedTarget() {
        return trackedTarget;
    }

    /**
     Accessor method for the boolean determining whether the magpie attacks
     * @return True or False whether Magpie is attacking or not.
     */
    public Boolean getAttacking() {
        return attacking;
    }

    /**
     Accessor method for the integer amount of coins.
     * @return the amount of coins
     */
    public int getCoins() {
        return coins;
    }

    /**
     * Setter method for the boolean determing whether the magpie attacks
     * @param attacking - the new boolean for whether the magpie attacks or not.
     */
    public void setAttacking(Boolean attacking) {
        this.attacking = attacking;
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
        Player player = game.getPlayer();
        final boolean hasHitPlayer = isClose(player.getX(), player.getY(), engine);
        this.lifespan.tick();
        checkLifespan(this.lifespan);
        if (this.attacking) {
            attack(trackedTarget, art);
            if (hasHitPlayer && game.getInventory().getCoins() > 0) {
                game.getInventory().addCoins(-1);
                this.coins += 1;
                this.attacking = false;
                this.setSpeed(2); // book it
            }
            if (isMarkedForRemoval()) {
                game.getInventory().addCoins(this.coins);
            }

        } else {
            returnToSpawn(engine, this.spawnX, this.spawnY, art);
        }
        this.move();
        this.directionalUpdateTimer.tick();
    }

    @Override
    public void interact(EngineState engine, GameState game) {}
}
