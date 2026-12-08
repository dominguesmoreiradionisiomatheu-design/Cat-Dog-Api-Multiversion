package com.catdog.api.object;

import com.catdog.api.anim.CatDogAnimationController;
import net.minecraft.resources.ResourceLocation;

public interface ICatDogAnimatable {
    ResourceLocation getModelLocation();
    ResourceLocation getTextureLocation();
    CatDogAnimationController getAnimationController();
}
