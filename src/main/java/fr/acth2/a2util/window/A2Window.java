package fr.acth2.a2util.window;

import fr.acth2.a2util.A2Utils;

import javax.swing.*;
import java.awt.*;

public abstract class A2Window extends JFrame {

    public A2Window() {
        Window meta = this.getClass().getAnnotation(Window.class);

        if (!A2Utils.hasSetup()) {
            throw new IllegalStateException(
                    this.getClass().getSimpleName() + " requires A2Utils.setup() to be called first."
            );
        }

        if (meta == null) {
            throw new IllegalStateException(
                    this.getClass().getSimpleName() + " must be annotated with @Window"
            );
        }

        WindowType type = meta.type();
        int width = meta.width() > 0 ? meta.width() : type.defaultWidth;
        int height = meta.height() > 0 ? meta.height() : type.defaultHeight;

        this.setTitle(meta.name());
        this.setDefaultCloseOperation(type.closeOperation);
        this.setSize(width, height);
        this.setLocationRelativeTo(null);
        this.setLayout(null);

        applyFrameBackground();
    }

    private void applyFrameBackground() {
        Color frameBg = UIManager.getColor("A2.frameBackground");
        if (frameBg != null) {
            getContentPane().setBackground(frameBg);
            getRootPane().setBackground(frameBg);
            setBackground(frameBg);
        }
    }

    @Override
    public void setContentPane(Container contentPane) {
        super.setContentPane(contentPane);
        Color frameBg = UIManager.getColor("A2.frameBackground");
        if (frameBg != null) {
            contentPane.setBackground(frameBg);
        }
    }

    public void showWindow() {
        this.setVisible(true);
    }
}