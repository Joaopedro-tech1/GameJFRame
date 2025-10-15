package APS_4sem;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Random;


public class GamePanel extends JPanel implements ActionListener {

    static final int SCREEN_WIDTH = 600;
    static final int SCREEN_HEIGHT = 600;
    static final int UNIT_SIZE = 25; //tamanho da tela
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 120; // velocidade do jogo em milissegundos (quanto menor, mais rápido)

    //Condiçõa da cobrinha 
    final int x[] = new int[GAME_UNITS]; // posições X do corpo
    final int y[] = new int[GAME_UNITS]; // posições Y do corpo
    int bodyParts = 6;                    // tamanho inicial da cobrinha
    int applesEaten = 0;                  // pontuação
    int appleX;                           // posição maçã X
    int appleY;                           // posição maçã Y
    char direction = 'R';                 // direção inicial: 'R' = direita
    boolean running = false;              // estado do jogo
    Timer timer;
    Random random;

    public GamePanel() {
        random = new Random();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter()); // captura teclado
        startGame();
    }

    // Inicia o jogo: cria maçã, marca running e inicia o timer
    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }

    //Nesta parte está a criação de uma nova maçã em um ponto aleatorio da tela
    public void newApple() {
        appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
        appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
    }

    //Sobrescreve paintComponent para desenhar o jogo
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    //Interface da cobrinha, maçã e tela de game over
    public void draw(Graphics g) {
        if (running) {
            //maçã
            g.setColor(Color.red);
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            // cobrinha
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) { // cabeça
                    g.setColor(Color.green.brighter());
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                } else { // corpo
                    g.setColor(new Color(45, 180, 0));
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }

            // Interface da pontuação no topo da tela
            g.setColor(Color.white);
            g.setFont(new Font("Ink Free", Font.BOLD, 18));
            FontMetrics metrics = getFontMetrics(g.getFont());
            String scoreText = "Score: " + applesEaten;
            g.drawString(scoreText, (SCREEN_WIDTH - metrics.stringWidth(scoreText)) / 2, g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }

    // Move a cobrinha: as posições do corpo seguem a cabeça
    public void move() {
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        switch (direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }

    // Verificação se a cobrinha comeu a maçã
    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
        }
    }

    //Verificação se a cobrina teve colisões com as bordas da tela ou consigo mesmo
    public void checkCollisions() {
        //Colisão com o próprio corpo
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }

        //Colisão com bordas
        if (x[0] < 0) running = false;
        if (x[0] >= SCREEN_WIDTH) running = false;
        if (y[0] < 0) running = false;
        if (y[0] >= SCREEN_HEIGHT) running = false;

        if (!running) {
            timer.stop();
        }
    }

    // Desenha tela de Game Over com pontuação
    public void gameOver(Graphics g) {
        //Placar
        g.setColor(Color.white);
        g.setFont(new Font("Ink Free", Font.BOLD, 18));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        String scoreText = "Score: " + applesEaten;
        g.drawString(scoreText, (SCREEN_WIDTH - metrics1.stringWidth(scoreText)) / 2, g.getFont().getSize());

        //Tela funal do game 
        g.setColor(Color.red);
        g.setFont(new Font("Ink Free", Font.BOLD, 48));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        String gameOverText = "Game Over";
        g.drawString(gameOverText, (SCREEN_WIDTH - metrics2.stringWidth(gameOverText)) / 2, SCREEN_HEIGHT / 2);

        //Mwnsagem com instruçôes para reiniciar
        g.setColor(Color.white);
        g.setFont(new Font("Ink Free", Font.PLAIN, 18));
        String restartText = "Pressione R para reiniciar";
        g.drawString(restartText, (SCREEN_WIDTH - getFontMetrics(g.getFont()).stringWidth(restartText)) / 2,
                (SCREEN_HEIGHT / 2) + 40);
    }

    // Chamado a cada tick do Timer
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkApple();
            checkCollisions();
        }
        repaint(); // solicita redesenho do painel
    }

    //Captura de teclado para evita reversão instantânea de direção
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') direction = 'L';
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') direction = 'R';
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') direction = 'U';
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') direction = 'D';
                    break;
                case KeyEvent.VK_R:
                    //Reiniciar o jogo quando em Game Over
                    if (!running) {
                        resetGame();
                    }
                    break;
            }
        }
    }

    // Reinicia variáveis para um novo jogo
    public void resetGame() {
        bodyParts = 6;
        applesEaten = 0;
        direction = 'R';
        // zera posições (opcional)
        for (int i = 0; i < x.length; i++) {
            x[i] = 0;
            y[i] = 0;
        }
        startGame();
    }
}
