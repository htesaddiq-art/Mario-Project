import greenfoot.*;

/**
 * Controls Mario's movement, jumping, gravity,
 * collision detection, character animations and damage.
 *
 * @version 1.5
 */
public class Mario extends Actor
{
    // Movement and physics variables
    private int speed = 4;
    private int verticalVelocity = 0;
    private int gravity = 1;
    private int jumpStrength = -15;
    private boolean onGround = false;
    private boolean jumpKeyHeld = false;

    // Health and damage variables
    private int health = 3;
    private int damageCooldown = 0;
    private static final int DAMAGE_COOLDOWN = 60;
    private static final int BOUNCE_STRENGTH = -12;

    // Animation variables
    private boolean facingRight = true;
    private int animationCounter = 0;

    // Idle sprites
    private GreenfootImage idleRight =
        new GreenfootImage("idle_right.png");

    private GreenfootImage idleLeft =
        new GreenfootImage("idle_left.png");

    // Right walking sprites
    private GreenfootImage walkRight1 =
        new GreenfootImage("walk_right_1.png");

    private GreenfootImage walkRight2 =
        new GreenfootImage("walk_right_2.png");

    // Left walking sprites
    private GreenfootImage walkLeft1 =
        new GreenfootImage("walk_left_1.png");

    private GreenfootImage walkLeft2 =
        new GreenfootImage("walk_left_2.png");

    // Jumping sprites
    private GreenfootImage jumpRight =
        new GreenfootImage("jump_right.png");

    private GreenfootImage jumpLeft =
        new GreenfootImage("jump_left.png");

    // Set Mario's starting image
    public Mario()
    {
        setImage(idleRight);
    }

    // Runs every game cycle
    public void act()
    {
        int previousX = getX();

        movement();
        onGround = checkGround();
        jump();
        applyGravity();

        onGround = checkGround();

        updateAnimation(getX() != previousX);
        checkBowserCollision();
        getWorld().showText("Mario HP: " + health, 85, 20);

        if (health <= 0)
        {
            getWorld().showText("GAME OVER", 400, 200);
            Greenfoot.stop();
        }
    }

    // Controls horizontal movement
    private void movement()
    {
        boolean left = Greenfoot.isKeyDown("left");
        boolean right = Greenfoot.isKeyDown("right");

        if (left && !right)
        {
            facingRight = false;
            moveHorizontal(-1);
        }
        else if (right && !left)
        {
            facingRight = true;
            moveHorizontal(1);
        }
    }

    // Handles horizontal collision detection
    private void moveHorizontal(int direction)
    {
        // Move one pixel at a time
        for (int i = 0; i < speed; i++)
        {
            setLocation(getX() + direction, getY());

            // Stop Mario walking through solid tiles
            if (isTouching(Tile.class))
            {
                setLocation(getX() - direction, getY());
                break;
            }
        }
    }

    // Checks whether Mario is standing on a tile
    private boolean checkGround()
    {
        int originalY = getY();

        // Temporarily move Mario down one pixel
        setLocation(getX(), originalY + 1);

        boolean touchingGround = isTouching(Tile.class);

        // Return Mario to his original position
        setLocation(getX(), originalY);

        return touchingGround;
    }

    // Controls jumping
    private void jump()
    {
        boolean jumpPressed = Greenfoot.isKeyDown("space");

        // Only jump when standing on a solid surface
        // and when the spacebar has been pressed again
        if (jumpPressed && !jumpKeyHeld && onGround)
        {
            verticalVelocity = jumpStrength;
            onGround = false;
        }

        jumpKeyHeld = jumpPressed;
    }

    // Applies gravity and vertical collision detection
    private void applyGravity()
    {
        verticalVelocity += gravity;

        // Limit Mario's maximum falling speed
        if (verticalVelocity > 20)
        {
            verticalVelocity = 20;
        }

        // Determine whether Mario is moving up or down
        int direction = Integer.signum(verticalVelocity);

        // Move vertically one pixel at a time
        for (int i = 0; i < Math.abs(verticalVelocity); i++)
        {
            setLocation(getX(), getY() + direction);

            // Check for collision with a solid tile
            if (isTouching(Tile.class))
            {
                setLocation(getX(), getY() - direction);

                // Mario has landed on a tile
                if (direction > 0)
                {
                    onGround = true;
                }

                verticalVelocity = 0;
                break;
            }
        }
    }

    // Controls Mario's character animations
    private void updateAnimation(boolean moving)
    {
        // Jumping or falling animation
        if (!onGround)
        {
            animationCounter = 0;

            if (facingRight)
            {
                setImage(jumpRight);
            }
            else
            {
                setImage(jumpLeft);
            }
        }

        // Walking animation
        else if (moving)
        {
            animationCounter++;

            // Restart the walking animation
            if (animationCounter >= 16)
            {
                animationCounter = 0;
            }

            if (facingRight)
            {
                if (animationCounter < 8)
                {
                    setImage(walkRight1);
                }
                else
                {
                    setImage(walkRight2);
                }
            }
            else
            {
                if (animationCounter < 8)
                {
                    setImage(walkLeft1);
                }
                else
                {
                    setImage(walkLeft2);
                }
            }
        }

        // Standing still animation
        else
        {
            animationCounter = 0;

            if (facingRight)
            {
                setImage(idleRight);
            }
            else
            {
                setImage(idleLeft);
            }
        }
    }

    // Handles damage from contact with Bowser
    private void checkBowserCollision()
    {
        if (damageCooldown > 0)
        {
            damageCooldown--;
            return;
        }

        Bowser bowser = (Bowser) getOneIntersectingObject(Bowser.class);

        if (bowser == null || !bowser.isAlive())
        {
            return;
        }

        // Head contact is safe; side and body contact cause damage
        if (!isTouchingBowserHead(bowser))
        {
            health--;
            damageCooldown = DAMAGE_COOLDOWN;
        }
    }

    // Both classes use the same head zone to classify a collision.
    // Call this only when Mario and Bowser are intersecting.
    public boolean isTouchingBowserHead(Bowser bowser)
    {
        int marioBottom = getY() + getImage().getHeight() / 2;
        int bowserTop = bowser.getY() - bowser.getImage().getHeight() / 2;
        int headZone = bowser.getImage().getHeight() / 3;

        return marioBottom <= bowserTop + headZone
               && getY() < bowser.getY();
    }

    // Only a descending Mario can perform a stomp.
    public boolean isFalling()
    {
        return verticalVelocity > 0;
    }

    // Called by Bowser after a head stomp.
    public void bounceFromBowser()
    {
        verticalVelocity = BOUNCE_STRENGTH;
        onGround = false;
        updateAnimation(false);
    }
}
