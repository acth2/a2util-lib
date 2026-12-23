package fr.acth2.a2util.update;

import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UpdateManager {
    private final ClientSide clientSide;
    private final ServerSide serverSide;

    private boolean autoUpdate = A2Utils.getMemoryManager().getBool("autoUpdate", false);
    private boolean askUpdate = A2Utils.getMemoryManager().getBool("askUpdate", true);
    private int popupDelay = A2Utils.getMemoryManager().getInt("updatePopupDelay", 5);

    public UpdateManager(ClientSide clientSide, ServerSide serverSide) {
        if (clientSide == null || serverSide == null) Logger.debugLog("Built-in a2util updating service is not implemented.");

        this.clientSide = clientSide;
        this.serverSide = serverSide;

        if (!autoUpdate) return;
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.schedule(() -> {
            if (askUpdate) {
                int response = 0;
                try {
                    response = JOptionPane.showConfirmDialog(null, "An update is available, (" + clientSide.getVersion() + "==>" + serverSide.getLatestVersion() + ")\nDo you wish to update?", A2Utils.getName() + " has an update.", JOptionPane.YES_NO_OPTION);
                } catch (IOException e) { throw new RuntimeException(e); }
                if (response == JOptionPane.NO_OPTION) return;
            }

            try {
                updateApplication(clientSide, serverSide, serverSide.getLatestVersion());
            } catch (Exception e) {
                Logger.err("Update failed.");
                throw new RuntimeException(e);
            }

            scheduler.shutdown();
        }, popupDelay, TimeUnit.SECONDS);
    }

    public void updateApplication(ClientSide client, ServerSide server, String version) throws Exception {
        Path directory = A2Utils.getApplicationJar().getParent();

        Path latestJar = directory.resolve("latest.jar");
        Path updaterJar = directory.resolve("updater.jar");

        try (java.io.InputStream input = URI.create(server.getServerLink() + "/" + client.getName() + "/" + version + "/latest.jar").toURL().openStream()) {
            Files.copy(input, latestJar, StandardCopyOption.REPLACE_EXISTING);
        }

        try (java.io.InputStream input = URI.create(server.getServerLink() + "/updater.jar").toURL().openStream()) {
            Files.copy(input, updaterJar, StandardCopyOption.REPLACE_EXISTING);
        }

        new ProcessBuilder(
                Paths.get(System.getProperty("java.home"), "bin", "java").toString(),
                "-jar",
                updaterJar.toString(),

                A2Utils.getApplicationJar().toString(),
                latestJar.toString())

                .directory(directory.toFile())
                .redirectOutput(new File(A2Utils.NULL_DEVICE()))
                .redirectError(new File(A2Utils.NULL_DEVICE()))
                .redirectInput(new File(A2Utils.NULL_DEVICE()))
                .start();

        System.exit(0);
    }

    public void setAskUpdate(boolean askUpdate) {
        this.askUpdate = askUpdate;
        A2Utils.getMemoryManager().setBool("askUpdate", askUpdate);
    }

    public void setAutoUpdate(boolean autoUpdate) {
        this.autoUpdate = autoUpdate;
        A2Utils.getMemoryManager().setBool("autoUpdate", autoUpdate);
    }

    public boolean getAutoUpdate() {
        return this.autoUpdate;
    }

    public boolean getAskUpdate() {
        return this.askUpdate;
    }

    public int getPopupDelay() {
        return popupDelay;
    }

    public void setPopupDelay(int popupDelay) {
        this.popupDelay = popupDelay;
        A2Utils.getMemoryManager().setInt("updatePopupDelay", popupDelay);
    }

    public boolean isClientOutdated() throws IOException {
        return !clientSide.getVersion().equals(serverSide.getLatestVersion());
    }

    public ClientSide getClientSide() {
        return clientSide;
    }

    public ServerSide getServerSide() {
        return serverSide;
    }
}
