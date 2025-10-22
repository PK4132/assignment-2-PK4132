package builder.entities.npc;

import builder.GameState;
import builder.Tickable;
import builder.entities.Interactable;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.Entity;
import engine.game.HasPosition;
import engine.timing.FixedTimer;

/**
 * NPC is a form of entity that is not controlled by the player.
 */
public class Npc extends Entity implements Interactable, Tickable, Directable {

    private int direction = 0;
    private double speed = 1;

    /**
     * This is the constructor for the NPC (inherited from Entity)
     * @param x - the horizontal coordinate of the NPC
     * @param y - the vertical coordinate of the NPC
     */
    public Npc(int x, int y) {
        super(x, y);
    }

    /**
     * Getter method for the NPC's speed
     * @return speed - double for the speed
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Setter method for the NPC's speed
     * @param speed - double for the speed
     */
    public void setSpeed(double speed) {
        this.speed = speed;
    }

    /**
     * Getter method for the NPC's direction
     * @return the NPC's direction
     */
    public int getDirection() {
        return this.direction;
    }

    /**
     * Setter method for the NPC's direction
     * @param direction - integer for the direction
     */
    public void setDirection(int direction) {
        this.direction = direction;
    }

    /**
     * Adjust the X and Y of {@link Npc}
     * */
    public void move() {
        final int deltaX = (int) Math.round(Math.cos(Math.toRadians(this.direction)) * this.speed);
        final int deltaY = (int) Math.round(Math.sin(Math.toRadians(this.direction)) * this.speed);
        this.setX(this.getX() + deltaX);
        this.setY(this.getY() + deltaY);
    }

    @Override
    public void tick(EngineState state) {
        this.move();
    }

    @Override
    public void tick(EngineState state, GameState game) {
        tick(state);
    }

    @Override
    public void interact(EngineState state, GameState game) {}

    /**
     * Return how far away this npc is from the given position
     *
     * @param position the position we are measuring to from this npcs position!
     * @return integer representation for how far apart they are
     */
    public int distanceFrom(HasPosition position) {
        int deltaX = position.getX() - this.getX();
        int deltaY = position.getY() - this.getY();
        return (int) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }

    /**
     * Return how far away this npc is from the given position
     *
     * @param positionX - x coordinate
     * @param positionY - y coordinate
     * @return integer representation for how far apart they are
     */
    public int distanceFrom(int positionX, int positionY) {
        int deltaX = positionX - this.getX();
        int deltaY = positionY - this.getY();
        return (int) Math.sqrt(deltaX * deltaX + deltaY * deltaY);
    }


    /**
     * Sets the direction depending on the position of a target.
     * @param targetX - the X coordinate of the target
     * @param targetY - the Y coordinate of the target
     */
    public void changeDirection(int targetX, int targetY) {
        double deltaX = (targetX - this.getX());
        double deltaY = (targetY - this.getY());
        this.setDirection((int) Math.toDegrees(Math.atan2(deltaY, deltaX)));
    }

    /**
     * The following function changes the NPC's Sprite depending on whether it is going up
     * @param targetY - the Y coordinate of the NPC's target
     * @param art - the SpriteGroup of the NPC
     */
    public void changeSprite(int targetY, SpriteGroup art) {
        if (targetY < this.getY()) {
            this.setSprite(art.getSprite("up"));
        } else {
            this.setSprite(art.getSprite("down"));
        }
    }

    /**
     * Returns a Boolean of whether an NPC is within a tile's distance of (x,y)
     * @param positionX - the horizontal coordinate of the target
     * @param positionY - the vertical coordinate of the target
     * @param engine - the EngineState of the game
     * @return whether the NPC is close to (x,y)
     */
    public boolean isClose(int positionX, int positionY, EngineState engine) {
        return (distanceFrom(positionX, positionY) < engine.getDimensions().tileSize());
    }

    /**
     * The following function returns the NPC to the spawn point (x,y)
     * @param engine - the EngineState of the game
     * @param spawnX - the horizontal coordinate of the spawn point
     * @param spawnY - the vertical coordinate of the spawn point
     * @param art - the SpriteGroup of the NPC
     */
    public void returnToSpawn(EngineState engine, int spawnX, int spawnY, SpriteGroup art) {
        changeDirection(spawnX, spawnY);
        changeSprite(spawnY, art);
        if (isClose(spawnX, spawnY, engine)) {
            this.markForRemoval();
        }
    }

    /**
     * Checks if the lifespan of the game is finished and whether the NPC should be removed.
     * @param lifespan - the lifespan timer of the NPC.
     */
    public void checkLifespan(FixedTimer lifespan) {
        if (lifespan.isFinished()) {
            this.markForRemoval();
        }
    }
}
