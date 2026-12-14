
package snakegame;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    // Screen Settings
    static final int SCREEN_WIDTH = 1300;
    static final int SCREEN_HEIGHT = 750;
    static final int UNIT_SIZE = 50;

    static final int GAME_UNITS =
            (SCREEN_WIDTH * SCREEN_HEIGHT) /
            (UNIT_SIZE * UNIT_SIZE);

    static final int DELAY = 175;

    // Snake Data
    final int x[] = new int[GAME_UNITS];
    final int y[] = new int[GAME_UNITS];

    int bodyParts = 6;
    int applesEaten = 0;

    // Apple Position
    int appleX;
    int appleY;

    // Direction
    char direction = 'R';

    boolean running = false;

    Timer timer;
    Random random;

    // Constructor
    public GamePanel() {

        random = new Random();

        this.setPreferredSize(
                new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT)
        );

        this.setBackground(Color.BLACK);
        this.setFocusable(true);

        this.addKeyListener(new MyKeyAdapter());

        startGame();
    }

    // Start Game
    public void startGame() {

        // Initial Snake Position
        for (int i = 0; i < bodyParts; i++) {

            x[i] = (5 - i) * UNIT_SIZE;
            y[i] = 5 * UNIT_SIZE;

        }

        newApple();

        running = true;

        timer = new Timer(DELAY, this);
        timer.start();
    }

    // Drawing
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        draw(g);
    }

    public void draw(Graphics g) {

        if (running) {

            // Draw Apple
            g.setColor(Color.RED);

            g.fillOval(
                    appleX,
                    appleY,
                    UNIT_SIZE,
                    UNIT_SIZE
            );

            // Draw Snake
            for (int i = 0; i < bodyParts; i++) {

                if (i == 0) {

                    // Snake Head
                    g.setColor(Color.GREEN);

                } else {

                    // Snake Body
                    g.setColor(new Color(45, 180, 0));

                }

                g.fillRect(
                        x[i],
                        y[i],
                        UNIT_SIZE,
                        UNIT_SIZE
                );
            }

            // Draw Score
            g.setColor(Color.RED);

            g.setFont(
                    new Font("Arial", Font.BOLD, 30)
            );

            FontMetrics metrics = getFontMetrics(g.getFont());

            String score = "Score: " + applesEaten;

            g.drawString(
                    score,
                    (SCREEN_WIDTH -
                    metrics.stringWidth(score)) / 2,
                    35
            );

        } else {

            gameOver(g);

        }
    }

    // Generate New Apple
    public void newApple() {

        boolean onSnake;

        do {

            appleX = random.nextInt(
                    SCREEN_WIDTH / UNIT_SIZE
            ) * UNIT_SIZE;

            appleY = random.nextInt(
                    SCREEN_HEIGHT / UNIT_SIZE
            ) * UNIT_SIZE;

            onSnake = false;

            for (int i = 0; i < bodyParts; i++) {

                if (appleX == x[i] && appleY == y[i]) {

                    onSnake = true;
                    break;

                }
            }

        } while (onSnake);

    }

    // Move Snake
    public void move() {

        for (int i = bodyParts - 1; i > 0; i--) {

            x[i] = x[i - 1];
            y[i] = y[i - 1];

        }

        switch (direction) {

            case 'U':
                y[0] -= UNIT_SIZE;
                break;

            case 'D':
                y[0] += UNIT_SIZE;
                break;

            case 'L':
                x[0] -= UNIT_SIZE;
                break;

            case 'R':
                x[0] += UNIT_SIZE;
                break;

        }
    }

    // Check Apple
    public void checkApple() {

        if (x[0] == appleX && y[0] == appleY) {

            if (bodyParts < GAME_UNITS) {
                bodyParts++;
            }

            applesEaten++;

            newApple();

        }
    }

    // Check Collisions
    public void checkCollisions() {

        // Snake Head With Body
        for (int i = 1; i < bodyParts; i++) {

            if (x[0] == x[i] && y[0] == y[i]) {

                running = false;

            }
        }

        // Left Border
        if (x[0] < 0) {
            running = false;
        }

        // Right Border
        if (x[0] >= SCREEN_WIDTH) {
            running = false;
        }

        // Top Border
        if (y[0] < 0) {
            running = false;
        }

        // Bottom Border
        if (y[0] >= SCREEN_HEIGHT) {
            running = false;
        }

        if (!running) {
            timer.stop();
        }
    }

    // Game Over
    public void gameOver(Graphics g) {

        // Score
        g.setColor(Color.RED);

        g.setFont(
                new Font("Arial", Font.BOLD, 35)
        );

        FontMetrics metrics1 = getFontMetrics(g.getFont());

        String score = "Score: " + applesEaten;

        g.drawString(
                score,
                (SCREEN_WIDTH -
                metrics1.stringWidth(score)) / 2,
                50
        );

        // Game Over
        g.setFont(
                new Font("Arial", Font.BOLD, 75)
        );

        FontMetrics metrics2 = getFontMetrics(g.getFont());

        String message = "Game Over";

        g.drawString(
                message,
                (SCREEN_WIDTH -
                metrics2.stringWidth(message)) / 2,
                SCREEN_HEIGHT / 2
        );

        // Restart Instructions
        g.setFont(
                new Font("Arial", Font.PLAIN, 25)
        );

        String restart = "Press R to Restart";

        FontMetrics metrics3 = getFontMetrics(g.getFont());

        g.drawString(
                restart,
                (SCREEN_WIDTH -
                metrics3.stringWidth(restart)) / 2,
                SCREEN_HEIGHT / 2 + 60
        );
    }

    // Timer Event
    @Override
    public void actionPerformed(ActionEvent e) {

        if (running) {

            move();

            checkApple();

            checkCollisions();

        }

        repaint();
    }

    // Restart Game
    public void restartGame() {

        timer.stop();

        bodyParts = 6;
        applesEaten = 0;

        direction = 'R';

        for (int i = 0; i < GAME_UNITS; i++) {
            x[i] = 0;
            y[i] = 0;
        }

        startGame();

        repaint();
    }

    // Keyboard Controls
    public class MyKeyAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {

            switch (e.getKeyCode()) {

                case KeyEvent.VK_LEFT:

                    if (direction != 'R') {
                        direction = 'L';
                    }

                    break;

                case KeyEvent.VK_RIGHT:

                    if (direction != 'L') {
                        direction = 'R';
                    }

                    break;

                case KeyEvent.VK_UP:

                    if (direction != 'D') {
                        direction = 'U';
                    }

                    break;

                case KeyEvent.VK_DOWN:

                    if (direction != 'U') {
                        direction = 'D';
                    }

                    break;

                case KeyEvent.VK_R:

                    if (!running) {
                        restartGame();
                    }

                    break;

            }
        }
    }
}
