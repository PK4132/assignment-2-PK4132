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
    private HasPosition trackedTarget;
    private boolean attacking = true;
    private int spawnX = 0;
    private int spawnY = 0;
    private int food = 0;

    /**
     * This is the constructor for Eagle.
     * @param x - is the horizontal spawn point of the eagle.
     * @param y - is the Vertical spawn point of the eagle.
     * @param trackedTarget - An entity of the given (x,y) position
     */
    public Eagle(int x, int y, HasPosition trackedTarget) {
        super(x, y);
        this.spawnX = x;
        this.spawnY = y;

        // derive direction based on where the eagle is and the initial target is
        int direction = 20;
        this.setDirection(direction);
        this.setSpeed(2);
        this.trackedTarget = trackedTarget;

        this.setSprite(art.getSprite("default"));


        //Does literally the same where attacking or not.
        double deltaX = trackedTarget.getX() - this.getX();
        double deltaY = trackedTarget.getY() - this.getY();
        this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
//
//        if (attacking) {
//            double deltaX = trackedTarget.getX() - this.getX();
//            double deltaY = trackedTarget.getY() - this.getY();
//            this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
//        } else {
//            double deltaX = trackedTarget.getX() - this.getX();
//            double deltaY = trackedTarget.getY() - this.getY();
//            this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
//        }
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
        int playerX = game.getPlayer().getX();
        int playerY = game.getPlayer().getY();
        super.tick(engine);
        this.lifespan.tick();
        if (this.lifespan.isFinished()) {
            this.markForRemoval();
        }
        if ((this.distanceFrom(playerX,playerY)
                        < engine.getDimensions().tileSize())
                && this.attacking) {
            game.getInventory().addFood(-3);
            this.food = 3;
            this.attacking = false;
            //      if (game.getInventory().getFood() > 0) {
//            if (this.food == 0) {
//                game.getInventory().addFood(-3);
//                this.food = 3;
//            }
            this.setSpeed(4); // the eagle BOOKS it once it has the food
            //      }
        }
        if ((this.distanceFrom(this.spawnX, this.spawnY) < engine.getDimensions().tileSize())
                && !this.attacking) {
            this.markForRemoval();
        }
        this.move();
        //Has to be a better way to do this
        if (attacking) {
            double deltaX = trackedTarget.getX() - this.getX();
            double deltaY = trackedTarget.getY() - this.getY();
            this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
            if (deltaY > 0) {
                this.setSprite(art.getSprite("down"));
            } else {
                this.setSprite(art.getSprite("up"));
            }
        } else {
            double deltaX = this.spawnX - this.getX();
            double deltaY = this.spawnY - this.getY();
            this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
            if (this.spawnY < this.getY()) {
                this.setSprite(art.getSprite("up"));
            } else {
                this.setSprite(art.getSprite("down"));
            }
        }
        //If it gets attacked by Bees before it can make it back to spawn, you get the food back.
        if (this.isMarkedForRemoval()
                && this.distanceFrom(this.spawnX, this.spawnY)
                        > engine.getDimensions().tileSize()) {
            game.getInventory().addFood(this.food);
        }
    }
}
