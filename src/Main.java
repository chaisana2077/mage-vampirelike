import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import java.util.ArrayList;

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
    int kills = 0;
    int persHp = 3;



    Rock rock;
    ArrayList<Creature> skelets= new ArrayList<>();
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

        JPanel panel = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(wp, 0, 0, 1920, 1080, this);
                g.drawImage(persImg, persX, persY, persW, persH, this);
                g.drawImage(rock.img, rock.x, rock.y, rock.w, rock.h, this);

                for (int i = 0; i < skelets.size(); i++) {
                    Creature s = skelets.get(i);
                    g.drawImage(s.img, s.x, s.y, s.w, s.h, this);
                    g.setColor(Color.RED);
                    g.drawRect(s.x, s.y, s.w, s.h);

                    g.setColor(Color.GREEN);
                    g.fillRect(s.x, s.y - 10, (s.w * s.hp) / 2, 5);
                }

                if (fireball.active) {
                    g.drawImage(fireball.img, fireball.x, fireball.y, fireball.w, fireball.h, this);
                }

                g.setColor(Color.RED);
                g.drawRect(persX, persY, persW, persH);
                g.drawRect(rock.x, rock.y, rock.w, rock.h);

                g.setColor(Color.MAGENTA);
                g.setFont(new Font("Arial",  Font.BOLD, 30));
                g.drawString("Kills: " + kills, 30, 50);

                g.setColor(Color.GREEN);
                g.fillRect(persX, persY - 10, (persW * persHp) / 3, 5);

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

                if (rand.nextInt(200) == 0) {
                    int side = rand.nextInt(4);
                    int spawnX = 0;
                    int spawnY = 0;

                    if (side == 0) {
                        spawnX = rand.nextInt(1920);
                        spawnY = -100;
                    } else if (side == 1) {
                        spawnX = rand.nextInt(1920);
                        spawnY = 1150;
                    } else if (side == 2) {
                        spawnX = -100;
                        spawnY = rand.nextInt(1080);
                    } else if (side == 3) {
                        spawnX = 2000;
                        spawnY = rand.nextInt(1080);
                    }

                    skelets.add(new Creature(spawnX, spawnY, Const.skeletW, Const.skeletH, Const.skelet_step, skeletImg));
                }

                if (rock.CollisionCheck(fireball.x, fireball.y, fireball.w, fireball.h)) {
                    fireball.active = false;
                }



                if (shot && !fireball.active && !skelets.isEmpty()) {
                    shot = false;

                    Creature closest = skelets.get(0);
                    double minDist = 100000000;

                    for (int i = 0; i < skelets.size(); i++) {
                        Creature s = skelets.get(i);
                        int dx = s.x - persX;
                        int dy = s.y - persY;
                        double dist = Math.sqrt(dx * dx + dy * dy);
                        if (dist < minDist) {
                            minDist = dist;
                            closest = s;
                        }
                    }

                    fireball.shoot(persX, persY, closest.x, closest.y);
                }


                if (fireball.active) {
                    fireball.move(rand);}

                for (int i = 0; i < skelets.size(); i++) {
                    Creature s = skelets.get(i);
                    s.chase(persX, persY, rock);

                    if (fireball.active && fireball.checkHit(s)) {
                        fireball.active = false;
                        s.hp--;

                        if (s.hp <= 0) {
                            skelets.remove(i);
                            kills++;
                        }
                        break;
                    }

                    if (s.checkHit(persX, persY, persW, persH)) {
                        persHp--;
                        skelets.remove(i);

                        if (persHp <= 0) {
                            persX = Const.START_PERS_X;
                            persY = Const.START_PERS_Y;
                            skelets.clear();
                            kills = 0;
                            persHp = 3;
                        }
                        break;
                    }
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
