package org.gradle.wrapper;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Minimal bootstrap launcher for the official Gradle distribution configured in
 * gradle-wrapper.properties. It keeps the project usable without a system Gradle install.
 */
public final class GradleWrapperMain {
    private GradleWrapperMain() {}

    public static void main(String[] args) throws Exception {
        Path project = Path.of(System.getProperty("cellradar.project.dir", System.getProperty("user.dir")))
                .toAbsolutePath().normalize();
        Path propertiesFile = project.resolve("gradle/wrapper/gradle-wrapper.properties");
        if (!Files.isRegularFile(propertiesFile)) {
            throw new IllegalStateException("Gradle wrapper properties not found: " + propertiesFile);
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(propertiesFile)) { properties.load(in); }
        String distributionUrl = properties.getProperty("distributionUrl");
        if (distributionUrl == null || distributionUrl.isBlank()) {
            throw new IllegalStateException("distributionUrl is missing from gradle-wrapper.properties");
        }

        String archiveName = distributionUrl.substring(distributionUrl.lastIndexOf('/') + 1);
        String distributionName = archiveName.replaceFirst("-(bin|all)\\.zip$", "");
        String archiveVariant = archiveName.endsWith("-all.zip") ? "all" : "bin";
        Path cache = Path.of(System.getProperty("user.home"), ".gradle", "wrapper", "dists",
                distributionName + "-" + archiveVariant, "cellradar-bootstrap");
        Files.createDirectories(cache);
        String folderName = distributionName;
        Path distributionHome = cache.resolve(folderName);
        Path gradleExecutable = distributionHome.resolve(isWindows() ? "bin/gradle.bat" : "bin/gradle");

        if (!Files.isRegularFile(gradleExecutable)) {
            Path archive = cache.resolve(archiveName);
            if (!Files.isRegularFile(archive) || Files.size(archive) < 1024) {
                download(distributionUrl, archive);
            }
            extractSafely(archive, cache);
        }
        if (!Files.isRegularFile(gradleExecutable)) {
            throw new IllegalStateException("Gradle distribution extracted, but executable was not found: " + gradleExecutable);
        }
        if (!isWindows()) gradleExecutable.toFile().setExecutable(true, true);

        List<String> command = new ArrayList<>();
        if (isWindows()) { command.add("cmd.exe"); command.add("/c"); }
        command.add(gradleExecutable.toString());
        for (String arg : args) command.add(arg);
        Process process = new ProcessBuilder(command).directory(project.toFile()).inheritIO().start();
        System.exit(process.waitFor());
    }

    private static void download(String location, Path destination) throws IOException {
        System.out.println("Downloading configured Gradle distribution: " + location);
        Path partial = destination.resolveSibling(destination.getFileName() + ".part");
        URL url = new URL(location);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(20_000);
        connection.setReadTimeout(60_000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "CELL-RADAR-Gradle-Bootstrap/1.0");
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            connection.disconnect();
            throw new IOException("Gradle distribution download failed with HTTP " + status);
        }
        try (InputStream in = new BufferedInputStream(connection.getInputStream());
             BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(partial))) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        } finally { connection.disconnect(); }
        Files.move(partial, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private static void extractSafely(Path archive, Path destination) throws IOException {
        System.out.println("Extracting Gradle distribution…");
        Path normalizedRoot = destination.toAbsolutePath().normalize();
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(Files.newInputStream(archive)))) {
            ZipEntry entry;
            byte[] buffer = new byte[64 * 1024];
            while ((entry = zip.getNextEntry()) != null) {
                Path target = normalizedRoot.resolve(entry.getName()).normalize();
                if (!target.startsWith(normalizedRoot)) throw new IOException("Unsafe path in Gradle archive");
                if (entry.isDirectory()) Files.createDirectories(target);
                else {
                    Path parent = target.getParent();
                    if (parent != null) Files.createDirectories(parent);
                    try (BufferedOutputStream out = new BufferedOutputStream(Files.newOutputStream(target))) {
                        int read;
                        while ((read = zip.read(buffer)) != -1) out.write(buffer, 0, read);
                    }
                }
                zip.closeEntry();
            }
        }
    }

    private static boolean isWindows() { return System.getProperty("os.name", "").toLowerCase().contains("win"); }
}
