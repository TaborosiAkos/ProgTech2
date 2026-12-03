package Beadando2;

public class Player {
    private final String name;
    private final int spaceshipCount;
    private final String color;
    private int capturedShips;

    public Player(String name, int spaceshipCount, String color) {
        this.name = name;
        this.spaceshipCount = spaceshipCount;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public int getSpaceshipCount() {
        return spaceshipCount;
    }

    public String getColor() {
        return color;
    }

    public int getCapturedShips() {
        return capturedShips;
    }

    public void captureShip() {
        capturedShips++;
    }
}
