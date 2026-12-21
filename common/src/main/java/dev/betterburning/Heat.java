package dev.betterburning;

public interface Heat {
    int FADE = 24;
    int IGNITE = 8;
    int CHAR = 20 * 15;
    int CHAR_HOLD = 20 * 5;
    float betterburning$intensity(float partial);
    boolean betterburning$hasSoot();
    Plume betterburning$plume();
}
