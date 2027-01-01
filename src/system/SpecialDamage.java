package system;

import entity.Unit;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Extra damage + visuals that play right after a hero's special animation.
 * To balance a unit, change its line in setup().
 */
public class SpecialDamage {
    private static final int START = 4;  // wait before the first hit
    private static final int GAP = 6;    // ticks between hits
    private static final int LIFE = 10;  // how long one hit visual lasts

    private final List<Unit> targets = new ArrayList<>();
    private Unit caster;
    private String name = "";
    private int hits, percent, age;
    private int flash = -1; // ticks since the last timed hit, -1 = none

    // damage numbers drawn on top of the special
    private static final int POP_LIFE = ui.DamageText.LIFE;

    private static class Popup {
        Unit unit;
        int amount, age, shift, dy; // shift/dy = pixels moved from the unit
    }
    private final List<Popup> popups = new ArrayList<>();
    private static final int[] SPREAD = {0, 30, -30};
    private boolean spread = false; // quick hits: don't stack the numbers
    private int popCount = 0;
    private boolean dragged = false; // Jinwoo pulls enemies together
    private int centerX, centerY;    // where he pulls them to
    private final List<Unit> watched = new ArrayList<>();
    private final List<Integer> watchedHp = new ArrayList<>();

    // hits that land DURING the special: {animation tick, % of attack}
    private static int[][] timed(String hero) {
        switch (hero) {
            case "Saitama": return new int[][] {{44, 30}, {58, 90}}; // punch, air blast
            case "Yuji":    return new int[][] {{33, 10}, {45, 15}, {57, 20}, // Black Flashes
                                                {86, 15}};                    // Mega Cleave
            case "Frieren": return new int[][] {{66, 5}, {70, 5}, {74, 5}, {78, 5}, // thin shots
                                                {84, 15},                          // giant beam
                                                {120, 25}};                         // final impact
            case "Rimuru":  return new int[][] {{53, 10},                    // jaws arrive
                                                {60, 26},                    // bite
                                                {64, 8}, {67, 8}, {70, 8}};  // vortex
            case "Jinwoo":  return new int[][] {{51, 5}, {53, 5}, {55, 5}, {57, 5}, // shadow soldiers
                                                {60, 10}, {66, 10}, {72, 10},       // dash slashes
                                                {88, 10}};                          // finisher       
            case "Anos":    return new int[][] {{29, 3}, {35, 3}, {41, 3}, {47, 3},
                                                {53, 3}, {59, 3}, {65, 3},   // 7 steps
                                                {74, 19},                    // sword lands
                                                {88, 20}};                   // reason breaks
            case "Julius":  return new int[][] {{30, 5}, {33, 5}, {36, 5}, {41, 5},
                                                {46, 5},    // clock hand jumps
                                                {53, 20}};  // time resumes  
            case "Escanor": return new int[][] {{54, 10},          // High Noon
                                                {73, 25},          // pillar of fire
                                                {76, 5}, {79, 5}}; // burning   
            case "Gojo":    return new int[][] {{72, 25},   // sphere hits
                                    {80, 20}};  // space collapses                                                                                                                               
            default:        return null;
        }
    }

