import greenfoot.*;

/**
 * Boss enemy - Bowser.
 *
 * Boss features:
 * - 64x64 placeholder image (2x Mario's size)
 * - Boss HP system
 * - Head-only hit detection
 * - Invincibility frames + flash when hit
 * - Simple left/right patrol
 * - Knockback through Mario's vertical velocity
 * - Self-removal when defeated
 *
 * Note: You still need to add Bowser to the world yourself, e.g. in MyWorld:
 *   addObject(new Bowser(), x, y);
 *
 * @version 1.1 (Mario integration)
 */
public class Bowser extends Actor
{
    // ===== Boss HP =====
    private int maxHP = 10;
    private int hp = 10;

    // ===== Invincibility so one stomp doesn't drain all HP =====
    private int invincibleTimer = 0;
    private static final int INVINCIBLE_DURATION = 30; // frames

    // ===== Simple patrol =====
    private int direction = -1;
    private int speed = 1;
    private int moveCounter = 0;

    // ===== Images =====
    private GreenfootImage normalImage;
    private GreenfootImage hurtImage;

    public Bowser()
    {
        // Placeholder is already 64x64 (2x Mario's 32x32)
        normalImage = new GreenfootImage("bowser_placeholder.png");
        setImage(normalImage);

        // Red flash version for when hit
        hurtImage = new GreenfootImage(normalImage);
        hurtImage.setColor(new Color(255, 0, 0, 120));
        hurtImage.fill();
    }

    public void act()
    {
        if (hp <= 0)
        {
            getWorld().removeObject(this);
            return;
        }

        // Flash while invincible
        if (invincibleTimer > 0)
        {
            invincibleTimer--;
            if (invincibleTimer % 6 < 3)
            {
                setImage(hurtImage);
            }
            else
            {
                setImage(normalImage);
            }
        }
        else
        {
            setImage(normalImage);
        }

        simplePatrol();
        checkHeadStomp();
    }

    /**
     * Simple left-right patrol so Bowser is not completely static.
     */
    private void simplePatrol()
    {
        moveCounter++;
        if (moveCounter > 60)
        {
            direction = -direction;
            moveCounter = 0;
        }

        int newX = getX() + (direction * speed);
        // Keep roughly on screen if the world is the locked boss arena
        if (newX > 40 && newX < 760)
        {
            setLocation(newX, getY());
        }
    }

    /**
     * A descending Mario can stomp Bowser's head and bounce upwards.
     * takeDamage() already prevents repeated damage during invincibility.
     */
    private void checkHeadStomp()
    {
        if (!isAlive())
        {
            return;
        }

        Mario mario = (Mario) getOneIntersectingObject(Mario.class);
        if (mario == null)
        {
            return;
        }

        if (mario.isTouchingBowserHead(this) && mario.isFalling())
        {
            takeDamage(1);
            mario.bounceFromBowser();
        }
    }

    /**
     * Reduce HP and start invincibility frames.
     */
    public void takeDamage(int amount)
    {
        if (invincibleTimer > 0)
        {
            return;
        }

        hp -= amount;
        if (hp < 0)
        {
            hp = 0;
        }

        invincibleTimer = INVINCIBLE_DURATION;

        if (hp <= 0)
        {
        }
    }

    // ===== Public helpers (useful for a future HP bar) =====
    public int getHP()
    {
        return hp;
    }

    public int getMaxHP()
    {
        return maxHP;
    }

    public boolean isAlive()
    {
        return hp > 0;
    }
}
