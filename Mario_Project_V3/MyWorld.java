import greenfoot.*;

public class MyWorld extends World
{
    // The level map. Each character is a 32x32 square.
    // . = empty      G = grass      D = dirt      B = brick
    // T = pipe top   P = pipe body
    // < = platform start   = = platform middle   > = platform end
    // Pipes are 2 squares wide, so leave a . after T and P
    private String[] map = {
        "......................................................................",
        "......................................................................",
        "......................................................................",
        "......................................................................",
        "......................................................................",
        "......................................................................",
        "......................................................................",
        ".................<==>..................................BBB............",
        "......................................................................",
        "......................................................................",
        "............BBB................<==>........T.....<==>.......<==>......",
        ".........................T.................P..........................",
        ".........................P.................P..........................",
        "GGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGG",
        "DDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD"
    };

    private Mario mario = new Mario();
    private int cameraX = 0; // how far the camera has moved
    private boolean screenLocked = false; // true once Mario reaches the arena

    public MyWorld()
    {
        // 800x480 screen. false lets objects go off the screen
        super(800, 480, 1, false);

        // colour the background
        getBackground().setColor(new Color(107, 140, 255));
        getBackground().fill();

        // draw Mario in front of the tiles
        setPaintOrder(Mario.class, Tile.class);

        buildLevel();
        addObject(mario, 100, 300);
    }

    public void act()
    {
        moveCamera();
    }

    // reads the map and adds the tiles to the world
    private void buildLevel()
    {
        // go through each row, then each character in that row
        for (int row = 0; row < map.length; row++)
        {
            for (int column = 0; column < map[row].length(); column++)
            {
                char letter = map[row].charAt(column);

                // work out where this square is in pixels
                // adding 16 gives the middle of the square
                int x = column * 32 + 16;
                int y = row * 32 + 16;

                // choose the tile that matches the letter
                if (letter == 'G')
                {
                    addObject(new Tile("grass.png", 32), x, y);
                }
                else if (letter == 'D')
                {
                    addObject(new Tile("dirt.png", 32), x, y);
                }
                else if (letter == 'B')
                {
                    addObject(new Tile("Brick.png", 32), x, y);
                }
                else if (letter == 'T')
                {
                    // pipes are 64 wide, so their middle is 16 further right
                    addObject(new Tile("pipe_top.png", 64), x + 16, y);
                }
                else if (letter == 'P')
                {
                    addObject(new Tile("pipe_body.png", 64), x + 16, y);
                }
                else if (letter == '<')
                {
                    addObject(new Tile("plat_beg.png", 32), x, y);
                }
                else if (letter == '=')
                {
                    addObject(new Tile("plat_mid.png", 32), x, y);
                }
                else if (letter == '>')
                {
                    addObject(new Tile("plat_end.png", 32), x, y);
                }
            }
        }
    }

    // makes the camera follow Mario until the boss arena
    private void moveCamera()
    {
        // how far Mario is from the middle of the screen
        int distance = mario.getX() - 400;

        // the furthest the camera can go (level width minus screen width)
        int maxCameraX = map[0].length() * 32 - 800;

        // stop the camera going past the start of the level
        if (cameraX + distance < 0)
        {
            distance = 0 - cameraX;
        }

        // stop the camera going past the end of the level
        if (cameraX + distance > maxCameraX)
        {
            distance = maxCameraX - cameraX;
        }

        // don't scroll if the screen is locked
        if (screenLocked)
        {
            distance = 0;
        }

        cameraX = cameraX + distance;

        // lock the screen when the camera reaches the boss arena
        if (cameraX == maxCameraX)
        {
            screenLocked = true;
        }

        // move every tile the opposite way to the camera
        for (Tile tile : getObjects(Tile.class))
        {
            tile.setLocation(tile.getX() - distance, tile.getY());
        }

        // move Mario by the same amount as the tiles
        mario.setLocation(mario.getX() - distance, mario.getY());

        // stop Mario leaving the left side of the screen
        if (mario.getX() < 16)
        {
            mario.setLocation(16, mario.getY());
        }

        // stop Mario leaving the right side of the screen
        if (mario.getX() > 784)
        {
            mario.setLocation(784, mario.getY());
        }
    }
}