    // call every tick while a special is playing
    // shown = the enemies the animation uses, enemies = all enemies
    public void onSpecialTick(Unit hero, List<? extends Unit> shown,
                              List<? extends Unit> enemies, int tick) {
        int[][] beats = timed(hero.getName());
        if (beats == null) return;
        if (flash >= 0 && ++flash >= LIFE) clearFlash();
        boolean aimed = hero.getName().equals("Frieren") || hero.getName().equals("Rimuru");
        dragged = hero.getName().equals("Jinwoo") && !shown.isEmpty();
        spread = aimed || dragged;
        if (dragged) {
            centerX = 0;
            centerY = 0;
            for (Unit e : shown) {
                centerX += e.getX() + 30;
                centerY += e.getY() + 60;
            }
            centerX /= shown.size();
            centerY /= shown.size();
        }

        if (hero.getName().equals("Julius") || hero.getName().equals("Escanor")
        || hero.getName().equals("Gojo")) spread = true; // quick hits

        for (int n = 0; n < beats.length; n++) {
            if (beats[n][0] != tick) continue;
            int damage = hero.getAttack() * beats[n][1] / 100;
            if (hero.getName().equals("Yuji") && n < 3) { // only the enemy being punched
                if (!shown.isEmpty()) strike(hero, shown.get(n % shown.size()), damage);
                continue;
            }
        
            // Frieren and Rimuru hit only what their animation aims at
            List<? extends Unit> hitList = aimed ? shown : enemies;
            for (Unit e : hitList) strike(hero, e, damage);
            if (hero.getName().equals("Saitama")) { // gold shockwave
                targets.clear();
                name = hero.getName();
                flash = 0;
                for (Unit e : enemies) targets.add(e);
            }
        }
    }

    private void strike(Unit hero, Unit target, int damage) {
        if (!target.isAlive()) return;
        int before = target.getHp();
        hero.hit(target, damage);
        target.clearShot();
        pop(target, before - target.getHp());
    }

    private void pop(Unit unit, int amount) {
        if (amount <= 0) return;
        for (Popup p : popups) { // same tick, same enemy: add them up
            if (p.unit == unit && p.age == 0) {
                p.amount += amount;
                return;
            }
        }
        Popup p = new Popup();
        p.unit = unit;
        p.amount = amount;
        if (spread) p.shift = SPREAD[popCount++ % SPREAD.length];
        
        if (dragged) { // 0.55 = same pull strength as JinwooEffect
            p.shift += (int) ((centerX - (unit.getX() + 30)) * 0.55);
            p.dy = (int) ((centerY - (unit.getY() + 60)) * 0.55);
        }
        popups.add(p);
    }

    // call before and after the normal skill, so its damage gets a number too
    public void watch(Unit hero, List<? extends Unit> enemies) {
        watched.clear();
        watchedHp.clear();
        if (timed(hero.getName()) == null) return;
        for (Unit e : enemies) {
            watched.add(e);
            watchedHp.add(e.getHp());
        }
    }

    public void report() {
        for (int i = 0; i < watched.size(); i++) {
            pop(watched.get(i), watchedHp.get(i) - watched.get(i).getHp());
        }
        watched.clear();
        watchedHp.clear();
    }

    public void tickPopups() {
        popups.removeIf(p -> ++p.age >= POP_LIFE);
    }

    // new wave: remove everything
    public void reset() {
        clear();
        popups.clear();
        spread = false;
        popCount = 0;
    }

    private void clearFlash() {
        flash = -1;
        targets.clear();
    }

    private void drawPopups(Graphics g) {
        for (Popup p : popups) {
            boolean big = p.amount >= p.unit.getMaxHp() / 5; // 20% of max HP or more
            ui.DamageText.draw(g, p.amount, p.unit.getX() + 65 + p.shift, p.unit.getY() + p.dy, p.age, big);
        }
    }

    // true = BattlePanel should not draw its own number for this unit
    public boolean hasPopup(Unit u) {
        for (Popup p : popups) {
            if (p.unit == u) return true;
        }
        return false;
    }

    // hits, damage per hit (% of hero attack). null = no extra effect
    private static int[] setup(String hero) {
        switch (hero) {
            // Saitama, Yuji, Frieren and Rimuru are in timed() above
            // Mythic: 45% total
            case "Goku":    return new int[] {3, 15};
            case "Sukuna":  return new int[] {5, 9};
            case "Naruto":  return new int[] {5, 9};
            case "Broly":   return new int[] {3, 15};
            // Legendary: 30% total
            case "Orihime": return new int[] {2, 15};
            case "Ichigo":  return new int[] {2, 15};
            case "Vegeta":  return new int[] {3, 10};
            case "Itachi":  return new int[] {5, 6};
            case "Luffy":   return new int[] {3, 10};
            case "King":    return new int[] {3, 10};
            case "Queen":   return new int[] {2, 15};
            case "Makima":  return new int[] {1, 30};
            case "Jotaro":  return new int[] {5, 6};

            default:        return null;
        }
    }

