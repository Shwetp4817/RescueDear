import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class RescueDear extends JPanel implements ActionListener, KeyListener {

    int boardWidth = 360;
    int boardHeight = 640;

    // Images
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    // Bird
    int birdX;
    int birdY;
    int birdWidth = 60;
    int birdHeight = 45;

    // Physics
    int velocityY = 0;
    int gravity = 1;
    int jumpStrength = -10;

    // Game
    boolean gameOver = false;
    boolean started = false;
    boolean gameWon = false;
    int score = 0;

    final int WIN_SCORE = 20;

    class Pipe {
        int x, y;
        int width = 90;
        int height = 500;
        boolean passed = false;
        boolean isTop;

        Pipe(int x, int y, boolean isTop) {
            this.x = x;
            this.y = y;
            this.isTop = isTop;
        }

        void move() {
            x -= 4;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, width, height);
        }
    }

    ArrayList<Pipe> pipes;
    Random random = new Random();
    Timer gameLoop, placePipeTimer;

    public RescueDear(int width, int height) {
        this.boardWidth = width;
        this.boardHeight = height;

        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        //images
        backgroundImg = new ImageIcon(getClass().getResource("/mainp.jpeg")).getImage();
        birdImg = new ImageIcon(getClass().getResource("/Blackbuck.jpg")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("/salmantop.jpg")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("/salmanbottom.jpg")).getImage();

        // Bird position
        birdX = boardWidth / 8;
        birdY = boardHeight / 2 - 100;

        pipes = new ArrayList<>();

        gameLoop = new Timer(1000 / 60, this);
        placePipeTimer = new Timer(1500, e -> {
            if (started && !gameOver && !gameWon) placePipes();
        });

        gameLoop.start();
        placePipeTimer.start();
    }

    void placePipes() {
        int pipeGap = 180;
        int pipeHeight = 120 + random.nextInt(220);

        pipes.add(new Pipe(boardWidth, pipeHeight - 500, true));
        pipes.add(new Pipe(boardWidth, pipeHeight + pipeGap, false));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (started && !gameOver && !gameWon) {
            velocityY += gravity;
            birdY += velocityY;
            birdY = Math.max(birdY, 0);

            for (Pipe pipe : pipes) pipe.move();
            pipes.removeIf(pipe -> pipe.x + pipe.width < 0);

            Rectangle birdRect = new Rectangle(birdX, birdY, birdWidth, birdHeight);
            for (Pipe pipe : pipes) {
                if (pipe.getBounds().intersects(birdRect)) gameOver = true;
                if (!pipe.passed && !pipe.isTop && pipe.x + pipe.width < birdX) {
                    pipe.passed = true;
                    score++;
                    if (score >= WIN_SCORE) gameWon = true;
                }
            }

            if (birdY > boardHeight - birdHeight) gameOver = true;
        }
        repaint();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Background
        g2d.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);

        // Pipes
        for (Pipe pipe : pipes) {
            Image img = pipe.isTop ? topPipeImg : bottomPipeImg;
            g2d.drawImage(img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }

        // Bird
        g2d.drawImage(birdImg, birdX, birdY, birdWidth, birdHeight, null);

        // Score
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Score: " + score, 10, 40);

        // Game messages
        if (!started) {
            g2d.setFont(new Font("Arial", Font.BOLD, 28));
            g2d.setColor(Color.YELLOW);
            g2d.drawString("Press SPACE to Start", 50, boardHeight / 2);
        } else if (gameWon) {
            g2d.setColor(Color.GREEN);
            g2d.setFont(new Font("Arial", Font.BOLD, 28));
            g2d.drawString("YOU SAVED LIFE", 60, boardHeight / 2);
        } else if (gameOver) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 28));
            g2d.drawString("YOU KILLED", 80, boardHeight / 2);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!started) {
                started = true;
                velocityY = jumpStrength;
                return;
            }

            if (gameOver || gameWon) {
                // 2-second restart delay
                new javax.swing.Timer(2000, event -> {
                    birdY = boardHeight / 2 - 100;
                    velocityY = 0;
                    pipes.clear();
                    score = 0;
                    gameOver = false;
                    gameWon = false;
                    started = false;
                    ((Timer) event.getSource()).stop();
                    repaint();
                }).start();
            } else {
                velocityY = jumpStrength;
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}
