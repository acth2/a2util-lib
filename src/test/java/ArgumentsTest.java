import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

import javax.swing.*;

public class ArgumentsTest {
    public static void main(String[] args) {
        A2Utils.setup("test", args, false, false);
        if (A2Utils.getProgramArguments().hasArg("test0")) {
            System.out.println("test0");
        }

        if (A2Utils.getProgramArguments().hasArg("test1")) {
            System.out.println("test1");
        }

        if (A2Utils.getProgramArguments().hasArg("debug")) {
            Logger.debugLog("test2");
        }
    }
}