    public void start(Unit hero, List<? extends Unit> enemies) {
        clear();
        if (timed(hero.getName()) != null) return; // already hit during the special
        int[] s = setup(hero.getName());
        if (s == null) return;
        for (Unit e : enemies) {
            if (e.isAlive()) targets.add(e);
        }
        if (targets.isEmpty()) return;
        caster = hero;
        name = hero.getName();
        hits = s[0];
        percent = s[1];
    }

    public boolean isActive() { return caster != null; }

    public void clear() {
        caster = null;
        targets.clear();
        age = 0;
        flash = -1;
    }

    public void update() {
        if (caster == null) return;
        age++;
        int since = age - START;
        if (since >= 0 && since % GAP == 0 && since / GAP < hits) {
            for (Unit t : targets) {
                if (!t.isAlive()) continue;
                caster.hit(t, caster.getAttack() * percent / 100);
                t.clearShot();
            }
        }
        if (age >= START + (hits - 1) * GAP + LIFE) clear();
    }

    public void draw(Graphics g) {
        if (caster != null || flash >= 0) drawHits(g);
        drawPopups(g); // on top
    }

    private void drawHits(Graphics g) {
        for (Unit e : targets) {
            int x = e.getX() + 30;
            int y = e.getY() + 60 - e.getSpriteHeight() / 2;
            if (flash >= 0) { // timed hit
                Graphics2D g2 = (Graphics2D) g.create();
                drawHit(g2, x, y, flash, 0);
                g2.dispose();
                continue;
            }
            for (int i = 0; i < hits; i++) {
                int t = age - START - i * GAP;
                if (t < 0 || t >= LIFE) continue;
                Graphics2D g2 = (Graphics2D) g.create();
                drawHit(g2, x, y, t, i);
                g2.dispose();
            }
        }
    }

