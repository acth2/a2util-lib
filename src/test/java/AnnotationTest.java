import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;

import javax.swing.*;
import java.awt.*;

@Window(name = "test", width = 800, height = 600)
public class AnnotationTest extends A2Window {
    public AnnotationTest() {
        JLabel l = new JLabel("test");
        setResizable(false);
        setLayout(new FlowLayout());
        add(l);
    }

    public static void main(String[] args) {
        A2Utils.setup("test", args, true, false);

        AnnotationTest test = new AnnotationTest();
        test.showWindow();
    }
}
