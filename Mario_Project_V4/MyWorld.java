import greenfoot.*; //imports classes from greenfoot

public class MyWorld extends World //allows MyWorld class to use methods in greenfoots world class
{
    // The level map is a string array with rows and colummns to allow greenfoot
    // to make the map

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

    private Mario mario = new Mario(); //makes a mario and stores him in mario in the game from the beginning
    private Bowser bowser = new Bowser(); // makes a bowser and stores him in bowser at the end of the game
    private int cameraX = 0; // how far the camera has moved starts at 0
    private boolean screenLocked = false; // locks the screen so it can't move used for boss fight
    private boolean gameWon = false; // works as a flag for when the game is won
    private GreenfootSound music = new GreenfootSound("level_music.wav"); // Greenfootsound class holds one sound file which is the level music in music
    private GreenfootSound victoryMusic = new GreenfootSound("victory_music.wav"); // does the same with win music stores it in victoryMusic

    public MyWorld()
    {
        // 800x480 screen size and false lets objects go off the screen
        super(800, 480, 1, false);

        // sets colour of background to blue
        getBackground().setColor(new Color(107, 140, 255)); //red blue green values
        getBackground().fill(); //fills background with colour

        // draw mario and bowser in front of the tiles
        setPaintOrder(Mario.class, Bowser.class, Tile.class);

        buildLevel(); //uses buildlevel() method
        addObject(mario, 100, 300); //adds mario to the game at x axis of 100 and y axis of 300
        addObject(bowser, map[0].length() * 32 - 150, 300); // adds bowser at the end of the level about 150 pixels away from the end
    }

    public void act() //calls continuously when game plays it calls moveCamera()
    {
        moveCamera();
        checkWin();
    }

    // reads the map and adds the tiles to the world
    private void buildLevel() //declares method that builds level
    {
        // go through each row, then each character in that row
        for (int row = 0; row < map.length; row++) //goes through each row and stops when end is reached
        {
            for (int column = 0; column < map[row].length(); column++) //goes through each column until end is reached
            {
                char letter = map[row].charAt(column); //takes one character and stores it 

                // works out where this tiles goes in pixels
                // adding 16 gives the middle of the square so tile can be placed correctly
                int x = column * 32 + 16; //uses column and row count to locate where each tile should go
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

    // makes the camera follow mario until the boss arena
    private void moveCamera() //declares method to move camera
    {
        // checks how far mario is from the middle
        int distance = mario.getX() - 400;

        // the furthest the camera can go to stop the camera from going past the level
        int maxCameraX = map[0].length() * 32 - 800;

        // stop the camera going past the start of the level by seeing if next move goes past beginning of level
        if (cameraX + distance < 0)
        {
            distance = 0 - cameraX;
        }

        // same but for end of level
        if (cameraX + distance > maxCameraX)
        {
            distance = maxCameraX - cameraX;
        }

        // stops camera from moving if the screen is locked
        if (screenLocked)
        {
            distance = 0;
        }

        cameraX = cameraX + distance; //updates distance scrolled

        // lock the screen when the camera reaches the boss ara at the end
        if (cameraX == maxCameraX)
        {
            screenLocked = true;
        }

        // move every tile the opposite way to the camera
        for (Tile tile : getObjects(Tile.class))
        {
            tile.setLocation(tile.getX() - distance, tile.getY()); //changes every tiles x position and keeps y the same
        }

        if (bowser.getWorld() != null) //this stops an error from happening when bowser dies
        {
            bowser.setLocation(bowser.getX() - distance, bowser.getY()); 
        }

        // move Mario by the same amount as the tiles to keep him in the middle of the screen
        mario.setLocation(mario.getX() - distance, mario.getY());

        // stop Mario leaving the left side of the screen by givng a 16 pixel gap of leway constantly
        if (mario.getX() < 16)
        {
            mario.setLocation(16, mario.getY()); //keeps mario at y=16 
        }

        // stop Mario leaving the right side of the screen the same as the left side
        if (mario.getX() > 784)
        {
            mario.setLocation(784, mario.getY()); //keeps mario at x=784
        }
    }
    
    private void checkWin() //declares new method name for the win message
    {
        if (screenLocked && bowser.getWorld() == null && gameWon == false) //only shows the message when the screen is locked and bowser is gone
        {
            gameWon = true; //changes the boolean to true
            music.stop(); //stops level music
            victoryMusic.play(); //plays win music
            showText("YOU WIN!", 400, 200); // the text of the win message and the x and y position for it on the screen
            Greenfoot.stop(); // stops the game when you win
        }
    }
    
    public void started() //greenfoot starts this when the game is started
    {
        music.playLoop(); // starts the music and loops it when it finishes
    }

    // Greenfoot calls this when you press Pause or the game stops
    public void stopped()
    {
        music.pause(); //stops the music and remebers where to continue from
    }
}