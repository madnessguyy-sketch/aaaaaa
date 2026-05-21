public interface Controller {
    boolean wantsMoveLeft();
    boolean wantsMoveRight();
    boolean wantsJump();
    boolean wantsAttack();
    void update(int playerX, int opponentX); // Allows bots or network tickers to think
}