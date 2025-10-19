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

public class Magpie extends Enemy implements Expirable {

    private static final SpriteGroup art = SpriteGallery.magpie;
    private FixedTimer lifespan = new FixedTimer(10000);
    public HasPosition trackedTarget;
    public Boolean attacking;
    public int coins = 0;

    private RepeatingTimer directionalUpdateTimer = new RepeatingTimer(30);

    private final int spawnX;
    private final int spawnY;

    public Magpie(int xCoordinate, int yCoordinate, HasPosition trackedTarget) {
        super(xCoordinate, yCoordinate);
        this.spawnX = xCoordinate;
        this.spawnY = yCoordinate;
        this.trackedTarget = trackedTarget;
        this.setSprite(art.getSprite("down"));
        this.attacking = true;

        changeDirection(trackedTarget.getX(), trackedTarget.getY());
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
        final boolean hasHitPlayer =
                this.distanceFrom(player.getX(), player.getY()) < engine.getDimensions().tileSize();
        this.lifespan.tick();
        if (this.lifespan.isFinished()) {
            this.markForRemoval();
        }
        if (this.attacking) {
            changeDirection(trackedTarget.getX(), trackedTarget.getY());
            /** target is below */
            changeSprite(trackedTarget.getY(), art);
            //Added in the commented out stuff here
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
            changeDirection(this.spawnX, this.spawnY);
            changeSprite(this.spawnY, art);
            //Added out the commented in stuff here
            if (this.distanceFrom(spawnX, spawnY) < engine.getDimensions().tileSize()) {
                this.markForRemoval();
            }


        }
        this.move();
        this.directionalUpdateTimer.tick();
    }

    @Override
    public void interact(EngineState engine, GameState game) {}
}
