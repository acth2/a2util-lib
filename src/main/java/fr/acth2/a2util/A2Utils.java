package fr.acth2.a2util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.FlatLaf;
import fr.acth2.a2util.arguments.Arguments;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.memory.MemoryManager;
import fr.acth2.a2util.sounds.GlobalSoundPlayer;
import fr.acth2.a2util.update.ClientSide;
import fr.acth2.a2util.update.ServerSide;
import fr.acth2.a2util.update.UpdateManager;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.InsetsUIResource;
import javax.swing.plaf.basic.BasicBorders;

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
        setup(name, args, false, true, "", "");
    }

    public static void setup(String name, String[] args, boolean loadLaF, boolean whiteMode) {
        setup(name, args, loadLaF, whiteMode, "", "");
    }

    public static void setup(String name, String[] args, boolean loadLaF, boolean whiteMode, String currentVersion, String updateServerLink) {
        staticName = name;
        Logger.initialize(name);
        hasSetup.set(true);

        memoryManager = new MemoryManager(name);
        globalSoundPlayer = new GlobalSoundPlayer();

        client = new ClientSide(currentVersion, name);
        server = new ServerSide(client, updateServerLink);
        updateManager = new UpdateManager(client, server);

        ArrayList<String> registrar = new ArrayList<>();
        for (String arg : args) {
            registrar.add(arg.replace("-", ""));
        }

        programArguments = new Arguments(registrar);

        if (!loadLaF) {
            return;
        }

        FlatLaf.setGlobalExtraDefaults(
                Collections.singletonMap(
                        "@accentColor",
                        whiteMode ? "#B8B8B8" : "#000000"
                )
        );

        if (whiteMode) {
            FlatLightLaf.setup();
            configureWhiteMode();
        } else {
            FlatDarkLaf.setup();
            configureDarkMode();
        }

        configureCheckbox(whiteMode);
        configureTextComponents(whiteMode);
        configureScrollPanes(whiteMode);
        installTableCheckBoxes();
        installTextAreaDefaults();

        configureCheckbox(whiteMode);
        installTableCheckBoxes();
    }

    private static void configureScrollPanes(boolean whiteMode) {
        ColorUIResource background = whiteMode ? color(255, 255, 255) : color(35, 35, 35);
        ColorUIResource thumb = whiteMode ? color(205, 205, 205) : color(75, 75, 75);
        ColorUIResource thumbHover = whiteMode ? color(175, 175, 175) : color(105, 105, 105);
        ColorUIResource thumbPressed = whiteMode ? color(145, 145, 145) : color(135, 135, 135);

        UIManager.put(
                "ScrollPane.border",
                new BorderUIResource(BorderFactory.createEmptyBorder())
        );
        UIManager.put("ScrollPane.background", background);
        UIManager.put("Viewport.background", background);

        UIManager.put("ScrollBar.track", background);
        UIManager.put("ScrollBar.thumb", thumb);
        UIManager.put("ScrollBar.hoverThumbColor", thumbHover);
        UIManager.put("ScrollBar.pressedThumbColor", thumbPressed);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 0);
        UIManager.put("ScrollBar.trackArc", 0);
        UIManager.put("ScrollBar.thumbInsets", new InsetsUIResource(2, 2, 2, 2));
        UIManager.put("ScrollBar.showButtons", false);
    }

    private static void configureTextComponents(boolean whiteMode) {
        ColorUIResource background = whiteMode ? color(255, 255, 255) : color(35, 35, 35);
        ColorUIResource foreground = whiteMode ? color(0, 0, 0) : color(255, 255, 255);
        ColorUIResource caret = whiteMode ? color(0, 0, 0) : color(255, 255, 255);
        ColorUIResource inactiveBackground = whiteMode ? color(245, 245, 245) : color(45, 45, 45);
        ColorUIResource disabledBackground = whiteMode ? color(240, 240, 240) : color(55, 55, 55);
        ColorUIResource inactiveForeground = whiteMode ? color(140, 140, 140) : color(150, 150, 150);
        ColorUIResource selectionBackground = whiteMode ? color(196, 192, 192) : color(0, 0, 0);
        ColorUIResource selectionForeground = whiteMode ? color(100, 100, 100) : color(255, 255, 255);

        FontUIResource monoFont = new FontUIResource("Monospaced", Font.PLAIN, 13);
        BorderUIResource borderlessMargin = new BorderUIResource(new BasicBorders.MarginBorder());

        String[] prefixes = {
                "TextArea.",
                "TextField.",
                "PasswordField.",
                "FormattedTextField."
        };

        for (String prefix : prefixes) {
            UIManager.put(prefix + "background", background);
            UIManager.put(prefix + "foreground", foreground);
            UIManager.put(prefix + "caretForeground", caret);
            UIManager.put(prefix + "inactiveBackground", inactiveBackground);
            UIManager.put(prefix + "disabledBackground", disabledBackground);
            UIManager.put(prefix + "inactiveForeground", inactiveForeground);
            UIManager.put(prefix + "selectionBackground", selectionBackground);
            UIManager.put(prefix + "selectionForeground", selectionForeground);
            UIManager.put(prefix + "font", monoFont);
            UIManager.put(prefix + "border", borderlessMargin);
            UIManager.put(
                    prefix + "margin",
                    prefix.equals("TextArea.")
                            ? new InsetsUIResource(15, 15, 15, 15)
                            : new InsetsUIResource(8, 12, 8, 12)
            );
        }
    }

    private static void installTextAreaDefaults() {
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (!(event.getSource() instanceof JTextArea)) {
                return;
            }

            JTextArea area = (JTextArea) event.getSource();

            if (area.getClientProperty("a2.textAreaConfigured") != null) {
                return;
            }

            area.putClientProperty("a2.textAreaConfigured", Boolean.TRUE);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
        }, AWTEvent.HIERARCHY_EVENT_MASK);
    }

    private static void configureCheckbox(boolean whiteMode) {
        ColorUIResource background;
        ColorUIResource selectedBackground;
        ColorUIResource border;
        ColorUIResource selectedBorder;
        ColorUIResource checkmark;
        ColorUIResource disabledBackground;
        ColorUIResource disabledCheckmark;

        if (whiteMode) {
            background = color(255, 255, 255);
            selectedBackground = color(255, 255, 255);
            border = color(220, 220, 220);
            selectedBorder = color(205, 205, 205);
            checkmark = color(165, 165, 165);
            disabledBackground = color(250, 250, 250);
            disabledCheckmark = color(205, 205, 205);
        } else {
            background = color(35, 35, 35);
            selectedBackground = color(35, 35, 35);
            border = color(255, 255, 255);
            selectedBorder = color(255, 255, 255);
            checkmark = color(255, 255, 255);
            disabledBackground = color(55, 55, 55);
            disabledCheckmark = color(150, 150, 150);
        }

        putCheckboxColors(
                "CheckBox.icon.",
                background,
                selectedBackground,
                border,
                selectedBorder,
                checkmark,
                disabledBackground,
                disabledCheckmark
        );

        putCheckboxColors(
                "CheckBox.icon[filled].",
                background,
                selectedBackground,
                border,
                selectedBorder,
                checkmark,
                disabledBackground,
                disabledCheckmark
        );

        UIManager.put("CheckBox.icon.style", "filled");
        UIManager.put("CheckBox.opaque", true);

        UIManager.put(
                "CheckBox.background",
                whiteMode ? color(255, 255, 255) : color(35, 35, 35)
        );

        UIManager.put(
                "CheckBox.foreground",
                whiteMode ? color(100, 100, 100) : color(255, 255, 255)
        );
    }

    private static void putCheckboxColors(
            String prefix,
            ColorUIResource background,
            ColorUIResource selectedBackground,
            ColorUIResource border,
            ColorUIResource selectedBorder,
            ColorUIResource checkmark,
            ColorUIResource disabledBackground,
            ColorUIResource disabledCheckmark
    ) {
        UIManager.put(prefix + "background", background);
        UIManager.put(prefix + "selectedBackground", selectedBackground);

        UIManager.put(prefix + "borderColor", border);
        UIManager.put(prefix + "selectedBorderColor", selectedBorder);

        UIManager.put(prefix + "checkmarkColor", checkmark);

        UIManager.put(prefix + "disabledBackground", disabledBackground);
        UIManager.put(prefix + "disabledCheckmarkColor", disabledCheckmark);
        UIManager.put(prefix + "disabledBorderColor", disabledCheckmark);
        UIManager.put(
                prefix + "disabledSelectedBorderColor",
                disabledCheckmark
        );
    }

    private static ColorUIResource color(int r, int g, int b) {
        return new ColorUIResource(r, g, b);
    }

    private static void configureDarkMode() {
        UIDefaults lafDefaults = UIManager.getLookAndFeelDefaults();

        for (Object uiKey : new ArrayList<>(lafDefaults.keySet())) {
            if (!(uiKey instanceof String)) {
                continue;
            }

            if (!(lafDefaults.get(uiKey) instanceof Color)) {
                continue;
            }

            String keyStr = ((String) uiKey).toLowerCase();

            if ((keyStr.contains("selection")
                    && keyStr.endsWith("background"))
                    || keyStr.equals("texthighlight")) {

                UIManager.put(
                        uiKey,
                        new ColorUIResource(Color.BLACK)
                );

            } else if ((keyStr.contains("selection")
                    && keyStr.endsWith("foreground"))
                    || keyStr.equals("texthighlighttext")) {

                UIManager.put(
                        uiKey,
                        new ColorUIResource(Color.WHITE)
                );

            } else if (keyStr.endsWith("foreground")
                    || keyStr.endsWith("disabledtext")) {

                UIManager.put(
                        uiKey,
                        new ColorUIResource(Color.BLACK)
                );
            }
        }

        ColorUIResource black = color(0, 0, 0);
        ColorUIResource white = color(255, 255, 255);
        ColorUIResource panelColor =
                new ColorUIResource(new Color(-13618636));

        Color frameDefault = UIManager.getColor("Panel.background");

        if (frameDefault != null) {
            UIManager.put(
                    "A2.frameBackground",
                    new Color(frameDefault.getRGB())
            );
        }

        UIManager.put("Panel.background", panelColor);
        UIManager.put("Panel.opaque", true);

        UIManager.put("Component.focusColor", black);
        UIManager.put("Component.focusedBorderColor", black);
        UIManager.put("Button.focusedBorderColor", black);
        UIManager.put("Button.default.focusedBorderColor", black);
        UIManager.put("Button.default.focusColor", black);

        UIManager.put("TitledBorder.titleColor", white);

        String[] buttonKeys = {
                "background",
                "foreground",
                "hoverBackground",
                "pressedBackground",
                "borderColor",
                "focusedBorderColor",
                "focusColor",
                "hoverBorderColor"
        };

        for (String buttonKey : buttonKeys) {
            Color regular = UIManager.getColor("Button." + buttonKey);

            if (regular != null) {
                UIManager.put(
                        "Button.default." + buttonKey,
                        new ColorUIResource(regular)
                );
            }
        }
    }

    private static void configureWhiteMode() {
        ColorUIResource gray = color(180, 180, 180);
        ColorUIResource textGray = color(100, 100, 100);
        ColorUIResource white = color(255, 255, 255);
        ColorUIResource lightPanel = color(212, 212, 212);

        UIDefaults lafDefaults = UIManager.getLookAndFeelDefaults();

        for (Object uiKey : new ArrayList<>(lafDefaults.keySet())) {
            if (!(uiKey instanceof String)) {
                continue;
            }

            if (!(lafDefaults.get(uiKey) instanceof Color)) {
                continue;
            }

            String keyStr = ((String) uiKey).toLowerCase();

            if ((keyStr.contains("selection")
                    && keyStr.endsWith("background"))
                    || keyStr.equals("texthighlight")) {

                UIManager.put(
                        uiKey,
                        new ColorUIResource(196, 192, 192)
                );

            } else if ((keyStr.contains("selection")
                    && keyStr.endsWith("foreground"))
                    || keyStr.equals("texthighlighttext")) {

                UIManager.put(uiKey, textGray);
            }
        }

        Color frameDefault = UIManager.getColor("Panel.background");

        if (frameDefault != null) {
            UIManager.put(
                    "A2.frameBackground",
                    new Color(frameDefault.getRGB())
            );
        }

        UIManager.put("Panel.background", lightPanel);
        UIManager.put("Panel.opaque", true);

        UIManager.put("Component.focusColor", gray);
        UIManager.put("Component.focusedBorderColor", gray);
        UIManager.put("Button.focusedBorderColor", gray);
        UIManager.put("Button.default.focusedBorderColor", gray);
        UIManager.put("Button.default.focusColor", gray);

        UIManager.put("TitledBorder.titleColor", textGray);

        UIManager.put("CheckBox.background", white);
        UIManager.put("CheckBox.foreground", textGray);

        UIManager.put("ProgressBar.background", color(245, 245, 245));
        UIManager.put("ProgressBar.foreground", color(215, 215, 215));
        UIManager.put("ProgressBar.selectionBackground", textGray);
        UIManager.put("ProgressBar.selectionForeground", textGray);

        UIManager.put("ProgressBar.horizontalSize", new Dimension(146, 16));
        UIManager.put("ProgressBar.verticalSize", new Dimension(16, 146));
    }

    private static void installTableCheckBoxes() {
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (!(event.getSource() instanceof JTable)) {
                return;
            }

            JTable table = (JTable) event.getSource();

            if (table.getClientProperty("a2.checkBoxInstalled") != null) {
                return;
            }

            table.putClientProperty(
                    "a2.checkBoxInstalled",
                    Boolean.TRUE
            );

            final JCheckBox rendererBox = new JCheckBox();
            rendererBox.setHorizontalAlignment(SwingConstants.CENTER);
            rendererBox.setOpaque(true);

            table.setDefaultRenderer(
                    Boolean.class,
                    (t, value, isSelected, hasFocus, row, column) -> {
                        rendererBox.setSelected(
                                value instanceof Boolean
                                        && (Boolean) value
                        );

                        rendererBox.setBackground(
                                isSelected
                                        ? t.getSelectionBackground()
                                        : t.getBackground()
                        );

                        rendererBox.setForeground(
                                isSelected
                                        ? t.getSelectionForeground()
                                        : t.getForeground()
                        );

                        return rendererBox;
                    }
            );

            JCheckBox editorBox = new JCheckBox();
            editorBox.setHorizontalAlignment(SwingConstants.CENTER);
            editorBox.setOpaque(true);
            editorBox.setBackground(table.getSelectionBackground());

            table.setDefaultEditor(
                    Boolean.class,
                    new DefaultCellEditor(editorBox)
            );
        }, AWTEvent.HIERARCHY_EVENT_MASK);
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
