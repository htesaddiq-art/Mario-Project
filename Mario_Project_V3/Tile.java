import greenfoot.*; //lets class use greenfoot tools like actor and greenfootimage

public class Tile extends Actor //creates tile clss and allows tiles to be added to the world
{
    // file is the picture name, width is how wide the tile is
    public Tile(String file, int width) // cuonstructor runs evry time a new tile is made using new Tile (...) brackets hold parameters
    {
        GreenfootImage picture = new GreenfootImage(file); // load the picture from the file called Images stores it in picture variable
        picture.scale(width, 32); // resizes the image it got
        setImage(picture); // give the tile this new resized
    }
}