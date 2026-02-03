package SnakeGame.Controller;

import java.awt.*;
import java.awt.event.*;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import java.applet.*;
import java.io.*;


public class GameBoard extends JPanel implements ActionListener, KeyListener {

    int boardWidth;
    int boardHeight;
    int tileSize = 25;

    private Image imageApple;
    private Image imageSnakeHead;
    private Image imageSnakeBody;
    private AudioClip backGroundMusic;
    private AudioClip lessLifeSound;
    private AudioClip foodSound;
    private AudioClip soundMove;
    private AudioClip gameOverSound;

    private int oldHeadX, oldHeadY;
    private int oldTailX, oldTailY;
    private boolean foodEatenThisCycle = false;

    private class Tile {
        int x;
        int y;

        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }

    }

    //Food
    Random random;
    Tile food;

    //Snake
    Tile snakeHead;
    ArrayList<Tile> snakeBody;

    //Game Logic
    Timer gameLoop;
    int velocityX;
    int velocityY;
    boolean gameOver = false;
    private int lives = 3;


    GameBoard(int boardWidth, int boardHeight) throws MalformedURLException {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;
        setPreferredSize(new Dimension(this.boardWidth, this.boardHeight));
        setBackground(Color.black);
        addKeyListener(this);
        setFocusable(true);
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocus();
            }
        });

        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<Tile>();

        food = new Tile(10, 10);
        random = new Random();
        placeFood();

        velocityX = 0;
        velocityY = 0;

        gameLoop = new Timer(110, this);
