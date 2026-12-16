    import java.awt.image.BufferedImage;
    import java.util.Random;

    public class Projectile {
        public int x, y, w, h, step;
        public int stepX, stepY;
        public boolean active = false;
        public BufferedImage img;

        public Projectile(int w, int h, int step, BufferedImage img) {
            this.w = w;
            this.h = h;
            this.step = step;
            this.img = img;
        }

        public void shoot(int startX, int startY, int targetX, int targetY) {
            this.x = startX;
            this.y = startY;
            this.active = true;

            int diffX = targetX - startX;
            int diffY = targetY - startY;
            double dist = Math.sqrt(diffX * diffX + diffY * diffY);


                this.stepX = (int)((diffX / dist) * step);
                this.stepY = (int)((diffY / dist) * step);

        }

        public void move(Random rand) {
            int num = rand.nextInt(100);
            int num1 = rand.nextInt(12) - 6;
            int num2 = rand.nextInt(12) - 6;

            if (num > 50) {
                x += stepX;
                y += stepY;
            } else {
                x += stepX + num1;
                y += stepY + num2;
            }

            if (x < 0 || x > 1920 || y < 0 || y > 1080) {
                active = false;
            }
        }

        public boolean checkHit(Creature target) {
            return x + w > target.x && x < target.x + target.w &&
                    y + h > target.y && y < target.y + target.h;
        }
    }