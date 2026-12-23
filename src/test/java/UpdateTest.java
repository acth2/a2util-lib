import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.update.UpdateManager;

import java.io.IOException;

public class UpdateTest {
    public static void main(String[] args) throws IOException {
        A2Utils.setup("test_client", args, null, "v0.0.1", "https://acth2server.online/a2updater");
        UpdateManager updateManager = A2Utils.getUpdateManager();

        Logger.log("Server message: " + updateManager.getServerSide().getServerInformation());
        Logger.log("The latest version of the application is: " + updateManager.getServerSide().getLatestVersion());
        Logger.log("The current version of the application is: " + updateManager.getClientSide().getVersion());
        Logger.log("There are " + updateManager.getServerSide().getAvailableVersions() + " total versions of the application on the server.");

        while(true) {}
    }
}