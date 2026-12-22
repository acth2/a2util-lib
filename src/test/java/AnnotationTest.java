import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;
import fr.acth2.a2util.window.WindowType;

import javax.swing.*;
import java.awt.*;

@Window(name = "test", width = -1, height = -1, type = WindowType.NORMAL)
public class AnnotationTest extends A2Window {
    public AnnotationTest() {
        JLabel l = new JLabel("test");
        setResizable(false);
        setLayout(new FlowLayout());
        add(l);
    }

    public static void main(String[] args) {
        A2Utils.setup("test", args, Theme.DARK);

        AnnotationTest test = new AnnotationTest();
        test.showWindow();
    }
}
