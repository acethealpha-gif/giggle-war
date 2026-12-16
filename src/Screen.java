import java.awt.Graphics2D;

/** One full screen of the game (title, hero select, battle, win). Coordinates are always 1280x720. */
public interface Screen {
    void update(double dt);
    void paint(Graphics2D g);
    void mousePressed(int x, int y);
    void mouseMoved(int x, int y);
}
