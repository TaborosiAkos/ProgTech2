package Beadando2;

public class Cell {
    private final int x;
    private final int y;
    private SpaceShip spaceShip;
    private boolean blackhole;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public SpaceShip getSpaceShip() {
        return spaceShip;
    }

    public void setSpaceShip(SpaceShip spaceShip) {
        this.spaceShip = spaceShip;
    }

    public boolean hasBlackhole() {
        return blackhole;
    }

    public void setBlackhole(boolean blackhole) {
        this.blackhole = blackhole;
    }
}
