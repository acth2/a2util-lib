import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.themes.Theme;
import fr.acth2.a2util.window.A2Window;
import fr.acth2.a2util.window.Window;
import fr.acth2.a2util.window.WindowType;

import javax.swing.*;
import java.awt.*;

@Window(name = "Panel Test", type = WindowType.NORMAL)
public class PanelTests extends A2Window {

    public PanelTests() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        setResizable(false);
        setSize(screen);
        setLocation(0, 0);
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(screen.width / 3, screen.height));
        panel.add(new JLabel("Test panel", SwingConstants.CENTER), BorderLayout.CENTER);

        add(panel, BorderLayout.WEST);
    }

    public static void main(String[] args) {
        A2Utils.setup("panel-test", args, Theme.DARK);
        SwingUtilities.invokeLater(() -> new PanelTests().showWindow());
    }
}