/*
 * Copyright (C) 2026 The LAEVATAIN Development Team
 *
 * Licensed under the MIT License (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          https://opensource.org/licenses/MIT
 */
package laevatain.preference;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import javax.swing.Icon;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.formdev.flatlaf.extras.FlatSVGIcon;

class IconsTest {

    private static final String SVG = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 14 14">
              <rect x="3" y="3" width="8" height="8"/>
            </svg>
            """;

    @Test
    void rendersIconsFromARebuiltJarEvenWithAnOldArchiveCached(@TempDir Path directory) throws Exception {
        Path jar = directory.resolve("icons.jar");
        writeJar(jar, false);
        FileTime initialTime = Files.getLastModifiedTime(jar);
        URL resource = URI.create("jar:" + jar.toUri() + "!/icon.svg").toURL();
        JarURLConnection cached = (JarURLConnection) resource.openConnection();
        cached.setUseCaches(true);

        try (var cachedJar = cached.getJarFile()) {
            assertNotNull(cachedJar.getJarEntry("icon.svg"));
            // Move the icon to a different offset while the original JarFile is still cached.
            writeJar(jar, true);
            Files.setLastModifiedTime(jar, FileTime.fromMillis(initialTime.toMillis() + 2_000));

            FlatSVGIcon original = new FlatSVGIcon(resource).derive(14, 14);
            assertEquals(Color.RED.getRGB(), centerPixel(original));
            assertEquals(Color.BLUE.getRGB(), centerPixel(Icons.svg(resource, 14, Color.BLUE)));
        }
    }

    private static void writeJar(Path jar, boolean insertEntry) throws IOException {
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar))) {
            if (insertEntry) {
                output.putNextEntry(new JarEntry("other"));
                output.write("New entry before the icon".getBytes(StandardCharsets.UTF_8));
                output.closeEntry();
            }
            output.putNextEntry(new JarEntry("icon.svg"));
            output.write(SVG.getBytes(StandardCharsets.UTF_8));
            output.closeEntry();
        }
    }

    private static int centerPixel(Icon icon) {
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            icon.paintIcon(null, graphics, 0, 0);
        } finally {
            graphics.dispose();
        }
        return image.getRGB(image.getWidth() / 2, image.getHeight() / 2);
    }
}
