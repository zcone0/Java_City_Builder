package domainpackage.controller;


/**
 * Point for just x and y
 */
import java.io.Serializable;

public record Point(int x, int y) implements Serializable {
    public int getX(){return x;}
    public int getY(){return y;}
}