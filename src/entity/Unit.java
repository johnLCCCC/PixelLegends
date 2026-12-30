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
    private static final int FLASH = 6;     // how long a hit shows
    private int impactTimer = 0;
    private java.awt.Color slashColor;      // null = no slash
    private java.awt.Color shotColor;       // null = no shot
    private int shotX, shotY;               // where the shot came from
    

    public Unit(String name, int hp, int attack, int cooldown, int x, int y) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.attack = attack;
        this.cooldown = cooldown;
        this.x = x;
        this.y = y;
    }

    // runs every tick, only counts down the effects
    public void tick() {
        if (attackAnim > 0) attackAnim--;
        if (damageTimer > 0) damageTimer--;
        if (reflectTimer > 0) reflectTimer--;
        if (skillTimer > 0) skillTimer--;
        if (impactTimer > 0) impactTimer--;   // add this
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
        lastDamage = damage;
        damageTimer = 20;
        gainMana(showsBanner() ? 25 : 20); // heroes charge faster, enemies stay the same
    }

    public void heal() {
        reflectTimer = 0;
        hp = getMaxHp();
        damageTimer = 0;
        impactTimer = 0;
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

    // fast start, smooth stop at the target
    private double reachAt(int anim) {
        if (anim <= 0 || anim >= DASH) return 0;
        return Math.pow(Math.sin(Math.PI * (DASH - anim) / DASH), 0.6);
    }

    public int getDrawX() { return x + (int) (moveX * reachAt(attackAnim)); }
    public int getDrawY() { return y + (int) (moveY * reachAt(attackAnim)); }

    // where the unit was a few ticks ago, for afterimages
    public int getTrailX(int back) { return x + (int) (moveX * reachAt(attackAnim + back)); }
    public int getTrailY(int back) { return y + (int) (moveY * reachAt(attackAnim + back)); }

    public boolean isDashing() { return attackAnim > 0 && isMelee(); }
    public boolean hasImpact() { return impactTimer > 0; }
    public int getImpact() { return impactTimer <= FLASH ? impactTimer : 0; }
    public java.awt.Color getSlashColor() { return slashColor; }
    public java.awt.Color getShotColor() { return shotColor; }
    public int getShotX() { return shotX; }
    public int getShotY() { return shotY; }

        // 0.0 = just fired, close to 1.0 = almost there, -1 = no shot
    public double getShotProgress() {
        if (shotColor == null || impactTimer <= FLASH) return -1;
        return (DASH / 2 + FLASH - impactTimer) / (double) (DASH / 2);
    }

    public java.awt.Color getEffectColor() { return new java.awt.Color(190, 30, 40); }

    public void gainMana(int amount) { mana = Math.min(100, mana + amount); }
    public void resetMana() { mana = 0; skillTimer = 0; }
    public int getMana() { return mana; }

    public abstract Skill getSkill();
    public String getSpecialName() { return getSkill().label; }

    public void hit(Unit target, int damage) {
        target.takeDamage(damage);
        target.impactTimer = DASH / 2 + FLASH; // shows when the attacker arrives
        target.slashColor = isMelee() ? getEffectColor() : null;
        target.shotColor = isMelee() ? null : getEffectColor();
        target.shotX = x;
        target.shotY = y;
        if (target.reflectTimer > 0) takeDamage(damage / 2);
    }

    public void healPercent(int percent) {
        hp = Math.min(getMaxHp(), hp + getMaxHp() * percent / 100);
    }

    public boolean showsBanner() { return false; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    
    public void startReflect(int ticks) {
        reflectTimer = ticks;
    }

    public void clearShot() { shotColor = null; }

    public void showSkill(String name) { skillName = name; skillTimer = 30 + introTicks(); }
    public int introTicks() { return 0; } // extra time before the cut-in
    public String getSkillName() { return skillName; }
    public int getSkillTimer() { return skillTimer; }
    public abstract String getSpriteFolder();
    public abstract java.awt.Color getColor(); // box color if no image
    public int getSpriteHeight() { return Math.max(80, Math.min(112, 90 + (getY() - 230) / 4)); }    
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
    public int targetCount() { return 1; }
    public int damagePercent() { return 100; }
    
}