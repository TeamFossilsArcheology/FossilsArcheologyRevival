package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import software.bernie.geckolib.core.animation.EasingType;
import software.bernie.geckolib.core.keyframe.Keyframe;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.math.BigDecimal;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adds support for Bedrock {@code "lerp_mode": "catmullrom"} keyframes from GeckoLib 4
 * <p>
 * Each {@code catmullrom} keyframe gets mapped to a {@link EasingType#CATMULLROM} easing and turned into a {@link CatmullRomKeyFrame} that stores the two neighboring values.
 * During runtime these get calculated in {@link CatmullRomAnimationPoint} and used in {@link AnimationProcessorOverride} for a custom spline
 * <p>
 * GeckoLib's own catmullrom easing does not use the neighboring values, so it gets replaced for F&A
 */
public class JsonKeyFrameUtilsOverride {

    /**
     * Runs at the beginning of {@code BakedAnimationsAdapter#getTripletObj} to modify each keyframe so that GeckoLib 4 can parse it
     * <p>
     * Each {@code catmullrom} keyframe gets mapped to a {@link EasingType#CATMULLROM} easing and turned into a {@link CatmullRomKeyFrame} that stores the two neighboring values
     *
     * @return the converted entries with all non catmullrom keyframes being unchanged
     */
    public static List<Map.Entry<String, JsonElement>> convertCatmullRomToCustomEasing(List<Map.Entry<String, JsonElement>> input) {
        List<Map.Entry<Double, JsonElement>> frames = new ArrayList<>();

        for (Map.Entry<String, JsonElement> entry : input) {
            double timestamp;
            try {
                timestamp = Double.parseDouble(entry.getKey());
            } catch (NumberFormatException ex) {
                return input;
            }

            JsonElement value = entry.getValue();
            if (!value.isJsonObject()) {
                frames.add(new AbstractMap.SimpleEntry<>(timestamp, value));
                continue;
            }

            JsonObject keyFrame = value.getAsJsonObject();
            boolean catmull = keyFrame.has("lerp_mode")
                    && keyFrame.get("lerp_mode").getAsString().equals("catmullrom");
            if (!catmull) {
                frames.add(new AbstractMap.SimpleEntry<>(timestamp, value));
                continue;
            }

            JsonElement values = keyFrame.has("post") ? keyFrame.get("post") : keyFrame.get("vector");
            JsonArray postVector = values == null ? null : getKeyFrameVector(values);

            if (keyFrame.has("pre") && timestamp != 0) {
                JsonArray preVector = getKeyFrameVector(keyFrame.get("pre"));
                if (!preVector.equals(postVector)) {
                    double previousTimestamp = Math.round((timestamp - 0.001d) * 1e6) / 1e6;
                    frames.add(new AbstractMap.SimpleEntry<>(previousTimestamp, preVector));
                }
            }
            if (postVector != null) {
                JsonObject newKeyFrame = new JsonObject();
                newKeyFrame.add("vector", postVector);
                newKeyFrame.add("easing", new JsonPrimitive("catmullrom"));
                frames.add(new AbstractMap.SimpleEntry<>(timestamp, newKeyFrame));
            }
        }

        frames.sort(Map.Entry.comparingByKey());

        List<Map.Entry<String, JsonElement>> out = new ArrayList<>(frames.size());
        for (Map.Entry<Double, JsonElement> entry : frames) {
            out.add(new AbstractMap.SimpleEntry<>(BigDecimal.valueOf(entry.getKey()).stripTrailingZeros().toPlainString(), entry.getValue()));
        }
        return out;
    }

    private static JsonArray getKeyFrameVector(JsonElement element) {
        return element.isJsonArray() ? element.getAsJsonArray() : element.getAsJsonObject().get("vector").getAsJsonArray();
    }

    /**
     * Stores the spline neighbors of every {@link EasingType#CATMULLROM} keyframe in {@link Keyframe#easingArgs}.
     * <p>
     * Additionally if there is only one keyframe it gets reset to linear
     *
     * @param frames modified in place
     */
    public static void addSplineArgs(List<Keyframe<IValue>> frames) {
        if (frames.size() == 1) {
            Keyframe<IValue> frame = frames.get(0);

            if (frame.easingType() != EasingType.LINEAR) {
                frames.set(0, new Keyframe<>(frame.length(), frame.startValue(), frame.endValue()));
            }
            return;
        }

        for (int i = 0; i < frames.size(); i++) {
            Keyframe<IValue> frame = frames.get(i);
            if (frame.easingType() == EasingType.CATMULLROM) {
                IValue p0 = i < 2 ? frame.startValue() : frames.get(i - 2).endValue();
                IValue p3 = i + 1 >= frames.size() ? frame.endValue() : frames.get(i + 1).endValue();
                frames.set(i, CatmullRomKeyFrame.create(frame.length(), frame.startValue(), frame.endValue(), p0, p3));
            }
        }
    }
}
