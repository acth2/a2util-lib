package fr.acth2.a2util.themes;

public enum Theme {
    WHITE("themes/white.properties"), DARK("themes/dark.properties"), CUSTOM(null);

    private String path;

    Theme(String path) {
        this.path = path;
    }

    public void setPath(String path) {
        if (this != CUSTOM) {
            throw new UnsupportedOperationException("Only Theme.CUSTOM has a configurable path");
        }

        this.path = path;
    }

    public String getPath() {
        return path;
    }
}