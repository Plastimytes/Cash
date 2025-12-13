import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * A simple 2D game that simulates a 3D "chase view" perspective
 * using scaling and translation, similar to classic arcade racers.
 */
public class ArcadeRacer extends JPanel implements ActionListener, KeyListener {

    private final int SCREEN_WIDTH = 800;
    private final int SCREEN_HEIGHT = 600;
    private final Timer gameLoop;
    
    // --- Game State Variables ---
    private double playerSpeed = 0; // Current speed
    private final double MAX_SPEED = 20;
    private final double ACCELERATION = 0.5;
    private final double FRICTION = 0.2;
    
    private double carX = SCREEN_WIDTH / 2.0; // Player car's horizontal position
    private final double MAX_TURN_RATE = 15;
    private final double TURN_FACTOR = 0.5;
    
    private boolean accelerating = false;
    private boolean braking = false;
    private boolean steeringLeft = false;
    private boolean steeringRight = false;
    
    // --- Track Variables (Simulating the 3D effect) ---
    // The road's width at the horizon (top) and the screen bottom (near)
    private final int HORIZON_Y = 150;
    private final int ROAD_WIDTH_TOP = 50;
    private final int ROAD_WIDTH_BOTTOM = 600;

    public ArcadeRacer() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(new Color(135, 206, 235)); // Sky blue background
        setFocusable(true);
        addKeyListener(this);
        
        // Game loop runs 60 times per second (60 FPS)
        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start();
    }

    // --- 1. Game Loop Update (Movement and Physics) ---
    @Override
    public void actionPerformed(ActionEvent e) {
        // Apply acceleration/braking
        if (accelerating) {
            playerSpeed = Math.min(MAX_SPEED, playerSpeed + ACCELERATION);
        } else if (braking) {
            playerSpeed = Math.max(-MAX_SPEED / 2, playerSpeed - ACCELERATION * 1.5); // Quicker braking
        }
        
        // Apply friction when not actively accelerating/braking
        if (!accelerating && !braking) {
            if (playerSpeed > 0) {
                playerSpeed = Math.max(0, playerSpeed - FRICTION);
            } else if (playerSpeed < 0) {
                playerSpeed = Math.min(0, playerSpeed + FRICTION);
            }
        }
        
        // Apply steering
        if (playerSpeed > 0) { // Only steer when moving forward
            double effectiveTurnRate = (playerSpeed / MAX_SPEED) * MAX_TURN_RATE;
            
            if (steeringLeft) {
                carX -= effectiveTurnRate;
            } else if (steeringRight) {
                carX += effectiveTurnRate;
            }
        }
        
        // Keep car within boundaries (road simulation)
        carX = Math.max(ROAD_WIDTH_BOTTOM / 2, carX);
        carX = Math.min(SCREEN_WIDTH - ROAD_WIDTH_BOTTOM / 2, carX);

        repaint();
    }

    // --- 2. Rendering (Drawing the "3D" Scene) ---
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Set rendering hints for smoother graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // A. Draw the Track (The key to the perspective effect)
        g2d.setColor(Color.DARK_GRAY);
        int[] xPointsRoad = {
            (SCREEN_WIDTH - ROAD_WIDTH_TOP) / 2,
            (SCREEN_WIDTH + ROAD_WIDTH_TOP) / 2,
            (SCREEN_WIDTH + ROAD_WIDTH_BOTTOM) / 2,
            (SCREEN_WIDTH - ROAD_WIDTH_BOTTOM) / 2
        };
        int[] yPointsRoad = {HORIZON_Y, HORIZON_Y, SCREEN_HEIGHT, SCREEN_HEIGHT};
        g2d.fillPolygon(xPointsRoad, yPointsRoad, 4);
        
        // B. Draw the Road Lines (Visualizing speed and movement)
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(5));
        
        // Use player speed to animate the dashed lines (scrolling effect)
        int dashLength = 50;
        int gapLength = 50;
        int totalPatternLength = dashLength + gapLength;
        int offset = (int) (System.currentTimeMillis() / 100 * (playerSpeed / 10.0)) % totalPatternLength;
        
        for (int y = HORIZON_Y; y < SCREEN_HEIGHT; y += totalPatternLength) {
            int currentY = y - offset;
            if (currentY < HORIZON_Y) continue;
            
            // Calculate width and position based on perspective (y-coordinate)
            double ratio = (double) (currentY - HORIZON_Y) / (SCREEN_HEIGHT - HORIZON_Y);
            int currentRoadWidth = (int) (ROAD_WIDTH_TOP + (ROAD_WIDTH_BOTTOM - ROAD_WIDTH_TOP) * ratio);
            int lineX = SCREEN_WIDTH / 2;
            
            // Draw a vertical dash that increases in size as it gets closer
            g2d.fillRect(lineX - 5, currentY, 10, (int) (dashLength * ratio));
        }

        // C. Draw the Player Car (always fixed at the bottom of the screen)
        int carDrawX = (int) carX - 30; // Center the car drawing
        int carDrawY = SCREEN_HEIGHT - 100;
        
        // Body (Red color from the image)
        g2d.setColor(new Color(200, 0, 0));
        g2d.fillRect(carDrawX, carDrawY, 60, 80);
        
        // Rear Window
        g2d.setColor(Color.GRAY);
        g2d.fillRect(carDrawX + 10, carDrawY + 10, 40, 20);
        
        // Spoiler (Black)
        g2d.setColor(Color.BLACK);
        g2d.fillRect(carDrawX - 10, carDrawY, 80, 5);

        // D. Draw HUD (Speedometer)
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 24));
        g2d.drawString(String.format("SPEED: %d MPH", (int) (playerSpeed * 5)), 10, 30);
    }

    // --- 3. Input Handling (KeyListener implementation) ---
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) {
            accelerating = true;
        } else if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) {
            braking = true;
        } else if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            steeringLeft = true;
        } else if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            steeringRight = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) {
            accelerating = false;
        } else if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) {
            braking = false;
        } else if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
            steeringLeft = false;
        } else if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
            steeringRight = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }

    // --- 4. Main Method (Setup the JFrame window) ---
    public static void main(String[] args) {
        JFrame frame = new JFrame("Simple Arcade Racer (Simulated 3D)");
        ArcadeRacer game = new ArcadeRacer();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Center on screen
        frame.setVisible(true);
        game.requestFocusInWindow(); // Ensure input focus
    }
}