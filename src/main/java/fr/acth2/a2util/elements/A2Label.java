package fr.acth2.a2util.elements;

import javax.swing.*;
import java.awt.*;

public class A2Label extends JLabel {

    public A2Label(String text, int size) {
        super(text);
        setFont(new Font("Arial", Font.PLAIN, size));
    }

    public A2Label(String text) {
        this(text, 16);
    }

    public A2Label() {
        this("", 16);
    }

    public void setPlainFont() {
        setFont(getFont().deriveFont(Font.PLAIN));
    }

    public void setItalicFont() {
        setFont(getFont().deriveFont(Font.ITALIC));
    }

    public void setBoldFont() {
        setFont(getFont().deriveFont(Font.BOLD));
    }

    public void setFontName(String fontName) {
        Font current = getFont();
        setFont(new Font(fontName, current.getStyle(), current.getSize()));
    }

    public void setTextSize(int size) {
        Font current = getFont();
        setFont(new Font(current.getName(), current.getStyle(), size));
    }
}