package com.winlator.cmod.inputcontrols;

import android.util.JsonReader;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

/** Tuning for the physical controller's analog sticks. Values are 0..1 (1 = 100%). */
public class StickTuning {
    public static final float DEFAULT_DEADZONE = 0.15f; // same as ControlElement.STICK_DEAD_ZONE
    public static final float DEFAULT_SENSITIVITY = 1.0f;
    public static final float MAX_DEADZONE = 0.9f;
    /** Used instead of STICK_DEAD_ZONE by bindings once the tuned values already include a dead zone. */
    public static final float ACTIVE_THRESHOLD = 0.02f;

    public float leftDeadzone = DEFAULT_DEADZONE;
    public float leftSensitivity = DEFAULT_SENSITIVITY;
    public boolean leftSquareDeadzone = false;
    public boolean invertLeftX = false;
    public boolean invertLeftY = false;

    public float rightDeadzone = DEFAULT_DEADZONE;
    public float rightSensitivity = DEFAULT_SENSITIVITY;
    public boolean invertRightX = false;
    public boolean invertRightY = false;

    public StickTuning copy() {
        StickTuning t = new StickTuning();
        t.leftDeadzone = leftDeadzone;
        t.leftSensitivity = leftSensitivity;
        t.leftSquareDeadzone = leftSquareDeadzone;
        t.invertLeftX = invertLeftX;
        t.invertLeftY = invertLeftY;
        t.rightDeadzone = rightDeadzone;
        t.rightSensitivity = rightSensitivity;
        t.invertRightX = invertRightX;
        t.invertRightY = invertRightY;
        return t;
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.0005f;
    }

    /** True when nothing was changed, so the original code path is used untouched. */
    public boolean isDefault() {
        return near(leftDeadzone, DEFAULT_DEADZONE) && near(leftSensitivity, DEFAULT_SENSITIVITY)
                && !leftSquareDeadzone && !invertLeftX && !invertLeftY
                && near(rightDeadzone, DEFAULT_DEADZONE) && near(rightSensitivity, DEFAULT_SENSITIVITY)
                && !invertRightX && !invertRightY;
    }

    public void applyLeft(float x, float y, float[] out) {
        shape(x, y, leftDeadzone, leftSensitivity, leftSquareDeadzone, invertLeftX, invertLeftY, out);
    }

    public void applyRight(float x, float y, float[] out) {
        shape(x, y, rightDeadzone, rightSensitivity, false, invertRightX, invertRightY, out);
    }

    private static void shape(float x, float y, float deadzone, float sensitivity,
                              boolean square, boolean invertX, boolean invertY, float[] out) {
        if (invertX) x = -x;
        if (invertY) y = -y;
        float dz = clamp(deadzone, 0f, MAX_DEADZONE);
        float ox, oy;
        if (square) {
            ox = axis(x, dz);
            oy = axis(y, dz);
        } else {
            float mag = (float) Math.sqrt(x * x + y * y);
            if (mag <= dz || mag == 0f) {
                ox = 0f;
                oy = 0f;
            } else {
                float scaled = Math.min(1f, (mag - dz) / (1f - dz));
                ox = x / mag * scaled;
                oy = y / mag * scaled;
            }
        }
        float sens = clamp(sensitivity, 0f, 1f);
        out[0] = clamp(ox * sens, -1f, 1f);
        out[1] = clamp(oy * sens, -1f, 1f);
    }

    private static float axis(float v, float dz) {
        float a = Math.abs(v);
        if (a <= dz) return 0f;
        float scaled = Math.min(1f, (a - dz) / (1f - dz));
        return v < 0f ? -scaled : scaled;
    }

    private static float clamp(float v, float min, float max) {
        if (Float.isNaN(v)) return min;
        return Math.max(min, Math.min(max, v));
    }

    private void sanitize() {
        leftDeadzone = clamp(leftDeadzone, 0f, MAX_DEADZONE);
        rightDeadzone = clamp(rightDeadzone, 0f, MAX_DEADZONE);
        leftSensitivity = clamp(leftSensitivity, 0f, 1f);
        rightSensitivity = clamp(rightSensitivity, 0f, 1f);
    }

    public JSONObject toJSONObject() {
        try {
            JSONObject o = new JSONObject();
            o.put("leftDeadzone", leftDeadzone);
            o.put("leftSensitivity", leftSensitivity);
            o.put("leftSquareDeadzone", leftSquareDeadzone);
            o.put("invertLeftX", invertLeftX);
            o.put("invertLeftY", invertLeftY);
            o.put("rightDeadzone", rightDeadzone);
            o.put("rightSensitivity", rightSensitivity);
            o.put("invertRightX", invertRightX);
            o.put("invertRightY", invertRightY);
            return o;
        } catch (JSONException e) {
            return null;
        }
    }

    /** Reads the "stickTuning" object of a profile (the reader sits right before its '{'). */
    public static StickTuning read(JsonReader reader) throws IOException {
        StickTuning t = new StickTuning();
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            switch (name) {
                case "leftDeadzone": t.leftDeadzone = (float) reader.nextDouble(); break;
                case "leftSensitivity": t.leftSensitivity = (float) reader.nextDouble(); break;
                case "leftSquareDeadzone": t.leftSquareDeadzone = reader.nextBoolean(); break;
                case "invertLeftX": t.invertLeftX = reader.nextBoolean(); break;
                case "invertLeftY": t.invertLeftY = reader.nextBoolean(); break;
                case "rightDeadzone": t.rightDeadzone = (float) reader.nextDouble(); break;
                case "rightSensitivity": t.rightSensitivity = (float) reader.nextDouble(); break;
                case "invertRightX": t.invertRightX = reader.nextBoolean(); break;
                case "invertRightY": t.invertRightY = reader.nextBoolean(); break;
                default: reader.skipValue();
            }
        }
        reader.endObject();
        t.sanitize();
        return t;
    }
}
