package fr.respire365.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.util.Log;

public final class Haptics {
    private Haptics() {}
    public static Vibrator get(Context c) {
        if (Build.VERSION.SDK_INT >= 31) {
            VibratorManager vm = c.getSystemService(VibratorManager.class);
            return vm == null ? null : vm.getDefaultVibrator();
        }
        return (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
    }
    public static boolean supported(Context c) {
        Vibrator v = get(c);
        return v != null && v.hasVibrator();
    }
    public static boolean hasAmplitude(Context c) {
        Vibrator v = get(c);
        return v != null && v.hasVibrator() && v.hasAmplitudeControl();
    }
    public static final long[] TIMINGS = {55,55,55,55,55,55,55,55,55,55,55,55,55,55};
    public static final int[] RISE = {18,30,44,58,74,90,108,128,148,170,192,215,235,255};
    public static final int[] FALL = {255,235,215,192,170,148,128,108,90,74,58,44,30,18};
    public static final long[] FALLBACK_UP = {0,55,70,100,55,180,35,310};
    public static final long[] FALLBACK_DOWN = {0,310,35,180,55,100,70,55};
    public static boolean pulse(Context c, boolean rising) {
        Vibrator v = get(c);
        if (v == null || !v.hasVibrator()) return false;
        VibrationEffect effect = v.hasAmplitudeControl()
            ? VibrationEffect.createWaveform(TIMINGS, rising ? RISE : FALL, -1)
            : VibrationEffect.createWaveform(rising ? FALLBACK_UP : FALLBACK_DOWN, -1);
        return play(v, effect);
    }
    public static boolean end(Context c) {
        Vibrator v = get(c);
        return v != null && v.hasVibrator() && play(v, VibrationEffect.createWaveform(new long[]{0,110,110,110}, -1));
    }
    private static boolean play(Vibrator v, VibrationEffect effect) {
        try {
            // Le guide de respiration haptique s'accompagne d'une animation : usage média.
            // Android conserve le contrôle de ses propres réglages et politiques de vibration.
            if (Build.VERSION.SDK_INT >= 33) {
                v.vibrate(effect, new VibrationAttributes.Builder().setUsage(VibrationAttributes.USAGE_MEDIA).build());
            } else {
                v.vibrate(effect, new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            }
            return true;
        } catch (RuntimeException e) {
            Log.w("Respire365", "Vibration non disponible", e);
            return false;
        }
    }
    public static void cancel(Context c) {
        Vibrator v=get(c);
        if(v!=null) v.cancel();
    }
}
