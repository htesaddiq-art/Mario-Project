import greenfoot.*;

/**
 * Boss Bowser
 * V2
 * Gravity + stands on tiles.
 * Added sprites for looking left and right, resting and standing.
 * Patrols full camera locked boss arena.
 * Added random jumps to reach platforms.
 * Rests only after a real landing from a successful jump.
 * Images: bowser_walk_left/right.png, bowser_rest.png, bowser_stand.png
 */
public class Bowser extends Actor
{
    private int maxHP = 10;
    private int hp = 10;

    private int invincibleTimer = 0;
    private static final int INVINCIBLE_DURATION = 30;

    // Physics
    private int verticalVelocity = 0;
    private int gravity = 1;
    private int jumpStrength = -18;
    private boolean onGround = false;

    // Jump and rest tracking
    private boolean inJump = false;       // false while on ground.
    private int airFrames = 0;            // how long bowser is off ground.
    private static final int MIN_AIR_FRAMES = 8;  // must be in air for 8 frames to count as successful jump

    private int direction = -1;
    private int speed = 3;
    private static final int ARENA_LEFT  = 32;
    private static final int ARENA_RIGHT = 768;

    private static final int JUMP_INTERVAL = 100;
    private int jumpTimer = 0;
    private static final int REST_DURATION = 70;
    private int restTimer = 0;

    private static final int STATE_PATROL = 0;
    private static final int STATE_REST   = 1;
    private int state = STATE_PATROL;

    private GreenfootImage imgWalkLeft;
    private GreenfootImage imgWalkRight;
    private GreenfootImage imgRest;
    private GreenfootImage imgHurt;

    public Bowser()
    {
        // V2 new images implemented
        imgWalkLeft  = loadImage("bowser_walk_left.png");
        imgWalkRight = loadImage("bowser_walk_right.png");
        imgRest      = loadImage("bowser_rest.png");

        imgHurt = new GreenfootImage(imgWalkRight);
        imgHurt.setColor(new Color(255, 0, 0, 120));
        imgHurt.fill();

        setImage(imgWalkRight);
        jumpTimer = JUMP_INTERVAL / 2;
    }

    private GreenfootImage loadImage(String file)
    {
        try
        {
            GreenfootImage img = new GreenfootImage(file);
            if (img.getWidth() > 1) return img;
        }
        catch (Exception e) { }
        try
        {
            return new GreenfootImage("bowser_stand.png");
        }
        catch (Exception e2)
        {
            GreenfootImage fallback = new GreenfootImage(64, 64);
            fallback.setColor(new Color(34, 139, 34));
            fallback.fill();
            return fallback;
        }
    }

    public void act()
    {
        if (hp <= 0)
        {
            getWorld().removeObject(this);
            return;
        }

        if (invincibleTimer > 0)
        {
            invincibleTimer--;
        }

        applyGravity();
        boolean groundedNow = checkGround();

        // Tracks air time while jumping
        if (!groundedNow)
        {
            airFrames++;
        }

        // Landed from a successful jump 
        if (groundedNow && inJump && airFrames >= MIN_AIR_FRAMES)
        {
            inJump = false;
            airFrames = 0;
            state = STATE_REST;
            restTimer = REST_DURATION;
        }
        else if (groundedNow && inJump && airFrames < MIN_AIR_FRAMES)
        {
            // When jump failed, allows another try
            inJump = false;
            airFrames = 0;
        }

        onGround = groundedNow;

        if (state == STATE_REST)
        {
            restTimer--;
            if (restTimer <= 0)
            {
                state = STATE_PATROL;
            }
        }
        else
        {
            // Only walks while on the ground
            if (onGround)
            {
                doPatrol();
            }
            else
            {
                // Keep horizontal movement in the air so he can land on platforms
                moveInAir();
            }

            jumpTimer--;
            if (jumpTimer <= 0 && onGround && !inJump)
            {
                startJump();
                jumpTimer = JUMP_INTERVAL;
            }
        }

        checkHeadStomp();
        updateImage();
    }

    private void startJump()
    {
        // Pushes Bowser up 4 tiles so boss isnt overlapping ground tile and the jump isnt cancelled
        setLocation(getX(), getY() - 4);
        verticalVelocity = jumpStrength;
        onGround = false;
        inJump = true;
        airFrames = 0;
    }

