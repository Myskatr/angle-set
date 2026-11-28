package com.myskat;

/**
 * Одна сохранённая запись угла наведения.
 */
public class AngleRecord {
    /** Значение aimDurationMs, означающее «использовать глобальную настройку». */
    public static final int USE_GLOBAL_DURATION = -1;

    private String name;
    private float pitch;
    private float yaw;
    /** Индивидуальная длительность наводки в мс, либо USE_GLOBAL_DURATION. */
    private int aimDurationMs = USE_GLOBAL_DURATION;

    public AngleRecord() {
    }

    public AngleRecord(String name, float pitch, float yaw) {
        this.name = name;
        this.pitch = pitch;
        this.yaw = yaw;
    }

    public String getName() {
        return name == null ? "" : name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public int getAimDurationMs() {
        return aimDurationMs;
    }

    public void setAimDurationMs(int aimDurationMs) {
        this.aimDurationMs = aimDurationMs;
    }

    /** Использует ли запись индивидуальную длительность. */
    public boolean hasCustomDuration() {
        return aimDurationMs > 0;
    }

    /** Итоговая длительность наводки: индивидуальная или глобальная. */
    public int resolveAimDurationMs() {
        return hasCustomDuration() ? aimDurationMs : ModSettings.get().aimDurationMs;
    }

    public AngleRecord copy() {
        AngleRecord copy = new AngleRecord(name, pitch, yaw);
        copy.aimDurationMs = aimDurationMs;
        return copy;
    }
}
