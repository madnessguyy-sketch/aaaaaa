import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // Screen Layout Configuration
    private final int WIDTH = 800;
    private final int HEIGHT = 400;
    private final int GROUND_Y = 220;

    private Timer timer;

    // Physics Engine Settings
    private final int GRAVITY = 1;
    private final int JUMP_STRENGTH = -16;
    private final int MOVE_SPEED = 5;
    private final int PLAYER_WIDTH = 40;
    private final int PLAYER_HEIGHT = 80;

    // Weapon Profiles (Damage, Range, Speed Cooldown)
    private final String[] WEAPON_NAMES = {"Fists", "Sword", "Spear"};
    private final int[] WEAPON_DAMAGE = {10, 18, 12};
    private final int[] WEAPON_RANGE  = {55, 80, 110};
    private final int[] WEAPON_SPEED  = {15, 25, 30};

    // Weapon Selection Index (0=Fists, 1=Sword, 2=Spear)
    private int p1WeaponIndex = 1; // Player 1 defaults to Sword
    private int p2WeaponIndex = 0; // Bot defaults to Fists

    // Player 1 States (Controlled by You)
    private int p1X = 150, p1Y = GROUND_Y;
    private int p1VelY = 0;
    private boolean p1IsJumping = false;
    private int p1Health = 100;
    private boolean p1Left, p1Right, p1Attacking;
    private int p1Dir = 1;
    private int p1HitStun = 0;
    private int p1AttackCooldown = 0;

    // Player 2 States (Controlled by AI Bot)
    private int p2X = 600, p2Y = GROUND_Y;
    private int p2VelY = 0;
    private boolean p2IsJumping = false;
    private int p2Health = 100;
    private boolean p2Left, p2Right, p2Attacking;
    private int p2Dir = -1;
    private int p2HitStun = 0;
    private int p2AttackCooldown = 0;

    public GamePanel() {
        this.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        this.setBackground(new Color(25, 25, 25));
        this.setFocusable(true);
        this.addKeyListener(this);

        // Standard 60 FPS Game Engine Loop
        timer = new Timer(16, this);
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw Stage Arena floor
        g.setColor(new Color(55, 55, 65));
        g.fillRect(0, GROUND_Y + PLAYER_HEIGHT, WIDTH, HEIGHT - (GROUND_Y + PLAYER_HEIGHT));

        // Render Head-up Display (Health bars and Weapon data)
        drawUI(g);

        // Render Fighter 1 (Flashes white when damaged)
        Color p1Color = (p1HitStun > 0) ? Color.WHITE : Color.CYAN;
        drawStickman(g, p1X, p1Y, p1Color, p1Dir, p1Attacking, WEAPON_RANGE[p1WeaponIndex]);

        // Render Fighter 2 / Bot
        Color p2Color = (p2HitStun > 0) ? Color.WHITE : Color.RED;
        drawStickman(g, p2X, p2Y, p2Color, p2Dir, p2Attacking, WEAPON_RANGE[p2WeaponIndex]);

        // Display Game Over Overlays
        if (p1Health <= 0 || p2Health <= 0) {
            g.setFont(new Font("Impact", Font.PLAIN, 60));
            g.setColor(Color.YELLOW);
            String winner = p1Health <= 0 ? "BOT WINS!" : "PLAYER 1 WINS!";
            g.drawString(winner, WIDTH / 2 - 130, HEIGHT / 2);
            timer.stop();
        }
    }

    private void drawUI(Graphics g) {
        g.setFont(new Font("Courier New", Font.BOLD, 14));

        // Player 1 Metrics Display
        g.setColor(Color.CYAN);
        g.drawString("P1 (You) Weapon: " + WEAPON_NAMES[p1WeaponIndex] + " [Press 1,2,3 to Switch]", 20, 25);
        g.setColor(Color.DARK_GRAY);
        g.fillRect(20, 35, 200, 20);
        g.setColor(Color.CYAN);
        g.fillRect(20, 35, p1Health * 2, 20);

        // Player 2 / Bot Metrics Display
        g.setColor(Color.RED);
        g.drawString("P2 (AI Bot) Weapon: " + WEAPON_NAMES[p2WeaponIndex], WIDTH - 320, 25);
        g.setColor(Color.DARK_GRAY);
        g.fillRect(WIDTH - 220, 35, 200, 20);
        g.setColor(Color.RED);
        g.fillRect(WIDTH - 220, 35, p2Health * 2, 20);

        g.setColor(Color.WHITE);
        g.drawString("Controls: A/D = Move | W = Jump | Space = Attack", WIDTH / 2 - 200, HEIGHT - 20);
    }

    private void drawStickman(Graphics g, int x, int y, Color color, int dir, boolean isAttacking, int currentRange) {
        g.setColor(color);
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(5));

        // Blocky head assembly
        g.fillRect(x + 12, y, 16, 16);
        // Spine layout
        g.drawLine(x + 20, y + 16, x + 20, y + 50);
        // Dual legs
        g.drawLine(x + 20, y + 50, x + 10, y + 80);
        g.drawLine(x + 20, y + 50, x + 30, y + 80);

        // Weapon strike vector configuration
        if (isAttacking) {
            g.drawLine(x + 20, y + 25, x + 20 + (dir * currentRange), y + 25);
            g.drawLine(x + 20, y + 25, x + 20 - (dir * 8), y + 35);
        } else {
            g.drawLine(x + 20, y + 25, x + 8, y + 45);
            g.drawLine(x + 20, y + 25, x + 32, y + 45);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // --- HUMAN CONTROLLER ACTION PROCESSOR ---
        if (p1Left && p1X > 0) { p1X -= MOVE_SPEED; p1Dir = -1; }
        if (p1Right && p1X < WIDTH - PLAYER_WIDTH) { p1X += MOVE_SPEED; p1Dir = 1; }

        // P1 Gravity Engine Tracking
        p1Y += p1VelY;
        if (p1Y < GROUND_Y) { p1VelY += GRAVITY; }
        else { p1Y = GROUND_Y; p1VelY = 0; p1IsJumping = false; }
        if (p1HitStun > 0) p1HitStun--;
        if (p1AttackCooldown > 0) {
            p1AttackCooldown--;
            if (p1AttackCooldown <= 0) p1Attacking = false;
        }

        // --- ARTIFICIAL INTELLIGENCE BOT LOGIC TREE ---
        runBotAI();

        if (p2Left && p2X > 0) { p2X -= MOVE_SPEED; p2Dir = -1; }
        if (p2Right && p2X < WIDTH - PLAYER_WIDTH) { p2X += MOVE_SPEED; p2Dir = 1; }

        // P2 Bot Gravity Engine Tracking
        p2Y += p2VelY;
        if (p2Y < GROUND_Y) { p2VelY += GRAVITY; }
        else { p2Y = GROUND_Y; p2VelY = 0; p2IsJumping = false; }
        if (p2HitStun > 0) p2HitStun--;
        if (p2AttackCooldown > 0) {
            p2AttackCooldown--;
            if (p2AttackCooldown <= 0) p2Attacking = false;
        }

        repaint();
    }

    private void runBotAI() {
        p2Left = false; p2Right = false;
        int distance = Math.abs(p2X - p1X);
        int weaponRange = WEAPON_RANGE[p2WeaponIndex];

        // Randomly pick a new weapon if current one is outclassed
        if (Math.random() < 0.005) {
            p2WeaponIndex = (int) (Math.random() * 3);
        }

        if (distance > weaponRange - 10) {
            // Target tracking movement mapping
            if (p2X < p1X) p2Right = true;
            else p2Left = true;

            // Randomly jump over incoming threats
            if (p1Attacking && distance < 120 && !p2IsJumping && Math.random() < 0.1) {
                p2VelY = JUMP_STRENGTH;
                p2IsJumping = true;
            }
        } else {
            // Execution of melee tracking loops
            if (p2X < p1X) p2Dir = 1; else p2Dir = -1;
            if (p2AttackCooldown == 0) {
                p2Attacking = true;
                p2AttackCooldown = WEAPON_SPEED[p2WeaponIndex];
                processMeleeHit(p2X, p2Y, p2Dir, WEAPON_RANGE[p2WeaponIndex], WEAPON_DAMAGE[p2WeaponIndex], false);
            }
        }
    }

    private void processMeleeHit(int x, int y, int dir, int range, int damage, boolean isP1Attacking) {
        Rectangle damageZone = (dir == 1) ?
                new Rectangle(x + PLAYER_WIDTH, y + 15, range, 20) :
                new Rectangle(x - range, y + 15, range, 20);

        if (isP1Attacking) {
            Rectangle targetBox = new Rectangle(p2X, p2Y, PLAYER_WIDTH, PLAYER_HEIGHT);
            if (damageZone.intersects(targetBox)) {
                p2Health = Math.max(0, p2Health - damage);
                p2HitStun = 6;
                p2X += dir * 20; // Structural Knockback calculation
            }
        } else {
            Rectangle targetBox = new Rectangle(p1X, p1Y, PLAYER_WIDTH, PLAYER_HEIGHT);
            if (damageZone.intersects(targetBox)) {
                p1Health = Math.max(0, p1Health - damage);
                p1HitStun = 6;
                p1X += dir * 20;
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // Standard Navigation Mapping
        if (key == KeyEvent.VK_A) p1Left = true;
        if (key == KeyEvent.VK_D) p1Right = true;
        if (key == KeyEvent.VK_W && !p1IsJumping) {
            p1VelY = JUMP_STRENGTH;
            p1IsJumping = true;
        }

        // Attack Activation mapping
        if (key == KeyEvent.VK_SPACE && p1AttackCooldown == 0) {
            p1Attacking = true;
            p1AttackCooldown = WEAPON_SPEED[p1WeaponIndex];
            processMeleeHit(p1X, p1Y, p1Dir, WEAPON_RANGE[p1WeaponIndex], WEAPON_DAMAGE[p1WeaponIndex], true);
        }

        // Real-time Hot-swapping Weapon Selection Array Configuration
        if (key == KeyEvent.VK_1) p1WeaponIndex = 0; // Fists
        if (key == KeyEvent.VK_2) p1WeaponIndex = 1; // Sword
        if (key == KeyEvent.VK_3) p1WeaponIndex = 2; // Spear
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_A) p1Left = false;
        if (key == KeyEvent.VK_D) p1Right = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}