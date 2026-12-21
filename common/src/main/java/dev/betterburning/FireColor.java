package dev.betterburning;

public final class FireColor {
    private FireColor() {}

    public static int at(float f) {
        return f < .12f ? 0xffb52b0c : f < .28f ? 0xffe94707 : f < .46f ? 0xfffa6608
             : f < .64f ? 0xffff8d0e : f < .81f ? 0xffffb221 : f < .95f ? 0xffffd453 : 0xffffe78b;
    }
}
