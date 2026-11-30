package fr.acth2.a2util.arguments;

import java.util.ArrayList;

public class Arguments {
    private ArrayList<String> arguments = new ArrayList<>();

    public Arguments(ArrayList<String> registrar) {
        for (String register : registrar) arguments.add(register);
    }

    public boolean hasArg(String arg) {
        return arguments.contains(arg);
    }
}
