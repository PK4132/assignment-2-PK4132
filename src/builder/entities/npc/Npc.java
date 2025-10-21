package builder.entities.npc;

import builder.GameState;
import builder.Tickable;
import builder.entities.Interactable;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.Entity;
import engine.game.HasPosition;
import engine.timing.FixedTimer;

public class Npc extends Entity implements Interactable, Tickable, Directable {

    private int direction = 0;
    private int speed = 1;

    public Npc(int x, int y) {
        super(x, y);
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getDirection() {
        return this.direction;
    }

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
        this.move();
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

    public void changeSprite(int targetY, SpriteGroup art) {
        if (targetY < this.getY()) {
            this.setSprite(art.getSprite("up"));
        } else {
            this.setSprite(art.getSprite("down"));
        }
    }

    public boolean isClose(int positionX, int positionY, EngineState engine) {
        return (distanceFrom(positionX, positionY) < engine.getDimensions().tileSize());
    }

    public void returnToSpawn(EngineState engine, int spawnX, int spawnY, SpriteGroup art) {
        changeDirection(spawnX, spawnY);
        changeSprite(spawnY, art);
        if (isClose(spawnX, spawnY, engine)) {
            this.markForRemoval();
        }
    }

    public void checkLifespan(FixedTimer lifespan) {
        if (lifespan.isFinished()) {
            this.markForRemoval();
        }
    }
}
