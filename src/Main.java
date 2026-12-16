import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

public class Main extends JFrame {
    public BufferedImage wp;
    public BufferedImage persImg;
    public BufferedImage rockImg;
    public BufferedImage skeletImg;
    public BufferedImage fireballImg;

    int persX = Const.START_PERS_X;
    int persY = Const.START_PERS_Y;
    int persW = Const.persW;
    int persH = Const.persH;
    int step = Const.step;

    Rock rock;
    Creature skelet;
    Projectile fireball;

    boolean up = false;
    boolean down = false;
    boolean left = false;
    boolean right = false;
    boolean shot = false;

    Random rand = new Random();

    Main() {
        try {
            wp = ImageIO.read(new File("src/pictures/wpplay.jpg"));
            persImg = ImageIO.read(new File("src/pictures/Mage.png"));
            rockImg = ImageIO.read(new File("src/pictures/rock.png"));
            skeletImg = ImageIO.read(new File("src/pictures/Skelet.png"));
            fireballImg = ImageIO.read(new File("src/pictures/fireball.png"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        fireball = new Projectile(Const.fireW, Const.fireH, Const.fire_step, fireballImg);
        rock = new Rock(Const.START_ROCK_X, Const.START_ROCK_Y, Const.rockW, Const.rockH, rockImg);
        skelet = new Creature(Const.START_SKELET_X, Const.START_SKELET_Y, Const.skeletW, Const.skeletH, Const.skelet_step, skeletImg);

        JPanel panel = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(wp, 0, 0, 1920, 1080, this);
                g.drawImage(persImg, persX, persY, persW, persH, this);
                g.drawImage(rock.img, rock.x, rock.y, rock.w, rock.h, this);
                g.drawImage(skelet.img, skelet.x, skelet.y, skelet.w, skelet.h, this);

                if (fireball.active) {
                    g.drawImage(fireball.img, fireball.x, fireball.y, fireball.w, fireball.h, this);
                }

                g.setColor(Color.RED);
                g.drawRect(persX, persY, persW, persH);
                g.drawRect(rock.x, rock.y, rock.w, rock.h);
                g.drawRect(skelet.x, skelet.y, skelet.w, skelet.h);
            }
        };
        add(panel);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_W) up = true;
                if (k == KeyEvent.VK_S) down = true;
                if (k == KeyEvent.VK_D) right = true;
                if (k == KeyEvent.VK_A) left = true;
                if (k == KeyEvent.VK_F) shot = true;
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_W) up = false;
                if (k == KeyEvent.VK_S) down = false;
                if (k == KeyEvent.VK_A) left = false;
                if (k == KeyEvent.VK_D) right = false;
                if (k == KeyEvent.VK_F) shot = false;
            }
        });

        new Thread(() -> {
            while (true) {
                int newX1 = persX;
                int newY1 = persY;

                if (up) newY1 -= step;
                if (down) newY1 += step;
                if (left) newX1 -= step;
                if (right) newX1 += step;

                if (!rock.CollisionCheck(newX1, persY, persW, persH)) {
                    persX = newX1;
                }
                if (!rock.CollisionCheck(persX, newY1, persW, persH)) {
                    persY = newY1;
                }

                if (rock.CollisionCheck(fireball.x, fireball.y, fireball.w, fireball.h)) {
                    fireball.active = false;
                }
                skelet.chase(persX, persY, rock);

                if (shot && !fireball.active) {
                    shot = false;
                    fireball.shoot(persX, persY, skelet.x, skelet.y);
                }

                if (fireball.active) {
                    fireball.move(rand);

                    if (fireball.checkHit(skelet)) {
                        fireball.active = false;
                        skelet.x = Const.START_SKELET_X;
                        skelet.y = Const.START_SKELET_Y;
                    }
                }

                if (skelet.checkHit(persX, persY, persW, persH)) {
                    persX = Const.START_PERS_X;
                    persY = Const.START_PERS_Y;

                    rock.x = Const.START_ROCK_X;
                    rock.y = Const.START_ROCK_Y;

                    skelet.x = Const.START_SKELET_X;
                    skelet.y = Const.START_SKELET_Y;
                }

                panel.repaint();

                try {
                    Thread.sleep(17);
                } catch (InterruptedException ignored) {
                }
            }
        }).start();

        setSize(1920, 1080);
        setTitle(" game ");
        setVisible(true);
    }

    public static void main(String[] args) {
        new Main();
    }
}
