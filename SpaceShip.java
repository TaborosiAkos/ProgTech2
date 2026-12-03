package Beadando2;

public class SpaceShip extends Cell{
    private Player owner;

    public SpaceShip(int x, int y, Player owner) {
        super(x, y);
        this.owner = owner;
    }

    public Player getOwner() {
        return owner;
    }
    
}