    private void moveInAir()
    {
        int newX = getX() + (direction * speed);
        if (newX <= ARENA_LEFT || newX >= ARENA_RIGHT)
        {
            direction = -direction;
            newX = getX() + (direction * speed);
        }
        setLocation(newX, getY());
        // lets bowser move horizontally and let gravity control Y motion
        if (isTouching(Tile.class))
        {
            setLocation(getX() - direction * speed, getY());
            direction = -direction; // if Bowser hits solid tile turn around.
        }
    }

    private void doPatrol()
    {
        int newX = getX() + (direction * speed);
        if (newX <= ARENA_LEFT || newX >= ARENA_RIGHT)
        {
            direction = -direction;
            newX = getX() + (direction * speed); // stops Bowser from going beyond locked camera area.
        }
        setLocation(newX, getY());
        if (isTouching(Tile.class) && !standingOnTileOnly())
        {
            setLocation(getX() - direction * speed, getY());
            direction = -direction;
        }
    }

    private void applyGravity()
    {
        verticalVelocity += gravity;
        if (verticalVelocity > 16)
        {
            verticalVelocity = 16;
        }

        int dir = Integer.signum(verticalVelocity);
        if (dir == 0)
        {
            return;
        }

        for (int i = 0; i < Math.abs(verticalVelocity); i++)
        {
            setLocation(getX(), getY() + dir);
            if (isTouching(Tile.class))
            {
                setLocation(getX(), getY() - dir);
                verticalVelocity = 0;
                break; //Gravity that stops when hitting a solid tile.
            }
        }
    }

    private boolean checkGround()
    {
        int originalY = getY();
        setLocation(getX(), originalY + 1);
        boolean touching = isTouching(Tile.class);
        setLocation(getX(), originalY);
        return touching;
    }

    private boolean standingOnTileOnly()
    {
        int originalY = getY();
        setLocation(getX(), originalY + 2);
        boolean below = isTouching(Tile.class);
        setLocation(getX(), originalY);
        return below;
    }

    private void checkHeadStomp()
    {
        if (invincibleTimer > 0)
        {
            return;
        }

        Actor mario = getOneIntersectingObject(Mario.class);
        if (mario == null)
        {
            return;
        }

        int marioHalfH = mario.getImage().getHeight() / 2;
        int bowserTop  = getY() - (getImage().getHeight() / 2);
        int headZone   = getImage().getHeight() / 3;
        int marioBottom = mario.getY() + marioHalfH;

        boolean hittingHead = (mario.getY() < getY())
                           && (marioBottom <= bowserTop + headZone);

        if (hittingHead)
        {
            takeDamage(1);
            bounceMario(mario);
        }
    }

    /**
     * Bounce Mario upward by setting his verticalVelocity, and place him
     * above Bowser's head so he does not stay overlapping.
     */
    private void bounceMario(Actor mario)
    {
        // Put Mario's feet just above Bowser's head
        int marioHalfH = mario.getImage().getHeight() / 2;
        int bowserTop  = getY() - (getImage().getHeight() / 2);
        mario.setLocation(mario.getX(), bowserTop - marioHalfH - 8);

        // Set Mario's private jump velocity
        try
        {
            java.lang.reflect.Field vel = Mario.class.getDeclaredField("verticalVelocity");
            vel.setAccessible(true);
            vel.setInt(mario, -14);

            java.lang.reflect.Field ground = Mario.class.getDeclaredField("onGround");
            ground.setAccessible(true);
            ground.setBoolean(mario, false);
        }
        catch (Exception e)
        {

        }
    }

    public void takeDamage(int amount)
    {
        if (invincibleTimer > 0) return;
        hp -= amount;
        if (hp < 0) hp = 0;
        invincibleTimer = INVINCIBLE_DURATION;
    }

    private void updateImage()
    {
        if (invincibleTimer > 0 && invincibleTimer % 6 < 3)
        {
            setImage(imgHurt);
            return;
        }
        if (state == STATE_REST)
        {
            setImage(imgRest);
            return;
        }
        if (direction < 0) setImage(imgWalkLeft);
        else setImage(imgWalkRight);
    }

    public int getHP() { return hp; }
    public int getMaxHP() { return maxHP; }
    public boolean isAlive() { return hp > 0; }
    // Useful modules for teammates
}
