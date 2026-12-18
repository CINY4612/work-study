package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.workhard.BulletPool.Bullet;
import dev.workhard.BulletPool.Owner;
import org.junit.jupiter.api.Test;

class BulletPoolTest {

    @Test
    void releasedObjectIsReused() {
        BulletPool pool = new BulletPool(1, 1);
        Bullet first = pool.tryAcquire(Owner.PLAYER, 1).orElseThrow().get(0);
        pool.release(first);

        assertSame(first, pool.tryAcquire(Owner.PLAYER, 1).orElseThrow().get(0));
    }

    @Test
    void takesNothingWhenNotEnough() {
        BulletPool pool = new BulletPool(5, 5);

        assertTrue(pool.tryAcquire(Owner.ENEMY, 6).isEmpty());
        assertEquals(5, pool.available());
    }

    @Test
    void enemyLimitLeavesRoomForPlayer() {
        BulletPool pool = new BulletPool(10, 4);
        pool.tryAcquire(Owner.ENEMY, 4).orElseThrow();

        assertTrue(pool.tryAcquire(Owner.ENEMY, 1).isEmpty());
        assertTrue(pool.tryAcquire(Owner.PLAYER, 6).isPresent());
    }

    @Test
    void doubleReleaseIsIgnored() {
        BulletPool pool = new BulletPool(2, 2);
        Bullet bullet = pool.tryAcquire(Owner.ENEMY, 1).orElseThrow().get(0);

        pool.release(bullet);
        pool.release(bullet);

        assertEquals(2, pool.available());
    }
}
