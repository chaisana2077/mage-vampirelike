import java.awt.image.BufferedImage;

public class Rock {
    public int x, y, w, h;
    public BufferedImage img;

    public Rock(int x, int y, int w, int h, BufferedImage img) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.img = img;
    }

    public boolean CollisionCheck(int targetX, int targetY, int targetW, int targetH) {
        return targetX + targetW > x && targetX < x + w &&
                targetY + targetH > y && targetY < y + h;
    }
}