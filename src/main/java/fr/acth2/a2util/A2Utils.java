package fr.acth2.a2util;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatPropertiesLaf;
import fr.acth2.a2util.arguments.Arguments;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.memory.MemoryManager;
import fr.acth2.a2util.sounds.GlobalSoundPlayer;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2util.update.ClientSide;
import fr.acth2.a2util.update.ServerSide;
import fr.acth2.a2util.update.UpdateManager;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class A2Utils {

    private static Arguments programArguments;
    private static MemoryManager memoryManager;
    private static AtomicBoolean hasSetup = new AtomicBoolean(false);
    private static GlobalSoundPlayer globalSoundPlayer;
    private static UpdateManager updateManager = null;
    private static String staticName;
    private static ClientSide client;
    private static ServerSide server;

    public static void setup(String name, String[] args) {
        setup(name, args, Theme.WHITE, "", "");
    }

    public static void setup(String name, String[] args, Theme theme) {
        setup(name, args, theme, "", "");
    }

    public static void setup(String name, String[] args, Theme theme, String currentVersion, String updateServerLink) {
        staticName = name;
        Logger.initialize(name);
        hasSetup.set(true);

        memoryManager = new MemoryManager(name);
        globalSoundPlayer = new GlobalSoundPlayer();

        if (currentVersion != null && updateServerLink != null) {
            client = new ClientSide(currentVersion, name);
            server = new ServerSide(client, updateServerLink);
            updateManager = new UpdateManager(client, server);
        }

        ArrayList<String> registrar = new ArrayList<>();
        for (String arg : args) {
            registrar.add(arg.replace("-", ""));
        }
        programArguments = new Arguments(registrar);

        if (theme == null) return;

        Properties props = new Properties();
        try (InputStream in = openTheme(theme)) {
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        FlatLaf.setup(new FlatPropertiesLaf(theme.name(), props));
    }

    private static InputStream openTheme(Theme theme) throws IOException {
        String path = theme.getPath();

        if (theme != Theme.CUSTOM) {
            InputStream builtIn = A2Utils.class.getClassLoader().getResourceAsStream(path);

            if (builtIn == null) {
                throw new IllegalStateException(path + " not found");
            }

            return builtIn;
        }

        if (path == null || path.isEmpty()) {
            throw new IllegalStateException("Theme.CUSTOM requires Theme.CUSTOM.setPath(...) before setup");
        }

        Path file = Paths.get(path);

        if (Files.isRegularFile(file)) {
            return Files.newInputStream(file);
        }

        ClassLoader appLoader = Thread.currentThread().getContextClassLoader();

        if (appLoader != null) {
            InputStream fromApp = appLoader.getResourceAsStream(
                    path.startsWith("/") ? path.substring(1) : path
            );

            if (fromApp != null) {
                return fromApp;
            }
        }

        throw new IllegalStateException("Custom theme not found: " + path);
    }

    public static String pickFile() {
        JFileChooser chooser = new JFileChooser() {
            @Override
            protected JDialog createDialog(Component parent)
                    throws HeadlessException {

                JDialog dialog = super.createDialog(parent);
                dialog.setResizable(false);
                dialog.setSize(900, 600);
                dialog.setLocationRelativeTo(parent);

                return dialog;
            }
        };

        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setMultiSelectionEnabled(false);

        int result = chooser.showOpenDialog(null);

        return result == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().getAbsolutePath()
                : null;
    }

    public static String getRandomString(int length, boolean lowerCase) {
        String saltChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        if (lowerCase) saltChars = saltChars.toLowerCase();

        StringBuilder salt = new StringBuilder();
        Random rnd = new Random();
        while (salt.length() < length) {
            int index = (int) (rnd.nextFloat() * saltChars.length());
            salt.append(saltChars.charAt(index));
        }
        String saltStr = salt.toString();
        return saltStr;
    }

    public static void stopProgram(int exitCode) {
        Logger.log("Exiting program with code " + exitCode + ".");
        globalSoundPlayer.close();

        System.exit(exitCode);
    }

    public static GlobalSoundPlayer getGlobalSoundPlayer() {
        return globalSoundPlayer;
    }

    public static Arguments getProgramArguments() {
        return programArguments;
    }

    public static MemoryManager getMemoryManager() {
        return memoryManager;
    }

    public static boolean hasSetup() {
        return hasSetup.get();
    }

    public static String getName() {
        return staticName;
    }

    public static String NULL_DEVICE() {
        return System.getProperty("os.name").toLowerCase().contains("win") ? "NUL" : "/dev/null";
    }

    public static Path getApplicationJar() {
        String command = System.getProperty("sun.java.command");

        if (command == null || command.isEmpty()) {
            throw new IllegalStateException("Cannot locate application jar file.");
        }

        String main = command.split(" ")[0];
        Path path = Paths.get(main);

        if (!path.isAbsolute()) {
            path = Paths.get(System.getProperty("user.dir")).resolve(path);
        }

        path = path.toAbsolutePath().normalize();
        if (Files.isRegularFile(path) && path.toString().endsWith(".jar")) {
            return path;
        }

        throw new IllegalStateException("Application was not launched using a jar: " + main);
    }

    public static UpdateManager getUpdateManager() {
        return updateManager;
    }

    public static ClientSide getClientSide() {
        return client;
    }

    public static ServerSide getServerSide() {
        return server;
    }
}
