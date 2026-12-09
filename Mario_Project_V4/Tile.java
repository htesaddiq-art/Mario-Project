import greenfoot.*; //library

public class Tile extends Actor //creates tile clsss
{
    // file is the picture name, width is how wide the tile is
    public Tile(String file, int width) // constructor runs every time a new tile is made using new Tile and the brackets hold parameters
    {
        GreenfootImage picture = new GreenfootImage(file); // load the picture from the file called Images stores it in picture variable
        picture.scale(width, 32); // resizes the image it got
        setImage(picture); // sets the final image
    }
}