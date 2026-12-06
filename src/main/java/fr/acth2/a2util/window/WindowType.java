package fr.acth2.a2util.window;

import javax.swing.WindowConstants;

public enum WindowType {
    NORMAL(1280, 720, WindowConstants.EXIT_ON_CLOSE),
    SUB(800, 600, WindowConstants.HIDE_ON_CLOSE),
    POPUP(512, 382, WindowConstants.HIDE_ON_CLOSE);

    public final int defaultWidth;
    public final int defaultHeight;
    public final int closeOperation;

    WindowType(int defaultWidth, int defaultHeight, int closeOperation) {
        this.defaultWidth = defaultWidth;
        this.defaultHeight = defaultHeight;
        this.closeOperation = closeOperation;
    }
}