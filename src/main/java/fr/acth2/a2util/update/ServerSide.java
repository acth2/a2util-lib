package fr.acth2.a2util.update;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;

public class ServerSide {
    private final String server;
    private final ClientSide client;
    private String userAgent;

    public ServerSide(ClientSide client, String serverLink) {
        if (!A2Utils.hasSetup()) {
            throw new IllegalStateException(
                    this.getClass().getSimpleName() + " requires A2Utils.setup() to be called first."
            );
        }

        this.server = serverLink;
        this.client = client;
        this.userAgent = "a2util-" + A2Utils.getName() + "/" + client.getVersion();
    }

    public JsonObject fetchServerData() throws IOException {
        URL url = new URL(server);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("User-Agent", this.getUserAgent());
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);
        try {
            if (con.getResponseCode() == HttpURLConnection.HTTP_NOT_FOUND) {
                Logger.err("Client file is not found at " + url);
                return null;
            }

            try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    content.append(line);
                }
                return JsonParser.parseString(content.toString()).getAsJsonObject();
            }
        } finally {
            con.disconnect();
        }
    }

    public int getAvailableVersions() throws IOException {
        return this.fetchServerData().getAsJsonObject(client.getName()).get("total").getAsInt();
    }

    public String getServerInformation() throws IOException {
        return this.fetchServerData().get("_comment").getAsString();
    }

    public String getLatestVersion() throws IOException {
        return this.fetchServerData().getAsJsonObject(client.getName()).get("latest").getAsString();
    }

    public String getVersionFromIndex(int index) throws IOException {
        JsonObject json = this.fetchServerData().getAsJsonObject(client.getName());
        int i = 0;

        for (String key : json.keySet()) {
            if (key.equals("total") || key.equals("latest")) {
                continue;
            }

            if (i == index) {
                return key;
            }
            i++;
        }

        throw new IndexOutOfBoundsException("No version at index " + index);
    }

    public String getServerLink() {
        return server;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public ClientSide getClient() {
        return client;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

}
