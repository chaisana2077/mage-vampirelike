import java.awt.image.BufferedImage;

public class Creature {
    public int x, y, w, h, step;
    public BufferedImage img;
    public int hp = 2;


    public Creature(int x, int y, int w, int h, int step, BufferedImage img) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.step = step;
        this.img = img;

    }

    public void chase(int targetX, int targetY, Rock rock) {
        int difx = targetX - x;
        int dify = targetY - y;
        double dist = Math.sqrt(difx * difx + dify * dify);

        int newX = x + (int) ((difx / dist) * step);
        int newY = y + (int) ((dify / dist) * step);

        if (!rock.CollisionCheck(newX, newY, w, h)) {
            x = newX;
            y = newY;
        } else {
            if (y <= rock.y - h) x += step;
            else if (x >= rock.x + rock.w) y += step;
            else if (y >= rock.y + rock.h) x -= step;
            else if (x <= rock.x - w) y -= step;
        }
    }

    public boolean checkHit(int targetX, int targetY, int targetW, int targetH) {
        return targetX + targetW > x && targetX < x + w &&
                targetY + targetH > y && targetY < y + h;
    }
}
