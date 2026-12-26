package me.landon9999.thalliumfixes.client.shutdown;

import com.google.common.util.concurrent.Uninterruptibles;

import java.util.concurrent.TimeUnit;

public interface IntegratedServerShutdown {
    Thread thalliumfixes$requestShutdown();

    default boolean awaitShutdown(long timeout, TimeUnit unit) {
        Thread thread = thalliumfixes$requestShutdown();
        if (thread == null || thread == Thread.currentThread()) return true;
        Uninterruptibles.joinUninterruptibly(thread, timeout, unit);
        return !thread.isAlive();
    }
}
