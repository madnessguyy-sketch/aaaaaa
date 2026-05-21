public class HumanController implements Controller {
    public boolean left, right, jump, attack;

    @Override public boolean wantsMoveLeft() { return left; }
    @Override public boolean wantsMoveRight() { return right; }
    @Override public boolean wantsJump() { return jump; }
    @Override public boolean wantsAttack() { return attack; }
    @Override public void update(int playerX, int opponentX) {} // Driven by KeyListener
}