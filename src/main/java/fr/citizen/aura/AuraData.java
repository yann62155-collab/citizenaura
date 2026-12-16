package fr.citizen.aura;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Sauvegarde des auras dans le monde (data/citizenaura.dat) : survit aux redémarrages. */
public class AuraData extends SavedData {
    public record Entry(String name, int color, AuraStyle style, int secondaryColor,
                        float scale, float intensity, float speed) {
        public Entry(String name, int color, AuraStyle style) {
            this(name, color, style, 0xFFFFFF, 1.0f, 1.0f, 1.0f);
        }

        public Entry withSecondaryColor(int value) {
            return new Entry(name, color, style, value & 0xFFFFFF, scale, intensity, speed);
        }
        public Entry withScale(float value) {
            return new Entry(name, color, style, secondaryColor, clamp(value, 0.25f, 3.0f), intensity, speed);
        }
        public Entry withIntensity(float value) {
            return new Entry(name, color, style, secondaryColor, scale, clamp(value, 0.1f, 1.5f), speed);
        }
        public Entry withSpeed(float value) {
            return new Entry(name, color, style, secondaryColor, scale, intensity, clamp(value, 0.25f, 3.0f));
        }
        private static float clamp(float value, float min, float max) {
            if (!Float.isFinite(value)) throw new IllegalArgumentException("Aura setting must be finite");
            return Math.max(min, Math.min(max, value));
        }
    }

    private static final SavedData.Factory<AuraData> FACTORY =
            new SavedData.Factory<>(AuraData::new, AuraData::load, null);

    private final Map<UUID, Entry> auras = new HashMap<>();

    public static AuraData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, CitizenAura.MOD_ID);
    }

    public Map<UUID, Entry> all() { return auras; }

    public Entry get(UUID id) { return auras.get(id); }

    public void set(UUID id, Entry e) { auras.put(id, e); setDirty(); }

    public boolean remove(UUID id) {
        boolean had = auras.remove(id) != null;
        if (had) setDirty();
        return had;
    }

    public int clear() {
        int n = auras.size();
        auras.clear();
        setDirty();
        return n;
    }

    private static AuraData load(CompoundTag tag, HolderLookup.Provider registries) {
        AuraData data = new AuraData();
        ListTag list = tag.getList("auras", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            AuraStyle style = AuraStyle.parse(c.getString("style"));
            data.auras.put(c.getUUID("uuid"),
                    new Entry(c.getString("name"), c.getInt("color"), style == null ? AuraStyle.ORBITE : style,
                            c.contains("secondaryColor") ? c.getInt("secondaryColor") : 0xFFFFFF,
                            c.contains("scale") ? c.getFloat("scale") : 1.0f,
                            c.contains("intensity") ? c.getFloat("intensity") : 1.0f,
                            c.contains("speed") ? c.getFloat("speed") : 1.0f));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        auras.forEach((id, e) -> {
            CompoundTag c = new CompoundTag();
            c.putUUID("uuid", id);
            c.putString("name", e.name());
            c.putInt("color", e.color());
            c.putString("style", e.style().id());
            c.putInt("secondaryColor", e.secondaryColor());
            c.putFloat("scale", e.scale());
            c.putFloat("intensity", e.intensity());
            c.putFloat("speed", e.speed());
            list.add(c);
        });
        tag.put("auras", list);
        return tag;
    }
}
