import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.util.ArrayList;

public class JuegoEspacialprueba extends JPanel {

    private NaveEspacial naveEspacial;
    private ArrayList<Disparo> disparos;
    private ArrayList<NaveMarciana> navesMarcianas;
    private int puntos;
    private boolean juegoTerminado;

    public JuegoEspacialprueba() {
        setBackground(Color.BLACK);
        naveEspacial = new NaveEspacial();
        disparos = new ArrayList<>();
        navesMarcianas = new ArrayList<>();
        puntos = 0;
        juegoTerminado = false;

        Timer timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int x = (int) (Math.random() * (getWidth() - 30));
                navesMarcianas.add(new NaveMarciana(x, 0));
            }
        });
        timer.start();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                naveEspacial.keyPressed(e);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                naveEspacial.keyReleased(e);
            }
        });
        setFocusable(true);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (juegoTerminado) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("¡Has ganado!", getWidth() / 4, getHeight() / 2);
            return;
        }
        naveEspacial.dibujar(g);

        for (Disparo disparo : disparos) {
            disparo.mover();
            disparo.dibujar(g);
        }

        ArrayList<Disparo> disparosRemover = new ArrayList<>();
        ArrayList<NaveMarciana> navesMarcianasRemover = new ArrayList<>();

        for (NaveMarciana marciana : navesMarcianas) {
            marciana.mover();
            marciana.dibujar(g);

            for (Disparo disparo : disparos) {
                if (disparo.intersecta(marciana)) {
                    disparosRemover.add(disparo);
                    navesMarcianasRemover.add(marciana);
                    puntos += 10;
                }
            }

            if (marciana.getY() > getHeight()) {
                navesMarcianasRemover.add(marciana);
            }
        }

        disparos.removeAll(disparosRemover);
        navesMarcianas.removeAll(navesMarcianasRemover);

        g.setColor(Color.BLUE);
        g.drawString("Puntos: " + puntos, 10, 20);

        if (puntos == 500) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("¡Has ganado!", getWidth() / 4, getHeight() / 2);
            juegoTerminado = true;
        }
    }

    class NaveEspacial { 
        private int x, y;
        private boolean izquierda, derecha;
        private BufferedImage imagen;

        public NaveEspacial() {
            x = 175;
            y = 300;
            izquierda = false;
            derecha = false;
            try {
                imagen = ImageIO.read(getClass().getResource(/imagenes/nave.png));//con este codigo ponemos una foto de una nave para que sea mas bonito visualmente
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("No se pudo cargar la imagen de la nave. Se usará rectángulo.");
                imagen = null;
            }
        }

        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                izquierda = true;
            }
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                derecha = true;
            }
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                disparos.add(new Disparo(x + 18, y));
            }
        }

        public void keyReleased(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                izquierda = false;
            }
            if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                derecha = false;
            }
        }

        public void dibujar(Graphics g) {
            if (izquierda && x > 0) {
                x -= 5;
            }
            if (derecha && x < getWidth() - (imagen != null ? imagen.getWidth() : 40)) {
                x += 5;
            }

            if (imagen != null) {
                g.drawImage(imagen, x, y - imagen.getHeight() + 10, null);
            } else {
                g.setColor(Color.GREEN);
                g.fillRect(x, y, 40, 10);
            }
        }
    }

    class NaveMarciana {
        private int x, y;

        public NaveMarciana(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void mover() {
            y += 1;
            x += Math.random() * 3 - 1.5;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public void dibujar(Graphics g) {
            g.setColor(Color.RED);
            g.fillRect(x, y, 30, 30);
        }
    }

    class Disparo {
        private int x, y;

        public Disparo(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public void mover() {
            y -= 3;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public void dibujar(Graphics g) {
            g.setColor(Color.YELLOW);
            g.fillRect(x, y, 5, 10);
        }

        public boolean intersecta(NaveMarciana marciana) {
            Rectangle r1 = new Rectangle(x, y, 5, 10);
            Rectangle r2 = new Rectangle(marciana.getX(), marciana.getY(), 30, 30);
            return r1.intersects(r2);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Juego Espacial");
        JuegoEspacialprueba juego = new JuegoEspacialprueba();
        frame.add(juego);
        frame.setSize(400, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        Timer timer = new Timer(10, e -> juego.repaint());
        timer.start();
    }
}