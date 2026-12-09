import greenfoot.*;

public class MyWorld extends World //allows MyWorld class to use methods in greenfoots world class
{
    // The level map is a string array with rows and colummns to allowing greenfoot to build the level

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

    private Mario mario = new Mario(); //makes and stores mario
    private Bowser bowser = new Bowser(); // makes and stores a bowser 
    private int cameraX = 0; // where camerax starts
    private boolean screenLocked = false; // lock screen flag
    private boolean gameWon = false; // game won flag
    private GreenfootSound music = new GreenfootSound("level_music.wav"); // Greenfootsound class holds one sound file which is the level music in music
    private GreenfootSound victoryMusic = new GreenfootSound("victory_music.wav"); // does the same with win music stores it in victoryMusic

    public MyWorld()
    {
        super(800, 480, 1, false);

        getBackground().setColor(new Color(144, 216, 230)); //red green blue
        getBackground().fill(); //fills background with colour
        buildLevel(); //calls method
        addObject(mario, 100, 300); //draws mario
        addObject(bowser, map[0].length() * 32 - 150, 300); //draws bowser
    }

    public void act() //calls constantly
    {
        moveCamera();
        checkWin();
    }

    private void buildLevel() 
    {
        for (int row = 0; row < map.length; row++) //goes through each row
        {
            for (int column = 0; column < map[row].length(); column++) //goes through each column
            {
                char letter = map[row].charAt(column); //takes one character and stores it 

                // adding 16 gives the middle of the square so tile can be placed correctly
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
                    // pipes are 64 wide so their middle is 16 further right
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

    private void moveCamera() //declares method
    {
        // checks how far mario is from the middle then counts distance
        int distance = mario.getX() - 400;

        // sets maximum camera can travel
        int maxCameraX = map[0].length() * 32 - 800;

        // stop the camera going past the start
        if (cameraX + distance < 0)
        {
            distance = 0;
        }

        // same but for end of level
        if (cameraX + distance > maxCameraX)
        {
            distance = maxCameraX;
        }

        // stops camera from moving if the screen is locked
        if (screenLocked)
        {
            distance = 0;
        }

        cameraX = cameraX + distance; //updates distance scrolled

        if (cameraX == maxCameraX) //locks screen at boss arena
        {
            screenLocked = true;
        }

        for (Tile tile : getObjects(Tile.class))
        {
            tile.setLocation(tile.getX() - distance, tile.getY()); //changes every tiles x position against current distance value
        }

        mario.setLocation(mario.getX() - distance, mario.getY()); //moves mario to keep him in the middle
        
        bowser.setLocation(bowser.getX() - distance, bowser.getY()); //moves bowser to keep him in position

        if (mario.getX() < 16)
        {
            mario.setLocation(16, mario.getY()); //keeps mario at y=16 so he can't go off screen
        }

        if (mario.getX() > 784)
        {
            mario.setLocation(784, mario.getY()); //keeps mario at x=784 so he can't go off screen
        }
    }
    
    private void checkWin() //declares new method name for the win message
    {
        if (screenLocked && bowser.getWorld() == null && gameWon == false) //only shows the message when the screen is locked and bowser is gone
        {
            gameWon = true; //activates flag
            music.stop();
            victoryMusic.play();
            showText("YOU WIN!", 400, 200);
            Greenfoot.stop(); // stops the game
        }
    }
    
    public void started() 
    {
        music.playLoop(); // starts the music and loops it when it finishes
    }

    public void stopped()
    {
        music.pause(); //stops the music and remebers where to continue from
    }
}