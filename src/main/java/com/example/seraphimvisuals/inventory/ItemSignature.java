package com.example.seraphimvisuals.inventory;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public final class ItemSignature {
    public enum Type {
        POTION,
        CUSTOM_ITEM,
        VANILLA_ITEM
    }

    public record EffectEntry(String effectId, int amplifier) {
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("id", effectId);
            json.addProperty("amp", amplifier);
            return json;
        }

        public static EffectEntry fromJson(JsonObject json) {
            String id = json.has("id") ? json.get("id").getAsString() : "minecraft:unknown";
            int amp = json.has("amp") ? json.get("amp").getAsInt() : 0;
            return new EffectEntry(id, amp);
        }
    }

    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern HEX_COLOR = Pattern.compile("(?i)#[0-9a-f]{6}");
    private static final Pattern EDGE_DECOR = Pattern.compile("^[\\s\\[\\]\\(\\){}<>|*★✦✧◆◇•·●■□▪▫▶►◀◄➤➥»«—–\\-:!~`'\".]+|[\\s\\[\\]\\(\\){}<>|*★✦✧◆◇•·●■□▪▫▶►◀◄➤➥»«—–\\-:!~`'\".]+$");

    private static final Set<String> AH_LORE_NOISE = Set.of(
        "нажмите, чтобы купить",
        "нажмите чтобы купить",
        "цена:",
        "продавец:",
        "истекает:",
        "истекает через",
        "кликните, чтобы купить",
        "кликните чтобы купить",
        "лкм, чтобы купить",
        "пкм, чтобы купить"
    );

    private final Type type;
    private final String itemId;
    private final boolean isCustom;
    private final Set<EffectEntry> potionEffects;
    private final List<String> normalizedLore;
    private final Set<String> publicBukkitValueKeys;

    public ItemSignature(Type type, String itemId, Set<EffectEntry> potionEffects, List<String> normalizedLore, Set<String> publicBukkitValueKeys) {
        this(type, itemId, type == Type.CUSTOM_ITEM, potionEffects, normalizedLore, publicBukkitValueKeys);
    }

    public ItemSignature(Type type, String itemId, boolean isCustom, Set<EffectEntry> potionEffects, List<String> normalizedLore, Set<String> publicBukkitValueKeys) {
        this.type = type == null ? Type.VANILLA_ITEM : type;
        this.itemId = itemId == null ? "minecraft:air" : itemId;
        this.isCustom = isCustom;
        this.potionEffects = potionEffects == null ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(potionEffects));
        this.normalizedLore = normalizedLore == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(normalizedLore));
        this.publicBukkitValueKeys = publicBukkitValueKeys == null ? Set.of() : Collections.unmodifiableSet(new TreeSet<>(publicBukkitValueKeys));
    }

    public Type type() { return type; }
    public String itemId() { return itemId; }
    public String baseItemId() { return itemId; }
    public boolean isCustom() { return isCustom; }
    public Set<EffectEntry> potionEffects() { return potionEffects; }
    public List<String> normalizedLore() { return normalizedLore; }
    public Set<String> publicBukkitValueKeys() { return publicBukkitValueKeys; }

    public Item getBaseItem() {
        Identifier id = Identifier.tryParse(this.itemId);
        if (id == null) return null;
        Item item = Registries.ITEM.get(id);
        return item;
    }

    public boolean isEmpty() {
        return itemId == null || itemId.isBlank() || "minecraft:air".equals(itemId);
    }

    public static ItemSignature empty() {
        return new ItemSignature(Type.VANILLA_ITEM, "minecraft:air", false, Set.of(), List.of(), Set.of());
    }

    public static ItemSignature fromStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return empty();

        Identifier id = Registries.ITEM.getId(stack.getItem());
        String itemId = id.toString();
        Item item = stack.getItem();

        if (item instanceof PotionItem) {
            Set<EffectEntry> effects = extractPotionEffects(stack);
            return new ItemSignature(Type.POTION, itemId, false, effects, List.of(), Set.of());
        }

        if (isEquipment(item)) {
            boolean custom = hasNonEmptyLore(stack) || !extractPublicBukkitValueKeys(stack).isEmpty() || hasAboveMaxEnchantments(stack);
            return new ItemSignature(custom ? Type.CUSTOM_ITEM : Type.VANILLA_ITEM, itemId, custom, Set.of(), List.of(), Set.of());
        }

        List<String> lore = extractNormalizedLore(stack);
        Set<String> pbvKeys = extractPublicBukkitValueKeys(stack);
        if (!lore.isEmpty() || !pbvKeys.isEmpty()) {
            return new ItemSignature(Type.CUSTOM_ITEM, itemId, true, Set.of(), lore, pbvKeys);
        }

        return new ItemSignature(Type.VANILLA_ITEM, itemId, false, Set.of(), List.of(), Set.of());
    }

    public static boolean isEquipment(Item item) {
        if (item == null) return false;
        if (item instanceof TridentItem || item instanceof BowItem || item instanceof CrossbowItem) return true;
        ItemStack probe = item.getDefaultStack();
        if (probe.isEmpty()) return false;
        if (probe.isIn(ItemTags.SWORDS)) return true;
        var eq = probe.get(DataComponentTypes.EQUIPPABLE);
        if (eq != null) {
            EquipmentSlot slot = eq.slot();
            return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
        }
        return false;
    }

    public static boolean isEquipmentStack(ItemStack stack) {
        return stack != null && !stack.isEmpty() && isEquipment(stack.getItem());
    }

    static boolean hasAboveMaxEnchantments(ItemStack stack) {
        ItemEnchantmentsComponent ench = stack.get(DataComponentTypes.ENCHANTMENTS);
        if (ench != null && hasAboveMax(ench)) return true;
        ItemEnchantmentsComponent stored = stack.get(DataComponentTypes.STORED_ENCHANTMENTS);
        return stored != null && hasAboveMax(stored);
    }

    static boolean hasAboveMax(ItemEnchantmentsComponent component) {
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : component.getEnchantmentEntries()) {
            RegistryEntry<Enchantment> enchantment = entry.getKey();
            int level = entry.getIntValue();
            if (enchantment != null && enchantment.value() != null && level > enchantment.value().getMaxLevel()) {
                return true;
            }
        }
        return false;
    }

    static boolean hasNonEmptyLore(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return false;
        for (Text line : lore.lines()) {
            String normalized = normalizeLoreLine(line == null ? "" : line.getString());
            if (!normalized.isEmpty() && !isAuctionNoise(normalized)) {
                return true;
            }
        }
        return false;
    }

    static Set<EffectEntry> extractPotionEffects(ItemStack stack) {
        PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) return Set.of();
        Set<EffectEntry> out = new LinkedHashSet<>();
        List<EffectEntry> tmp = new ArrayList<>();
        for (StatusEffectInstance inst : contents.getEffects()) {
            Identifier effId = Registries.STATUS_EFFECT.getId(inst.getEffectType().value());
            String eff = effId == null ? "unknown" : effId.toString();
            tmp.add(new EffectEntry(eff, inst.getAmplifier()));
        }
        contents.potion().ifPresent(entry -> {
            for (StatusEffectInstance inst : entry.value().getEffects()) {
                Identifier effId = Registries.STATUS_EFFECT.getId(inst.getEffectType().value());
                String eff = effId == null ? "unknown" : effId.toString();
                tmp.add(new EffectEntry(eff, inst.getAmplifier()));
            }
        });
        tmp.sort((a, b) -> {
            int c = a.effectId().compareTo(b.effectId());
            return c != 0 ? c : Integer.compare(a.amplifier(), b.amplifier());
        });
        out.addAll(tmp);
        return out;
    }

    static List<String> extractNormalizedLore(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return List.of();
        List<String> out = new ArrayList<>();
        for (Text line : lore.lines()) {
            String raw = line == null ? "" : line.getString();
            String normalized = normalizeLoreLine(raw);
            if (normalized.isEmpty()) continue;
            if (isAuctionNoise(normalized)) continue;
            out.add(normalized);
        }
        return out;
    }

    static boolean isAuctionNoise(String normalized) {
        for (String noise : AH_LORE_NOISE) {
            if (normalized.startsWith(noise) || normalized.contains(noise)) return true;
        }
        return false;
    }

    static String normalizeLoreLine(String raw) {
        String s = stripFormatting(raw);
        if (s.isBlank()) return "";
        s = s.toLowerCase(Locale.ROOT);
        s = DIGITS.matcher(s).replaceAll("#");
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }

    static Set<String> extractPublicBukkitValueKeys(ItemStack stack) {
        NbtComponent custom = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (custom == null) return Set.of();
        NbtCompound nbt = custom.copyNbt();
        if (nbt == null || !nbt.contains("PublicBukkitValues")) return Set.of();
        NbtCompound pbv = nbt.getCompound("PublicBukkitValues").orElse(null);
        if (pbv == null || pbv.isEmpty()) return Set.of();
        Set<String> keys = new TreeSet<>();
        for (String key : pbv.getKeys()) {
            keys.add(key);
        }
        return keys;
    }

    public static String stripFormatting(String raw) {
        if (raw == null) return "";
        String s = Formatting.strip(raw);
        if (s == null) s = raw;
        s = s.replaceAll("(?i)§[0-9a-fk-or]", "");
        return s;
    }

    public static String cleanDisplayNameForQuery(String raw) {
        String s = stripFormatting(raw);
        s = HEX_COLOR.matcher(s).replaceAll(" ");
        String prev;
        int guard = 0;
        do {
            prev = s;
            s = EDGE_DECOR.matcher(s).replaceAll("").trim();
            guard++;
        } while (!s.equals(prev) && guard < 8);
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", type.name());
        json.addProperty("item", itemId);
        json.addProperty("baseItemId", itemId);
        json.addProperty("isCustom", isCustom);
        if (type == Type.POTION && !potionEffects.isEmpty()) {
            JsonArray arr = new JsonArray();
            for (EffectEntry e : potionEffects) arr.add(e.toJson());
            json.add("effects", arr);
        }
        if (type == Type.CUSTOM_ITEM && !isEquipment(getBaseItem())) {
            if (!normalizedLore.isEmpty()) {
                JsonArray arr = new JsonArray();
                for (String l : normalizedLore) arr.add(l);
                json.add("lore", arr);
            }
            if (!publicBukkitValueKeys.isEmpty()) {
                JsonArray arr = new JsonArray();
                for (String k : publicBukkitValueKeys) arr.add(k);
                json.add("pbv", arr);
            }
        }
        return json;
    }

    public static ItemSignature fromJson(JsonObject json) {
        if (json == null) return empty();
        Type type = Type.VANILLA_ITEM;
        try {
            if (json.has("type")) type = Type.valueOf(json.get("type").getAsString());
        } catch (Exception ignored) {}
        String itemId = json.has("baseItemId") ? json.get("baseItemId").getAsString() : (json.has("item") ? json.get("item").getAsString() : "minecraft:air");
        boolean isCustom = json.has("isCustom") ? json.get("isCustom").getAsBoolean() : type == Type.CUSTOM_ITEM;

        Set<EffectEntry> effects = new LinkedHashSet<>();
        if (json.has("effects") && json.get("effects").isJsonArray()) {
            List<EffectEntry> tmp = new ArrayList<>();
            for (JsonElement el : json.getAsJsonArray("effects")) {
                if (el.isJsonObject()) tmp.add(EffectEntry.fromJson(el.getAsJsonObject()));
            }
            tmp.sort((a, b) -> {
                int c = a.effectId().compareTo(b.effectId());
                return c != 0 ? c : Integer.compare(a.amplifier(), b.amplifier());
            });
            effects.addAll(tmp);
        }

        List<String> lore = new ArrayList<>();
        if (json.has("lore") && json.get("lore").isJsonArray()) {
            for (JsonElement el : json.getAsJsonArray("lore")) {
                if (el.isJsonPrimitive()) lore.add(el.getAsString());
            }
        }
        Set<String> pbv = new TreeSet<>();
        if (json.has("pbv") && json.get("pbv").isJsonArray()) {
            for (JsonElement el : json.getAsJsonArray("pbv")) {
                if (el.isJsonPrimitive()) pbv.add(el.getAsString());
            }
        }

        Item baseItem = null;
        Identifier parsed = Identifier.tryParse(itemId);
        if (parsed != null) baseItem = Registries.ITEM.get(parsed);
        if (baseItem != null && isEquipment(baseItem)) {
            // Equipment: ignore lore/pbv content differences, only baseItem + isCustom matter
            lore.clear();
            pbv.clear();
        }

        return new ItemSignature(type, itemId, isCustom, effects, lore, pbv);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemSignature that)) return false;
        if (type != that.type) return false;
        if (!Objects.equals(itemId, that.itemId)) return false;
        if (type == Type.POTION) {
            return Objects.equals(potionEffects, that.potionEffects);
        }
        Item base = getBaseItem();
        if (base != null && isEquipment(base)) {
            return isCustom == that.isCustom;
        }
        if (type == Type.VANILLA_ITEM) {
            return true;
        }
        // CUSTOM_ITEM non-equipment
        return Objects.equals(normalizedLore, that.normalizedLore)
            && Objects.equals(publicBukkitValueKeys, that.publicBukkitValueKeys);
    }

    @Override
    public int hashCode() {
        if (type == Type.POTION) {
            return Objects.hash(type, itemId, potionEffects);
        }
        Item base = getBaseItem();
        if (base != null && isEquipment(base)) {
            return Objects.hash(type, itemId, isCustom);
        }
        if (type == Type.VANILLA_ITEM) {
            return Objects.hash(type, itemId);
        }
        return Objects.hash(type, itemId, normalizedLore, publicBukkitValueKeys);
    }

    @Override
    public String toString() {
        return "ItemSignature{" + type + "," + itemId + ",custom=" + isCustom + ",effects=" + potionEffects + ",lore=" + normalizedLore.size() + ",pbv=" + publicBukkitValueKeys.size() + "}";
    }
}
