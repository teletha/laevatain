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

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class SingleInstanceTest {

    @Test
    void closeReleasesThePortForAnotherInstance() throws Exception {
        int port = freePort();
        SingleInstance first = new SingleInstance("test-single-instance", port);
        try {
            assertTrue(first.claim(() -> {
            }));
        } finally {
            first.close();
        }

        SingleInstance second = new SingleInstance("test-single-instance", port);
        try {
            assertTrue(second.claim(() -> {
            }));
        } finally {
            second.close();
        }
    }

    @Test
    void newerLaunchAsksTheRunningInstanceToRetireOnTheEventDispatchThread() throws Exception {
        int port = freePort();
        CountDownLatch retired = new CountDownLatch(1);
        AtomicBoolean onEdt = new AtomicBoolean();
        SingleInstance first = new SingleInstance("test-single-instance", port);
        try {
            assertTrue(first.claim(() -> {
                onEdt.set(SwingUtilities.isEventDispatchThread());
                first.close();
                retired.countDown();
            }));

            SingleInstance second = new SingleInstance("test-single-instance", port);
            try {
                assertTrue(second.claim(() -> {
                }));
                assertTrue(retired.await(5, TimeUnit.SECONDS));
                assertTrue(onEdt.get());
            } finally {
                second.close();
            }
        } finally {
            first.close();
        }
    }

    private static int freePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        }
    }
}
