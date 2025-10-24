package builder.entities.npc.enemies;

import builder.GameState;
import builder.entities.npc.Expirable;
import builder.ui.SpriteGallery;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;
import engine.timing.FixedTimer;

/**
 * An eagle flies towards the player. When the eagle reaches the player, it will
 * steal 3 food from the player and return to spawn. Once it returns to spawn, it
 * removes itself from the world. If the eagle is removed from the world before it
 * reaches its spawn (e.g. is attacked by a bee) then it returns the stolen food to
 * the player.
 */
public class Eagle extends Enemy implements Expirable {
    private static final SpriteGroup art = SpriteGallery.eagle;
    private FixedTimer lifespan = new FixedTimer(5000);
    private int food = 0;
//    private final int positionX;
//    private final int positionY;

    /**
     * This is the constructor for Eagle.
     * @param x - is the horizontal spawn point of the eagle.
     * @param y - is the Vertical spawn point of the eagle.
     * @param trackedTarget - An entity of the given (x,y) position
     */
    public Eagle(int x, int y, HasPosition trackedTarget) {
        super(x, y);
        setInitialSpawnX(x);
        setInitialSpawnY(y);
//        this.positionX = x;
//        this.positionY = y;
        this.setAttacking(true);

        // derive direction based on where the eagle is and the initial target is
        int direction = 20;
        this.setDirection(direction);
        this.setSpeed(2);
        this.setTrackedTarget(trackedTarget);

        this.setSprite(art.getSprite("default"));
        changeDirection(trackedTarget.getX(), trackedTarget.getY());
    }

    /**
     * Accessor method for the integer amount of food.
     * @return the amount of food
     */
    public int getFood() {
        return food;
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
        final int playerX = game.getPlayer().getX();
        final int playerY = game.getPlayer().getY();
        super.tick(engine);
        this.lifespan.tick();
        checkLifespan(this.lifespan);
        //Attack logic checks whether it is close to the player and hasn't attacked before.
        if (isClose(playerX, playerY, engine)
                && this.isAttacking()) {
            //ask whether this is allowed
            game.getInventory().addFood(-3);
            this.food = 3;
            this.setAttacking(false);
            this.setSpeed(4);
        }
        this.move();
        if (this.isAttacking()) {
            attack(this.getTrackedTarget(), art);
        } else {
            returnToSpawn(engine, this.getSpawnX(), this.getSpawnY(), art);
        }
        if (this.isMarkedForRemoval() && !(isClose(this.getSpawnX(), this.getSpawnY(), engine))) {
            game.getInventory().addFood(this.food);
        }
    }
}
