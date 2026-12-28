package entity;

public class Minion extends Enemy {
    public Minion(String name, double scale, int x, int y) {
        super(name, (int) (250 * scale), (int) (15 * scale), 45, x, y);
    }
}