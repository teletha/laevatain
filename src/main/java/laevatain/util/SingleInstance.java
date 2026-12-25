/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.util;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;

import javax.swing.SwingUtilities;

/**
 * Keeps one instance of a desktop application active on this machine.
 * <p>
 * The active instance binds a loopback port. A newer launch which cannot bind it sends a retirement
 * request to that port and retries while the old process shuts down. The running instance watches
 * the port on a daemon thread and hands the request to its callback on the event dispatch thread,
 * where it can close its windows or release this instance with {@link #close()}. When the port
 * belongs to an unrelated process or the old instance does not yield it in time, {@link #claim(Runnable)}
 * returns false and the caller decides whether to start anyway.
 * </p>
 */
public final class SingleInstance implements AutoCloseable {

    /** How long the newer launch waits to connect to the previous instance. */
    private static final int RETIRE_TIMEOUT = 500;

    /** How many attempts the newer launch makes to bind after asking the old one to exit. */
    private static final int RETIRE_ATTEMPTS = 30;

    /** Pause between takeover attempts, in milliseconds. */
    private static final long RETIRE_DELAY = 100;

    /** Name of the watcher thread, also useful in thread dumps. */
    private final String threadName;

    /** Loopback port owned while this instance is active. */
    private final int port;

    /** Bound server, or null while another process owns the port. */
    private ServerSocket server;

    private boolean closed;

    /**
     * Creates a single-instance guard for one loopback port.
     *
     * @param threadName the name of the daemon thread watching for a newer launch
     * @param port the loopback port that identifies the application instance
     */
    public SingleInstance(String threadName, int port) {
        this.threadName = Objects.requireNonNull(threadName, "threadName");
        this.port = port;
    }

    /**
     * Claims the loopback port. If another instance currently owns it, asks that instance to exit
     * and retries until the port is free or the attempts run out.
     *
     * @param onTakeover called on the event dispatch thread when a later launch asks this instance
     *        to retire; it should close the application or call {@link #close()}
     * @return true when this instance owns the port, false when it never became free or the
     *         calling thread was interrupted
     */
    public synchronized boolean claim(Runnable onTakeover) {
        Objects.requireNonNull(onTakeover, "onTakeover");
        if (closed) {
            throw new IllegalStateException("This instance guard is closed");
        }
        if (server != null) {
            return true;
        }
        if (bind(onTakeover)) {
            return true;
        }
        retire();
        for (int attempt = 0; attempt < RETIRE_ATTEMPTS; attempt++) {
            try {
                Thread.sleep(RETIRE_DELAY);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
            if (bind(onTakeover)) {
                return true;
            }
        }
        return false;
    }

    /** Binds the port and starts the daemon watcher when it is free. */
    private boolean bind(Runnable onTakeover) {
        try {
            ServerSocket bound = new ServerSocket(port, 1, InetAddress.getLoopbackAddress());
            server = bound;
            Thread watcher = new Thread(() -> watch(bound, onTakeover), threadName);
            watcher.setDaemon(true);
            watcher.start();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Waits for one retirement request and hands it to the host on the event dispatch thread. */
    private static void watch(ServerSocket server, Runnable onTakeover) {
        try (Socket request = server.accept()) {
            // Closing the request is enough; the caller only needs the connection.
        } catch (IOException e) {
            return;
        }
        SwingUtilities.invokeLater(onTakeover);
    }

    /** Asks the instance currently holding the port to shut down so this launch can take over. */
    private void retire() {
        try (Socket request = new Socket()) {
            request.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), RETIRE_TIMEOUT);
            request.getOutputStream().write('Q');
            request.getOutputStream().flush();
        } catch (IOException ignored) {
            // The port may belong to an unrelated process; starting anyway is the safe fallback.
        }
    }

    /** Stops watching the port and makes it available to another instance. Idempotent. */
    @Override
    public synchronized void close() {
        closed = true;
        if (server != null) {
            try {
                server.close();
            } catch (IOException ignored) {
                // Closing only releases the port.
            }
        }
    }
}
