package entity;

public abstract class Unit {
    protected String name;
    protected int hp, maxHp, attack;
    protected int cooldown;   // ticks between attacks
    protected int timer = 0;  // ticks since last attack
    protected int x, y;       // position on screen
    private int attackAnim = DASH;
    private int moveX = 0, moveY = 0;   
    private int lastDamage = 0;
    private int damageTimer = 0;
    private int mana = 0;
    private int reflectTimer = 0, skillTimer = 0;
    private String skillName = "";
    private static final int DASH = 8; // dash length in ticks, lower = faster

    public Unit(String name, int hp, int attack, int cooldown, int x, int y) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attack = attack;
        this.cooldown = cooldown;
        this.x = x;
        this.y = y;
    }

    // called every tick; true when ready to attack
    public boolean isReady() {
        if (reflectTimer > 0) reflectTimer--;
        if (skillTimer > 0) skillTimer--;
        if(damageTimer > 0) damageTimer--;
            if(attackAnim > 0) attackAnim--;
                timer++;
                if (timer >= cooldown) {
                    timer = 0;
                    return true;
                }
                return false;
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
        lastDamage = damage;
        damageTimer = 20;
        gainMana(10);
    }

    public void heal() {
        reflectTimer = 0;
        hp = maxHp;
        damageTimer = 0;
    }

    public boolean isMelee() { return true; }

    public void startAttack(Unit target) {
        gainMana(20);
        attackAnim = DASH;
        int side = (target.x > x) ? 1 : -1;
        if (isMelee()) {
            moveX = target.x - side * 70 - x;
            moveY = target.y - y;
        } else {
            moveX = side * 24;
            moveY = 0;
        }
    }

    // 0 at home, 1 at the target, then back to 0
    private double reach() {
        return 1 - Math.abs(attackAnim - DASH / 2.0) / (DASH / 2.0);
    }

    public int getDrawX() { return x + (attackAnim > 0 ? (int) (moveX * reach()) : 0); }
    public int getDrawY() { return y + (attackAnim > 0 ? (int) (moveY * reach()) : 0); }

    public void gainMana(int amount) { mana = Math.min(100, mana + amount); }
    public void resetMana() { mana = 0; skillTimer = 0; }
    public int getMana() { return mana; }

    public abstract Skill getSkill();

    public void hit(Unit target, int damage) {
        target.takeDamage(damage);
        if (target.reflectTimer > 0) takeDamage(damage / 2);
    }

    public void healPercent(int percent) {
        hp = Math.min(maxHp, hp + maxHp * percent / 100);
    }

    public boolean showsBanner() { return false; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public void startReflect(int ticks) { reflectTimer = ticks; }
    public void showSkill(String name) { skillName = name; skillTimer = 30; }
    public String getSkillName() { return skillName; }
    public int getSkillTimer() { return skillTimer; }
    public abstract String getSpriteFolder();
    public abstract java.awt.Color getColor(); // box color if no image
    public int getSpriteHeight() { return 130; }    
    public boolean isAlive() { return hp > 0; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public int getX() { return x; }
    public int getY() { return y; }
    public String getName() { return name; }
    public int getLastDamage() { return lastDamage; }
    public int getDamageTimer() { return damageTimer; }
    public int getCooldown() { return cooldown; }
    
}