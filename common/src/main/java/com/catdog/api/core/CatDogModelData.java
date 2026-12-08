package com.catdog.api.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class CatDogModelData {
    private static final Gson GSON = new GsonBuilder().create();
    private static final Map<ResourceLocation, CatDogModelData> CACHE = new HashMap<>();

    public String format_version;
    public String engine;
    public Meta meta = new Meta();
    public List<Bone> bones = new ArrayList<>();
    public List<Cube> root_cubes = new ArrayList<>();
    public List<Mesh> root_meshes = new ArrayList<>();
    public Map<String, Animation> animations = new HashMap<>();

    public static class Meta {
        public int texture_width = 64;
        public int texture_height = 64;
        public Map<String, DisplayTransform> display = new HashMap<>();
    }

    public static class DisplayTransform {
        public float[] rotation = {0, 0, 0};
        public float[] translation = {0, 0, 0};
        public float[] scale = {1, 1, 1};
    }

    public static class Bone {
        public String name;
        public float[] pivot = {0, 0, 0};
        public float[] rotation = {0, 0, 0};
        public List<Cube> cubes = new ArrayList<>();
        public List<Mesh> meshes = new ArrayList<>();
        public List<Bone> children = new ArrayList<>();

        public transient float[] animRot = {0, 0, 0};
        public transient float[] animPos = {0, 0, 0};
        public transient float[] animScale = {1, 1, 1};
    }

    public static class Cube {
        public String name;
        public float[] from = {0, 0, 0};
        public float[] to = {0, 0, 0};
        public float[] rotation = {0, 0, 0};
        public float[] origin = {0, 0, 0};
        public float inflate = 0f;
        public boolean box_uv = false;
        public int[] uv_offset = {0, 0};
        public Map<String, CubeFace> faces = new HashMap<>();
    }

    public static class CubeFace {
        public float[] uv = {0, 0, 16, 16};
        public int rotation = 0;
    }

    public static class Mesh {
        public String name;
        public float[] origin = {0, 0, 0};
        public float[] rotation = {0, 0, 0};
        public Map<String, float[]> vertices = new HashMap<>();
        public Map<String, MeshFace> faces = new HashMap<>();
    }

    public static class MeshFace {
        public List<String> vertices = new ArrayList<>();
        public Map<String, float[]> uv = new HashMap<>();
    }

    public static class Animation {
        public String loop = "once";
        public float length = 1.0f;
        public Map<String, Map<String, List<Keyframe>>> bones = new HashMap<>();
    }

    public static class Keyframe {
        public float time;
        public String interpolation = "linear";
        public List<Map<String, Object>> data_points = new ArrayList<>();

        public float[] getVector() {
            if (data_points == null || data_points.isEmpty()) return new float[]{0, 0, 0};
            Map<String, Object> pt = data_points.get(0);
            return new float[]{parseFloat(pt.get("x")), parseFloat(pt.get("y")), parseFloat(pt.get("z"))};
        }

        private float parseFloat(Object val) {
            if (val instanceof Number) return ((Number) val).floatValue();
            if (val instanceof String) {
                try { return Float.parseFloat((String) val); } catch (Exception ignored) {}
            }
            return 0f;
        }
    }

    public static CatDogModelData getOrLoad(ResourceLocation location) {
        if (CACHE.containsKey(location)) return CACHE.get(location);
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(location);
            if (res.isPresent()) {
                try (InputStreamReader reader = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
                    CatDogModelData data = GSON.fromJson(reader, CatDogModelData.class);
                    CACHE.put(location, data);
                    return data;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
