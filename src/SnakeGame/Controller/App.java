package SnakeGame.Controller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLOutput;

public class App {

    public static void main(String[] args) throws Exception {
        int boardWidth = 600;
        int boardHeight = boardWidth;

        // Basic config wind
        JFrame frame = new JFrame("SNAKE GAME 🐍");
        frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GameBoard gameBoard = new GameBoard(boardWidth, boardHeight);

//        gameBoard.setVisible(false);

        //Buttons
        JPanel buttonPanel = new JPanel();

        JButton startButton = new JButton("START");
        JButton restartButton = new JButton("RESTART");

        //Listener START button
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameBoard.isGameOver()) {
                    if (!gameBoard.gameLoop.isRunning()) {
                        gameBoard.gameLoop.start();
                    }
//                    gameBoard.setVisible(true);
                    gameBoard.getParent().revalidate();
                    gameBoard.getParent().repaint();
                    frame.pack();
                    gameBoard.requestFocus();
                    gameBoard.startMovement();
                }
            }
        });

        //Listener RESTART button
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameBoard.isGameOver()) {
                    gameBoard.resetGame();
                    gameBoard.requestFocus();

                }
            }
        });

        //Panel buttons
        buttonPanel.add(startButton);
        buttonPanel.add(restartButton);
        buttonPanel.setBackground(Color.DARK_GRAY);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(gameBoard, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        frame.add(mainPanel);
        frame.pack();
        gameBoard.requestFocus();
    }
}
