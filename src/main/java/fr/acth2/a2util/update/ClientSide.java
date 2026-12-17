package fr.acth2.a2util.update;

public class ClientSide {
    private final String version;
    private final String name;

    public ClientSide(String version, String clientName) {
        this.version = version;
        this.name = clientName;
    }

    public String getVersion() {
        return version;
    }

    public String getName() {
        return name;
    }
}
