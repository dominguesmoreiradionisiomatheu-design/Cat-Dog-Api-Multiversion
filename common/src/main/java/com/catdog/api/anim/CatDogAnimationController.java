package com.catdog.api.anim;

import com.catdog.api.core.CatDogModelData;
import net.minecraft.util.Mth;
import java.util.List;
import java.util.Map;

public class CatDogAnimationController {
    private String currentAnimation = null;
    private float startTick = -1;

    public void play(String animationName) {
        if (animationName != null && !animationName.equals(this.currentAnimation)) {
            this.currentAnimation = animationName;
            this.startTick = -1;
        }
    }

    public void applyAnimations(CatDogModelData model, float ageInTicks) {
        for (CatDogModelData.Bone bone : model.bones) {
            resetBone(bone);
        }

        if (currentAnimation == null || !model.animations.containsKey(currentAnimation)) return;

        if (startTick < 0) startTick = ageInTicks;
        CatDogModelData.Animation anim = model.animations.get(currentAnimation);

        float elapsedSeconds = (ageInTicks - startTick) / 20.0f;

        if ("loop".equals(anim.loop) && anim.length > 0) {
            elapsedSeconds = elapsedSeconds % anim.length;
        } else if (elapsedSeconds > anim.length) {
            elapsedSeconds = anim.length;
        }

        for (CatDogModelData.Bone bone : model.bones) {
            animateBoneHierarchy(bone, anim, elapsedSeconds);
        }
    }

    private void resetBone(CatDogModelData.Bone bone) {
        bone.animRot = new float[]{0, 0, 0};
        bone.animPos = new float[]{0, 0, 0};
        bone.animScale = new float[]{1, 1, 1};
        for (CatDogModelData.Bone child : bone.children) resetBone(child);
    }

    private void animateBoneHierarchy(CatDogModelData.Bone bone, CatDogModelData.Animation anim, float time) {
        Map<String, List<CatDogModelData.Keyframe>> channels = anim.bones.get(bone.name);
        if (channels != null) {
            if (channels.containsKey("rotation")) bone.animRot = interpolate(channels.get("rotation"), time, new float[]{0, 0, 0});
            if (channels.containsKey("position")) bone.animPos = interpolate(channels.get("position"), time, new float[]{0, 0, 0});
            if (channels.containsKey("scale")) bone.animScale = interpolate(channels.get("scale"), time, new float[]{1, 1, 1});
        }
        for (CatDogModelData.Bone child : bone.children) {
            animateBoneHierarchy(child, anim, time);
        }
    }

    private float[] interpolate(List<CatDogModelData.Keyframe> keyframes, float time, float[] defaultVal) {
        if (keyframes == null || keyframes.isEmpty()) return defaultVal;
        if (keyframes.size() == 1 || time <= keyframes.get(0).time) return keyframes.get(0).getVector();

        for (int i = 0; i < keyframes.size() - 1; i++) {
            CatDogModelData.Keyframe k1 = keyframes.get(i);
            CatDogModelData.Keyframe k2 = keyframes.get(i + 1);
            if (time >= k1.time && time <= k2.time) {
                float delta = (k2.time - k1.time) == 0 ? 0 : (time - k1.time) / (k2.time - k1.time);
                float[] v1 = k1.getVector();
                float[] v2 = k2.getVector();
                return new float[]{
                    Mth.lerp(delta, v1[0], v2[0]),
                    Mth.lerp(delta, v1[1], v2[1]),
                    Mth.lerp(delta, v1[2], v2[2])
                };
            }
        }
        return keyframes.get(keyframes.size() - 1).getVector();
    }
}
