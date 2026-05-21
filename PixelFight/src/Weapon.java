public class Weapon {
    public String name;
    public int damage;
    public int range;
    public int attackCooldown; // Frame delay between swings

    public Weapon(String name, int damage, int range, int attackCooldown) {
        this.name = name;
        this.damage = damage;
        this.range = range;
        this.attackCooldown = attackCooldown;
    }

    // Pre-defined weapon archetypes
    public static Weapon FISTS = new Weapon("Fists", 10, 55, 15);
    public static Weapon SWORD = new Weapon("Sword", 18, 80, 25);
    public static Weapon SPEAR = new Weapon("Spear", 12, 110, 30);
}