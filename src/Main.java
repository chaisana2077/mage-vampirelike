import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;

public class Main extends JFrame {
    public BufferedImage wp;
    public BufferedImage pers;
    public BufferedImage rock;
    public BufferedImage skelet;


    boolean up = false;
    boolean down = false;
    boolean left = false;
    boolean right = false;



    int step = 6;
    int skelet_step = 4;
    int persX = 50;
    int persY = 50;
    int persW = 35;
    int persH = 66;

    int rockX = 300;
    int rockY = 300;
    int rockW = 441;
    int rockH = 305;

    int skeletX = 900;
    int skeletY = 900;
    int skeletW = 40;
    int skeletH = 68;


    Main() {
        try {
            wp = ImageIO.read(new File("src/pictures/wpplay.jpg"));
            pers = ImageIO.read(new File("src/pictures/Mage.png"));
            rock = ImageIO.read(new File("src/pictures/rock.png"));
            skelet = ImageIO.read(new File("src/pictures/Skelet.png"));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        JPanel panel = new JPanel() {
            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(wp, 0, 0, 1920, 1080, this);
                g.drawImage(pers, persX, persY, persW, persH, this);
                g.drawImage(rock, rockX, rockY, rockW, rockH, this);
                g.drawImage(skelet, skeletX, skeletY, skeletW, skeletH, this);

                g.setColor(Color.RED);
                g.drawRect(persX, persY, persW, persH);
                g.drawRect(rockX, rockY, rockW, rockH);
                g.drawRect(skeletX, skeletY, skeletW, skeletH);}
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
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_W) up = false;
                if (k == KeyEvent.VK_S) down = false;
                if (k == KeyEvent.VK_A) left = false;
                if (k == KeyEvent.VK_D) right = false;
            }
        });

        new Thread(() -> {
            while (true) {
                int newX1 = persX;
                int newY1 = persY;
                int newX2 = skeletX;
                int newY2 = skeletY;


                boolean collision_CharX = false;
                boolean collision_CharY = false;
                boolean collision_SkeletX = false;
                boolean collision_SkeletY = false;
                boolean hit = false;

                if (up) newY1 -= step;
                if (down) newY1 += step;
                if (left) newX1 -= step;
                if (right) newX1 += step;

                int difx = persX - skeletX;
                int dify = persY - skeletY;

                newX2 = skeletX + (int)((difx/Math.sqrt(difx*difx + dify*dify))*skelet_step);
                newY2 = skeletY + (int)((dify/Math.sqrt(difx*difx + dify*dify))*skelet_step);

                if (newX1 + persW > rockX && newX1 < rockX + rockW && persY + persH > rockY && persY < rockY + rockH) {
                    collision_CharX = true;
                }
                if (!collision_CharX) {
                    persX = newX1;
                }

                if (persX + persW > rockX && persX < rockX + rockW && newY1 + persH > rockY && newY1 < rockY + rockH) {
                    collision_CharY = true;
                }
                if (!collision_CharY) {
                    persY = newY1;
                }

                if (newX2 + skeletW > rockX && newX2 < rockX + rockW && skeletY + skeletH > rockY && skeletY < rockY + rockH) {
                    collision_SkeletX = true;
                }
                if (!collision_SkeletX) {
                    skeletX = newX2;
                }
                if (skeletX + skeletW > rockX && skeletX < rockX + rockW && newY2 + skeletH > rockY && newY2 < rockY + rockH) {
                    collision_SkeletY = true;
                }
                if (!collision_SkeletY) {
                    skeletY = newY2;
                }
                if (persX + persW > skeletX && persX < skeletX + skeletW && persY + persH > skeletY && persY < skeletY + skeletH) {
                    hit = true;
                }





                if (hit) {

                     persX = 50;
                     persY = 50;
                     persW = 35;
                     persH = 66;

                     rockX = 300;
                     rockY = 300;
                     rockW = 441;
                     rockH = 305;

                     skeletX = 900;
                     skeletY = 900;
                     skeletW = 40;
                     skeletH = 68;
                }

                panel.repaint();

                try {
                    Thread.sleep(17);
                } catch (InterruptedException ignored) {}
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
