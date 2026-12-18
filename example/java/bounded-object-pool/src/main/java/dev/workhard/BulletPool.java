package dev.workhard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/** 단일 스레드(게임 루프)에서 쓰는 총알 풀 */
public final class BulletPool {
    public enum Owner { PLAYER, ENEMY }

    public static final class Bullet {
        private Owner owner;
        private boolean active;

        public Owner owner() { return owner; }
        public boolean active() { return active; }
    }

    private final Deque<Bullet> free = new ArrayDeque<>();
    private final int enemyLimit;
    private int enemyActive;

    public BulletPool(int capacity, int enemyLimit) {
        this.enemyLimit = enemyLimit;
        for (int i = 0; i < capacity; i++) {
            free.push(new Bullet()); // 미리 만들어 둔다
        }
    }

    /** count개를 전부 줄 수 있을 때만 빌려준다. */
    public Optional<List<Bullet>> tryAcquire(Owner owner, int count) {
        if (count > free.size()) return Optional.empty();
        if (owner == Owner.ENEMY && enemyActive + count > enemyLimit) return Optional.empty();

        List<Bullet> bullets = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            Bullet bullet = free.pop();
            bullet.owner = owner;
            bullet.active = true;
            bullets.add(bullet);
        }
        if (owner == Owner.ENEMY) enemyActive += count;
        return Optional.of(bullets);
    }

    public void release(Bullet bullet) {
        if (!bullet.active) return; // 중복 반납 무시
        if (bullet.owner == Owner.ENEMY) enemyActive--;
        bullet.active = false;      // 이전 상태를 지운다
        bullet.owner = null;
        free.push(bullet);
    }

    public int available() {
        return free.size();
    }
}
