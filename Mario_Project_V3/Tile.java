import greenfoot.*;

public class Tile extends Actor
{
    // file is the picture name, width is how wide the tile is
    public Tile(String file, int width)
    {
        GreenfootImage picture = new GreenfootImage(file); // load the picture
        picture.scale(width, 32); // resize it
        setImage(picture); // give the tile this picture
    }
}