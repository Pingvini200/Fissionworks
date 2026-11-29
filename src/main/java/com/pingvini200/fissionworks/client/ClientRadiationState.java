package com.pingvini200.fissionworks.client;

public final class ClientRadiationState {
    public static float dose = 0.0f;
    public static float ambientRate = 0.0f;
    public static float absorbedRate = 0.0f;
    public static float protection = 0.0f;
    public static boolean visible = false;

    public static void update(float d, float amb, float abs, float prot, boolean vis) {
        dose = d;
        ambientRate = amb;
        absorbedRate = abs;
        protection = prot;
        visible = vis;
    }

    private ClientRadiationState() {}
}