    // t = 0..9 inside one hit, i = which hit
    private void drawHit(Graphics2D g, int x, int y, int t, int i) {
        int a = 255 - t * 25; // fade out
        int side = i % 2 == 0 ? 1 : -1;
        switch (name) {
            case "Saitama": // huge gold shockwave
                ring(g, x, y, 20 + t * 22, 10, c(255, 205, 40, a));
                ring(g, x, y, 10 + t * 14, 4, c(255, 255, 255, a));
                spikes(g, x, y, 80 - t * 6, 12, t, c(255, 240, 150, a));
                break;
            case "Yuji": // black flash
                bolts(g, x, y, 70 + t * 4, t + i * 3, c(230, 20, 40, a), 7);
                bolts(g, x, y, 70 + t * 4, t + i * 3, c(0, 0, 0, a), 3);
                break;
            case "Frieren": { // light lances from the sky
                int px = x + (i - 2) * 16;
                line(g, px, y - 220 + t * 10, px, y + 25, 12 - t, c(90, 190, 255, a));
                line(g, px, y - 220 + t * 10, px, y + 25, Math.max(1, 5 - t / 2), c(255, 255, 255, a));
                ring(g, px, y + 25, t * 4, 2, c(150, 220, 255, a));
                break;
            }
            case "Rimuru": // devour: a bubble closes in
                orb(g, x, y, 55 - t * 5, c(150, 60, 230, 130));
                ring(g, x, y, 60 - t * 5, 3, c(120, 220, 255, a));
                break;
            case "Goku": // ki burst
                orb(g, x + side * 18, y - i * 8, 10 + t * 4, c(40, 150, 255, a * 2 / 3));
                orb(g, x + side * 18, y - i * 8, Math.max(0, 16 - t * 2), c(255, 255, 255, a));
                break;
            case "Gojo": // collapsing void
                orb(g, x, y, 50 - t * 5, c(0, 0, 0, 235));
                ring(g, x, y, 54 - t * 5, 8, c(200, 60, 255, a));
                ring(g, x, y, t * 16, 3, c(90, 160, 255, a));
                break;
            case "Sukuna": // cleave cuts
                slash(g, x, y, 70, i * 1.3 + 0.4, 9 - t, c(220, 0, 30, a));
                slash(g, x, y, 60, i * 1.3 + 0.4, Math.max(0, 3 - t / 2), c(0, 0, 0, a));
                break;
            case "Naruto": // spinning wind blades
                for (int k = 0; k < 4; k++) {
                    double at = k * Math.PI / 2 + t * 0.6 + i;
                    slash(g, x + (int) (Math.cos(at) * (20 + t * 3)),
                            y + (int) (Math.sin(at) * (20 + t * 3)), 18, at + 1.6, 5,
                            c(150, 225, 255, a));
                }
                break;
            case "Broly": // green eruption
                orb(g, x, y + 20, 12 + t * 5, c(80, 230, 50, a / 2));
                spikes(g, x, y + 20, 30 + t * 6, 9, i, c(180, 255, 110, a));
                break;
            case "Orihime": // golden shield cuts
                slash(g, x, y, 55, side * 0.3, 7 - t / 2, c(255, 200, 70, a));
                star(g, x, y, 18 + t * 3, i, c(255, 255, 220, a));
                break;
            case "Ichigo": // red and black cross
                slash(g, x, y, 65, side * 0.8, 14 - t, c(230, 20, 40, a));
                slash(g, x, y, 55, side * 0.8, Math.max(0, 6 - t / 2), c(0, 0, 0, a));
                break;
            case "Vegeta": // yellow ki shots
                line(g, x - 110 + t * 18, y - 30 + i * 22, x - 60 + t * 18, y - 30 + i * 22,
                        8, c(255, 215, 40, a));
                orb(g, x, y - 20 + i * 18, t * 3, c(255, 240, 120, a * 2 / 3));
                break;
            case "Itachi": // black flame burn
                flames(g, x, y + 35, 55 - t * 2, t + i, c(15, 0, 10, a));
                flames(g, x, y + 35, 30 - t, t + i + 2, c(230, 25, 45, a));
                break;
            case "Luffy": // pink punches
                fist(g, x + side * (30 - Math.min(t, 4) * 7), y + i * 10 - 10, c(255, 90, 120, a));
                ring(g, x, y + i * 10 - 10, t * 6, 3, c(255, 255, 255, a));
                break;
            case "King": // fire spin
                for (int k = 0; k < 6; k++) {
                    double at = k * Math.PI / 3 + t * 0.5;
                    orb(g, x + (int) (Math.cos(at) * 34), y + (int) (Math.sin(at) * 20) - t * 3,
                            Math.max(1, 10 - t), c(255, 110 + k * 20, 20, a));
                }
                break;
            case "Queen": // stomp crack
                line(g, x - 10 - t * 6, y + 36, x + 10 + t * 6, y + 36, 6, c(60, 255, 60, a));
                spikes(g, x, y + 36, 20 + t * 5, 7, i, c(200, 255, 180, a));
                break;
            case "Makima": // "bang"
                ring(g, x, y, 8 + t * 12, 14 - t, c(220, 20, 50, a));
                orb(g, x, y, Math.max(0, 24 - t * 4), c(255, 255, 255, a));
                break;
            case "Jotaro": // ORA barrage
                fist(g, x + (i * 37) % 50 - 25, y + (i * 53) % 60 - 30, c(170, 90, 255, a));
                spikes(g, x + (i * 37) % 50 - 25, y + (i * 53) % 60 - 30, 14 + t * 2, 8, i,
                        c(255, 215, 70, a));
                break;
        }
    }

