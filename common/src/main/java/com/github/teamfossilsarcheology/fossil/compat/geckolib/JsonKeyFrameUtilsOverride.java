package com.github.teamfossilsarcheology.fossil.compat.geckolib;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import software.bernie.geckolib3.core.easing.EasingType;
import software.bernie.geckolib3.core.keyframe.KeyFrame;
import software.bernie.geckolib3.core.molang.MolangParser;
import software.bernie.geckolib3.util.json.JsonKeyFrameUtils;
import software.bernie.shadowed.eliotlash.mclib.math.IValue;

import java.math.BigDecimal;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adds support for Bedrock {@code "lerp_mode": "catmullrom"} keyframes from GeckoLib 4
 * <p>
 * Each {@code catmullrom} keyframe gets mapped to a {@link EasingType#CUSTOM} easing and the two neighboring values are stored as {@link KeyFrame#easingArgs}.
 * During runtime these get used in {@link AnimationControllerOverride} for a custom spline
 * <p>
 * This of course prevents any of the actual custom easing type, but we don't use it for F&A
 */
public class JsonKeyFrameUtilsOverride {

    /**
     * Runs at the beginning of {@link JsonKeyFrameUtils#convertJson(List, boolean, MolangParser)} to modify each keyframe so that GeckoLib 3 can parse it
     * <p>
     * Each {@code catmullrom} keyframe gets mapped to a {@link EasingType#CUSTOM} easing and the two neighboring values are stored as {@link KeyFrame#easingArgs}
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
                newKeyFrame.add("easing", new JsonPrimitive("CUSTOM"));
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
     * Stores the spline neighbors of every {@link EasingType#CUSTOM} keyframe in {@link KeyFrame#easingArgs}.
     * <p>
     * Additionally if there is only one keyframe it gets reset to linear
     *
     * @param frames modified in place
     */
    public static void addSplineArgs(List<KeyFrame<IValue>> frames) {
        if (frames.size() == 1) {
            KeyFrame<IValue> frame = frames.get(0);

            if (frame.easingType != EasingType.Linear) {
                frames.set(0, new KeyFrame<>(frame.getLength(), frame.getStartValue(), frame.getEndValue()));
            }
            return;
        }

        for (int i = 0; i < frames.size(); i++) {
            KeyFrame<IValue> frame = frames.get(i);
            if (frame.easingType == EasingType.CUSTOM) {
                IValue p0 = i == 0 ? frame.getStartValue() : frames.get(i - 1).getEndValue();
                IValue p3 = i + 1 >= frames.size() ? frame.getEndValue() : frames.get(i + 1).getEndValue();
                KeyFrame<IValue> newKeyFrame = new KeyFrame<>(frame.getLength(), frame.getStartValue(), frame.getEndValue(),
                        frame.easingType, ObjectArrayList.of(p0.get(), p3.get()));
                frames.set(i, newKeyFrame);
            }
        }
    }
}
