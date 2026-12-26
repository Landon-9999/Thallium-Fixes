package me.landon9999.thalliumfixes.client.shutdown;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class IntegratedServerShutdownCheck {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch stop = new CountDownLatch(1);
        CountDownLatch saved = new CountDownLatch(1);
        Thread server = new Thread(() -> {
            try {
                stop.await();
                saved.countDown();
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
        });
        server.start();
        try {
            IntegratedServerShutdown blocked = () -> server;
            if (blocked.awaitShutdown(5, TimeUnit.MILLISECONDS)) throw new AssertionError("Blocked server reported a clean stop");
            IntegratedServerShutdown running = () -> {
                stop.countDown();
                return server;
            };
            if (!running.awaitShutdown(2, TimeUnit.SECONDS) || saved.getCount() != 0 || server.isAlive()) {
                throw new AssertionError("Returned before server save completed");
            }
            IntegratedServerShutdown self = Thread::currentThread;
            if (!self.awaitShutdown(5, TimeUnit.MILLISECONDS)) throw new AssertionError("Server tried to join itself");
        } finally {
            stop.countDown();
            server.join();
        }
    }
}
