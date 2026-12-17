import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.update.ServerSide;
import fr.acth2.a2util.update.UpdateManager;

import java.io.IOException;

public class UpdateTest {
    public static void main(String[] args) throws IOException {
        A2Utils.setup("test_client", args, true, false, "v0.0.0", "https://acth2server.online/a2updater");
        UpdateManager updateManager = A2Utils.getUpdateManager();

        updateManager.setAutoUpdate(true);

        while(true) {}
    }
}
