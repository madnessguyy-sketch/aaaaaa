public class BotController implements Controller {
    private boolean left, right, jump, attack;
    private int attackRange;

    public BotController(int attackRange) {
        this.attackRange = attackRange;
    }

    @Override
    public void update(int playerX, int opponentX) {
        // Reset states
        left = false; right = false; attack = false;

        int distance = Math.abs(playerX - opponentX);

        if (distance > attackRange - 10) {
            // Out of range: Walk towards opponent
            if (playerX < opponentX) right = true;
            else left = true;
        } else {
            // In range: Punch!
            attack = true;
        }
    }

    @Override public boolean wantsMoveLeft() { return left; }
    @Override public boolean wantsMoveRight() { return right; }
    @Override public boolean wantsJump() { return jump; }
    @Override public boolean wantsAttack() { return attack; }
}