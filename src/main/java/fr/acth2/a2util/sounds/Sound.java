package fr.acth2.a2util.sounds;

public enum Sound {
    METAL_INFORMATION("metal_info", 1f), METAL_WARNING("metal_warn", 1f),
    GENERIC0_ERROR("generic0_error", 6f), GENERIC1_ERROR("generic1_error", 1f);

    private float volume;
    private String name;
    Sound(String name, float volume) {
        this.name = name;
        this.volume = volume;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public float getVolume() {
        return volume;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
