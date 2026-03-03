
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int boardWidth = 360;
    int boardHeight = 640;

    // Images
    Image backgroundImg;
    Image birdImg;

    // Bird properties
    int birdx = boardWidth / 8;
    int birdy = boardHeight / 2;
    int birdWidth = 34;
    int birdHeight = 24;

    class Bird {
        int x = birdx;
        int y = birdy;
        int width = birdWidth;
        int height = birdHeight;
        Image img;

        Bird(Image img) {
            this.img = img;
        }
    }

    // Pipes
    int pipex = boardWidth;
    int pipeY = 0;
    int pipeWidth = 64; // scaled by 1/6
    int pipeHeight = 512;

    class Pipe{
        int x = pipex;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false;

        Pipe(Image img){
            this.img = img;
        }
    }


    // game logic
    Bird bird;
    int velocityX = -4;// move the pipe to the left speed
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes;


    Timer gameLoop;
    Timer placePipTimer;

    boolean gameOver = false;

    Image topPipeImg;
    Image bottomPipeImg;


    FlappyBird() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setFocusable(true);
        addKeyListener(this);

        backgroundImg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();


        topPipeImg = new ImageIcon(getClass().getResource("./topPipe.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./bottomPipe.png")).getImage();


        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        placePipTimer = new Timer(1500, new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                placePipes();
            }
        });
        placePipTimer.start();

        // Game loop
        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();
    }

    public void placePipes(){

        int randomPipeY = (int)(pipeY - pipeHeight/4- Math.random()*(pipeHeight/2));
        int openingSpace = boardHeight/4;

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);

        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace;
        pipes.add(bottomPipe);

    }

    // public void placePipes() {
    //     int minHeight = 100;
    //     int maxHeight = 300;
    //     int gap = 150; // Space between pipes

    //     int randomHeight = minHeight + (int) (Math.random() * (maxHeight - minHeight));

    //     // Top pipe
    //     Pipe topPipe = new Pipe(topPipeImg);
    //     topPipe.x = boardWidth;
    //     topPipe.y = randomHeight - pipeHeight;
    //     pipes.add(topPipe);

    //     // Bottom pipe
    //     Pipe bottomPipe = new Pipe(bottomPipeImg);
    //     bottomPipe.x = boardWidth;
    //     bottomPipe.y = randomHeight + gap;
    //     pipes.add(bottomPipe);
    // }


    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(backgroundImg, 0, 0, boardWidth, boardHeight, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);

        for(int i=0; i<pipes.size(); i++){
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x,pipe.y,pipe.width,pipe.height, null);
        }
    }

    // public void move() {
    //     velocityY += gravity;
    //     bird.y += velocityY;
    //     bird.y = Math.max(bird.y, 0);

    //     //pipes
    //     for(int i=0; i<pipes.size(); i++){
    //         Pipe pipe = pipes.get(i);
    //         pipe.x +=velocityX;
    //     }

    //     if(bird.y > boardHeight){
    //         gemeOver = true;
    //     }
    // }

    public void move() {
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0); // Prevent bird from going above the screen

        // Pipes movement
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

            // Collision detection
            if (bird.x < pipe.x + pipe.width &&
                    bird.x + bird.width > pipe.x &&
                    bird.y < pipe.y + pipe.height &&
                    bird.y + bird.height > pipe.y) {
                gameOver = true;
            }
        }

        // Game over if bird touches the ground
        if (bird.y >= boardHeight - birdHeight) {
            gameOver = true;
        }
    }



    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if(gameOver){
            placePipTimer.stop();
            gameLoop.stop();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -9;
            if(gameOver){
                bird.y = birdy;
                velocityY = 0;
                pipes.clear();
                //score = 0;
                gameOver = false;
                gameLoop.start();
                placePipTimer.start();
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}
}