//        gameLoop.start();

        try {
            java.net.URL imageURL = getClass().getResource("/SnakeGame/Images/maca.png");
            if (imageURL != null) {
                ImageIcon icon = new ImageIcon(imageURL);
                Image tempImage = icon.getImage();
                imageApple = tempImage.getScaledInstance(tileSize, tileSize, Image.SCALE_DEFAULT);
            }
        } catch (Exception e) {
            System.out.println("Error");
        }

        try {
            java.net.URL imageURL = getClass().getResource("/SnakeGame/Images/snakehead.png");
            if (imageURL != null) {
                ImageIcon icon = new ImageIcon(imageURL);
                Image tempImage = icon.getImage();
                imageSnakeHead = tempImage.getScaledInstance(tileSize, tileSize, Image.SCALE_DEFAULT);
            }
        } catch (Exception e) {
            System.out.println("Error");
        }

        try {
            java.net.URL imageURL = getClass().getResource("/SnakeGame/Images/bodysnake.png");
            if (imageURL != null) {
                ImageIcon icon = new ImageIcon(imageURL);
                Image tempImage = icon.getImage();
                imageSnakeBody = tempImage.getScaledInstance(tileSize, tileSize, Image.SCALE_DEFAULT);
            }
        } catch (Exception e) {
            System.out.println("Error");
        }

        try {
            File file = new File("src/SnakeGame/Sounds/deep_sound.wav");
            java.net.URL url = file.toURL();
            backGroundMusic = Applet.newAudioClip(url);
            backGroundMusic.loop();
        } catch (Exception e) {
            System.out.println("Error");
        }

        try {
            File file = new File("src/SnakeGame/Sounds/lesslife.wav");
            java.net.URL url = file.toURL();
            lessLifeSound = Applet.newAudioClip(url);
        } catch (Exception e) {
            System.out.println("Error");
        }
        try {
            File file = new File("src/SnakeGame/Sounds/gameOver.wav");
            java.net.URL url = file.toURL();
            gameOverSound = Applet.newAudioClip(url);
        } catch (Exception e) {
            System.out.println("Error");
        }
        try {
            File file = new File("src/SnakeGame/Sounds/food.wav");
            java.net.URL url = file.toURL();
            foodSound = Applet.newAudioClip(url);
        } catch (Exception e) {
            System.out.println("Error");
        }

        try {
            File file = new File("src/SnakeGame/Sounds/move.wav");
            java.net.URL url = file.toURL();
            soundMove = Applet.newAudioClip(url);
        } catch (Exception e) {
            System.out.println("Error");
        }
    }

    //Advisors
    public boolean isGameOver() {
        return gameOver;
    }

    public int getVelocityX() {
        return velocityY;
    }

    public int getVelocityY() {
        return velocityX;
    }

    public void startMovement() {
        if (velocityX == 0 && velocityY == 0) {
            velocityX = 0;
            velocityY = 1;
            requestFocus();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        //Grid
//        for (int i = 0; i < boardWidth / tileSize; i++) {
//            g.drawLine(i * tileSize, 0, i * tileSize, boardHeight);
//            g.drawLine(0, i * tileSize, boardWidth, i * tileSize);
//        }

        //Food
        if (imageApple != null) {
            g.drawImage(imageApple, food.x * tileSize + 1, food.y * tileSize, this);
        } else {
            g.setColor(Color.RED);
            g.fillOval(food.x * tileSize + 5, food.y * tileSize + 5, tileSize - 10, tileSize - 10);
        }

        //SnakeHead
        if (imageSnakeHead != null) {
            g.drawImage(imageSnakeHead, snakeHead.x * tileSize, snakeHead.y * tileSize, this);
        }


        //Snake Body
        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakePart = snakeBody.get(i);
            if (imageSnakeBody != null) {
                g.drawImage(imageSnakeBody, snakePart.x * tileSize + 1, snakePart.y * tileSize, tileSize, tileSize, this);
            } else {
                g.fill3DRect(snakePart.x * tileSize, snakePart.y * tileSize, tileSize, tileSize, true);
            }
        }


        //Score
        g.setFont(new Font("Dialog", Font.BOLD, 20));
        if (gameOver) {
            g.setColor(Color.RED);
            g.drawString("GameOver! \u2606 : " + String.valueOf(snakeBody.size()), tileSize * 9, tileSize * 10);
        } else {
            g.setColor(Color.GREEN);
            g.drawString("\u2606 : " + String.valueOf(snakeBody.size()), tileSize - 16, tileSize);
//            g.setColor(Color.RED);
//            g.drawString("\u2764 : " + String.valueOf(lives), tileSize - 16, tileSize * 2);
            int startX = tileSize - 16;
            int heartSpacing = 25;

            for (int i = 0; i < lives; i++) {
                g.setColor(Color.RED);
                g.drawString("\u2764", startX + (i * heartSpacing), tileSize * 2);
            }
        }
    }

    public void placeFood() {
        boolean collisionDetected;

        //Reserved area
        final int RESTRICTED_AREA_X = 4;
        final int RESTRICTED_AREA_Y = 2;

        do {
            food.x = random.nextInt(boardWidth / tileSize);
            food.y = random.nextInt(boardHeight / tileSize);

            collisionDetected = false;

            // checks for reserved area collision
            if (food.x < RESTRICTED_AREA_X && food.y < RESTRICTED_AREA_Y) {
                collisionDetected = true;
            }

            // checks for head collision
            if (collision(food, snakeHead)) {
                collisionDetected = true;
            }

            // checks for body collision
            for (int i = 0; i < snakeBody.size(); i++) {
                Tile snakePart = snakeBody.get(i);
                if (collision(food, snakePart)) {
                    collisionDetected = true;
                    break; // found a collision, break
                }
            }
        } while (collisionDetected);

    }

    public boolean collision(Tile tile1, Tile tile2) {
        return tile1.x == tile2.x && tile1.y == tile2.y;
    }

    private void resetSnake() {
//        int oldSize = snakeBody.size();
//        int newSize = oldSize / 2;

        snakeHead.x = random.nextInt(boardWidth / tileSize);
        snakeHead.y = random.nextInt(boardHeight / tileSize);

        lessLifeSound.play();

        snakeBody = new ArrayList();

//        for (int i = 0; i < newSize; i++) {
//            snakeBody.add(new Tile(0,0));
//        }

        velocityX = 0;
        velocityY = 0;
        gameLoop.setDelay(110);
    }

    public void resetGame() {
        gameOver = false;
        lives = 3;

        resetSnake();
        placeFood();
        velocityX = 1;
        velocityY = 0;

        if (gameLoop != null) {
            gameLoop.start();

            backGroundMusic.loop();
            requestFocus();
            repaint();
        }
    }

    public void move() {

        oldTailX = snakeHead.x;
        oldTailY = snakeHead.y;
        foodEatenThisCycle = false;

        if (!snakeBody.isEmpty()) {
            Tile tail = (Tile) snakeBody.get(snakeBody.size() - 1);
            oldTailX = tail.x;
            oldTailY = tail.y;
        } else {
            // Se a cobra tiver tamanho 1, a "cauda" antiga é a cabeça antiga
            oldTailX = oldHeadX;
            oldTailY = oldHeadY;
        }

        // Eat Food
        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            foodSound.play();
            placeFood();

            // Increment Speed Snake
            int currentScore = snakeBody.size();
            int initialDelay = 110;
            int speedIncrement = 2;
            int minDelay = 40;

            int newDelay = initialDelay - (currentScore * speedIncrement);

            if (newDelay < minDelay) {
                newDelay = minDelay;
            }

            foodEatenThisCycle = true;

            gameLoop.setDelay(newDelay);
        }


        //Snake Body
        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Tile snakePart = snakeBody.get(i);
            if (i == 0) {
                snakePart.x = snakeHead.x;
                snakePart.y = snakeHead.y;
            } else {
                Tile prevSnakePart = snakeBody.get(i - 1);
                snakePart.x = prevSnakePart.x;
                snakePart.y = prevSnakePart.y;
            }
        }

        //Snake Head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        //Game Over Conditions
        boolean collisionDetected = false;

        for (int i = 0; i < snakeBody.size(); i++) {
            Tile snakePart = snakeBody.get(i);
            if (collision(snakeHead, snakePart)) {
                collisionDetected = true;
            }
        }
        if (snakeHead.x * tileSize < 0 || snakeHead.x * tileSize > boardWidth ||
                snakeHead.y * tileSize < 0 || snakeHead.y * tileSize > boardHeight) {
            collisionDetected = true;

        }
        if (collisionDetected) {
            if (lives > 1) {
                lives--;
                resetSnake();
            } else {
                lives = 0;
                gameOverSound.play();
                gameOver = true;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
//        if (e.getActionCommand() != null) {
//            String command = e.getActionCommand();
//            if (command.equals("START GAME")) {
//                if (!gameLoop.isRunning() && !gameOver) {
//                    gameLoop.start();
//                    requestFocus();
//                } else if (command.equals("RESTART GAME")) {
//                    lives = 3;
//                    gameOver = false;
//                    snakeBody.clear();
//                    resetSnake();
//                    placeFood();
//                    gameLoop.start();
//                    requestFocus();
//                }
//            }
//        }
        if (gameLoop.isRunning()) {
            move();

            int newHeadX = snakeHead.x;
            int newHeadY = snakeHead.y;

            int minX = Math.min(oldHeadX, newHeadX);
            int minY = Math.min(oldHeadY, newHeadY);
            minX = Math.min(minX, oldTailX);
            minY = Math.min(minY, oldTailY);

            int maxX = Math.max(oldHeadX, newHeadX);
            int maxY = Math.max(oldHeadY, newHeadY);
            maxX = Math.max(maxX, oldTailX);
            maxY = Math.max(maxY, oldTailY);

            if (foodEatenThisCycle) {
                minX = Math.min(minX, food.x);
                minY = Math.min(minY, food.y);
                maxX = Math.max(maxX, food.x);
                maxY = Math.max(maxY, food.y);
            }

            int x = minX * tileSize;
            int y = minY * tileSize;
            int w = (maxX - minX + 1) * tileSize;
            int h = (maxY - minY + 1) * tileSize;

            Rectangle affectedArea = new Rectangle(x, y, w, h);
            repaint(affectedArea);

        }

        repaint();
        if (gameOver) {
            gameLoop.stop();
            backGroundMusic.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0;
            velocityY = -1;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0;
            velocityY = 1;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1;
            velocityY = 0;
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1;
            velocityY = 0;
        }
        if (soundMove != null) {
            soundMove.play();
        }
    }

    // Do not need
    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}