    // ---------- small shapes ----------

    private static Color c(int r, int g, int b, int a) {
        return new Color(r, g, b, Math.max(0, Math.min(255, a)));
    }

    private static void line(Graphics2D g, int x1, int y1, int x2, int y2, int width, Color color) {
        if (width <= 0) return;
        g.setStroke(new BasicStroke(width));
        g.setColor(color);
        g.drawLine(x1, y1, x2, y2);
    }

    private static void ring(Graphics2D g, int x, int y, int r, int width, Color color) {
        if (r <= 0 || width <= 0) return;
        g.setStroke(new BasicStroke(width));
        g.setColor(color);
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    private static void orb(Graphics2D g, int x, int y, int r, Color color) {
        if (r <= 0) return;
        g.setColor(color);
        g.fillOval(x - r, y - r, r * 2, r * 2);
    }

    // a pointed cut centered on (x, y)
    private static void slash(Graphics2D g, int x, int y, int half, double angle, int width,
                              Color color) {
        if (width <= 0) return;
        int dx = (int) (Math.cos(angle) * half), dy = (int) (Math.sin(angle) * half);
        int wx = (int) Math.round(-Math.sin(angle) * width), wy = (int) Math.round(Math.cos(angle) * width);
        g.setColor(color);
        g.fillPolygon(new int[] {x - dx, x + wx, x + dx, x - wx},
                new int[] {y - dy, y + wy, y + dy, y - wy}, 4);
    }

    private static void spikes(Graphics2D g, int x, int y, int r, int count, int turn, Color color) {
        for (int k = 0; k < count; k++) {
            double a = k * Math.PI * 2 / count + turn * 0.3;
            line(g, x + (int) (Math.cos(a) * r / 2), y + (int) (Math.sin(a) * r / 2),
                    x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r), 4, color);
        }
    }

    // a hexagram
    private static void star(Graphics2D g, int x, int y, int r, double spin, Color color) {
        for (int k = 0; k < 6; k++) {
            double a = spin + k * Math.PI / 3, b = a + Math.PI * 2 / 3;
            line(g, x + (int) (Math.cos(a) * r), y + (int) (Math.sin(a) * r),
                    x + (int) (Math.cos(b) * r), y + (int) (Math.sin(b) * r), 2, color);
        }
    }

    private static void bolts(Graphics2D g, int x, int y, int reach, int seed, Color color,
                              int width) {
        for (int k = 0; k < 5; k++) {
            double a = k * Math.PI * 2 / 5 + seed * 0.7;
            int mx = x + (int) (Math.cos(a + 0.4) * reach / 2);
            int my = y + (int) (Math.sin(a + 0.4) * reach / 2);
            line(g, x, y, mx, my, width, color);
            line(g, mx, my, x + (int) (Math.cos(a) * reach), y + (int) (Math.sin(a) * reach),
                    width, color);
        }
    }

    private static void flames(Graphics2D g, int x, int base, int tall, int seed, Color color) {
        if (tall <= 0) return;
        g.setColor(color);
        for (int k = -2; k <= 2; k++) {
            int h = tall - Math.abs(k) * tall / 5 + (seed + k + 6) % 3 * 6;
            g.fillPolygon(new int[] {x + k * 13 - 10, x + k * 13, x + k * 13 + 10},
                    new int[] {base, base - h, base}, 3);
        }
    }

    private static void fist(Graphics2D g, int x, int y, Color color) {
        g.setColor(color);
        g.fillRoundRect(x - 13, y - 11, 26, 22, 10, 10);
        g.setColor(c(0, 0, 0, color.getAlpha()));
        for (int k = -1; k <= 1; k++) g.fillRect(x + 4, y + k * 6, 9, 2);
    }
}