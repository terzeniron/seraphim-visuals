package com.example.seraphimvisuals.inventory;

import com.google.gson.JsonObject;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class InventoryPresetManager$SavedStack {
    String itemId;
    int count;
    String customName;
    String stackData;
    ItemSignature signature;
    String ahSearchQuery;
    boolean isRenamed;
    transient ItemStack cachedStack;

    public InventoryPresetManager$SavedStack(String itemId, int count) {
        this(itemId, count, "", "", null, "", false);
    }

    public InventoryPresetManager$SavedStack(String itemId, int count, String customName) {
        this(itemId, count, customName, "", null, "", false);
    }

    public InventoryPresetManager$SavedStack(String itemId, int count, String customName, String stackData, ItemSignature signature, String ahSearchQuery, boolean isRenamed) {
        this.itemId = itemId == null ? "minecraft:air" : itemId;
        this.count = count;
        this.customName = customName == null ? "" : customName;
        this.stackData = stackData == null ? "" : stackData;
        this.signature = signature;
        this.ahSearchQuery = ahSearchQuery == null ? "" : ahSearchQuery;
        this.isRenamed = isRenamed;
    }

    public String itemId() {
        return this.itemId;
    }

    public int count() {
        return this.count;
    }

    public String customName() {
        return this.customName == null ? "" : this.customName;
    }

    public String stackData() {
        return this.stackData == null ? "" : this.stackData;
    }

    public ItemSignature signature() {
        if (this.signature == null) {
            this.signature = buildFallbackSignature();
        }
        return this.signature;
    }

    public String ahSearchQuery() {
        return this.ahSearchQuery == null ? "" : this.ahSearchQuery;
    }

    public boolean isRenamed() {
        return this.isRenamed;
    }

    public void setAhSearchQuery(String query) {
        this.ahSearchQuery = query == null ? "" : query;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryPresetManager$SavedStack other)) {
            return false;
        }
        return this.count == other.count
            && this.isRenamed == other.isRenamed
            && Objects.equals(this.itemId, other.itemId)
            && Objects.equals(this.customName(), other.customName())
            && Objects.equals(this.stackData(), other.stackData())
            && Objects.equals(this.signature(), other.signature())
            && Objects.equals(this.ahSearchQuery(), other.ahSearchQuery());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.itemId, this.count, this.customName(), this.stackData(), this.signature(), this.ahSearchQuery(), this.isRenamed);
    }

    @Override
    public String toString() {
        return "InventoryPresetManager$SavedStack[itemId=" + this.itemId + ", count=" + this.count + ", signature=" + this.signature() + ", ah=" + this.ahSearchQuery() + "]";
    }

    public static InventoryPresetManager$SavedStack empty() {
        return new InventoryPresetManager$SavedStack("minecraft:air", 0);
    }

    public static InventoryPresetManager$SavedStack from(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return empty();
        }
        Identifier id = Registries.ITEM.getId(stack.getItem());
        String name = "";
        if (stack.contains(DataComponentTypes.CUSTOM_NAME)) {
            Text custom = stack.get(DataComponentTypes.CUSTOM_NAME);
            if (custom != null) {
                name = custom.getString();
            }
        }
        ItemSignature signature = ItemSignature.fromStack(stack);
        AuctionQueryBuilder.Result queryResult = AuctionQueryBuilder.build(stack, signature);
        String data = encodeStackData(stack);
        return new InventoryPresetManager$SavedStack(id.toString(), stack.getCount(), name, data, signature, queryResult.query(), queryResult.isRenamed());
    }

    public static InventoryPresetManager$SavedStack fromJson(JsonObject json) {
        String item = json.has("item") ? json.get("item").getAsString() : "minecraft:air";
        int count = json.has("count") ? json.get("count").getAsInt() : 0;
        String name = json.has("name") ? json.get("name").getAsString() : "";
        String data = json.has("data") ? json.get("data").getAsString() : "";
        String ahQuery = json.has("ahSearchQuery") ? json.get("ahSearchQuery").getAsString() : (json.has("ahQuery") ? json.get("ahQuery").getAsString() : "");
        boolean isRenamed = json.has("isRenamed") && json.get("isRenamed").getAsBoolean();

        ItemSignature signature = null;
        if (json.has("signature") && json.get("signature").isJsonObject()) {
            signature = ItemSignature.fromJson(json.getAsJsonObject("signature"));
        }

        InventoryPresetManager$SavedStack stack = new InventoryPresetManager$SavedStack(item, count, name, data, signature, ahQuery, isRenamed);
        if (stack.signature == null) {
            stack.signature = stack.buildFallbackSignature();
        }
        // Backward compat: if ahSearchQuery missing, compute from reconstructed stack/signature
        if ((ahQuery == null || ahQuery.isBlank()) && !stack.isEmpty()) {
            AuctionQueryBuilder.Result r = AuctionQueryBuilder.build(stack.toItemStack(), stack.signature());
            stack.ahSearchQuery = r.query();
            if (!json.has("isRenamed")) stack.isRenamed = r.isRenamed();
        }
        return stack;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("item", this.itemId);
        json.addProperty("count", this.count);
        if (this.customName != null && !this.customName.isBlank()) {
            json.addProperty("name", this.customName);
        }
        if (this.stackData != null && !this.stackData.isBlank()) {
            json.addProperty("data", this.stackData);
        }
        ItemSignature sig = this.signature();
        if (sig != null && !sig.isEmpty()) {
            json.add("signature", sig.toJson());
        }
        if (this.ahSearchQuery != null && !this.ahSearchQuery.isBlank()) {
            json.addProperty("ahSearchQuery", this.ahSearchQuery);
        }
        if (this.isRenamed) {
            json.addProperty("isRenamed", true);
        }
        return json;
    }

    public boolean isEmpty() {
        return this.count <= 0 || "minecraft:air".equals(this.itemId);
    }

    public ItemStack toItemStack() {
        if (this.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (this.cachedStack == null) {
            this.cachedStack = buildItemStack();
        }
        if (this.cachedStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = this.cachedStack.copy();
        copy.setCount(Math.max(1, this.count));
        return copy;
    }

    private ItemStack buildItemStack() {
        ItemStack decoded = decodeStackData(this.stackData, Math.max(1, this.count));
        if (!decoded.isEmpty()) {
            decoded.setCount(1);
            return decoded;
        }

        Identifier id = Identifier.tryParse(this.itemId);
        if (id == null) {
            return ItemStack.EMPTY;
        }

        Item item = Registries.ITEM.get(id);
        if (item == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(item, 1);
        if (this.customName != null && !this.customName.isBlank()) {
            stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(this.customName));
        }
        return stack;
    }

    public String identityKey() {
        ItemSignature sig = this.signature();
        if (sig != null && !sig.isEmpty()) {
            return sig.type().name() + "\u0000" + sig.itemId() + "\u0000" + sig.potionEffects() + "\u0000" + sig.normalizedLore() + "\u0000" + sig.publicBukkitValueKeys();
        }
        // legacy fallback
        String name = this.customName() == null ? "" : this.customName();
        return "LEGACY\u0000" + this.itemId + "\u0000" + name;
    }

    public boolean sameIdentity(InventoryPresetManager$SavedStack other) {
        if (other == null || other.isEmpty() || this.isEmpty()) return false;
        return ItemMatcher.matches(this.signature(), other.signature());
    }

    ItemSignature buildFallbackSignature() {
        if (this.isEmpty()) return ItemSignature.empty();
        ItemStack stack = decodeStackData(this.stackData, Math.max(1, this.count));
        if (!stack.isEmpty()) {
            return ItemSignature.fromStack(stack);
        }
        // Legacy JSON without data/signature: build minimal signature from item id.
        Identifier id = Identifier.tryParse(this.itemId);
        if (id == null) return ItemSignature.empty();
        Item item = Registries.ITEM.get(id);
        if (item == null) return ItemSignature.empty();
        ItemStack plain = new ItemStack(item);
        // if we have custom name, apply it so custom-name-only items may be treated as custom? 
        // No - spec says ignore display.Name for matching. Legacy presets only had itemId+customName; best effort: VANILLA by item.
        return ItemSignature.fromStack(plain);
    }

    static String encodeStackData(ItemStack stack) {
        RegistryWrapper.WrapperLookup registries = registries();
        if (registries == null) return "";
        try {
            RegistryOps<NbtElement> ops = registries.getOps(NbtOps.INSTANCE);
            NbtElement encoded = ItemStack.CODEC.encodeStart(ops, stack).result().orElse(null);
            return encoded == null ? "" : encoded.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    static ItemStack decodeStackData(String data, int count) {
        if (data == null || data.isBlank()) return ItemStack.EMPTY;
        RegistryWrapper.WrapperLookup registries = registries();
        if (registries == null) return ItemStack.EMPTY;
        try {
            NbtElement nbt = StringNbtReader.readCompound(data);
            RegistryOps<NbtElement> ops = registries.getOps(NbtOps.INSTANCE);
            ItemStack stack = ItemStack.CODEC.parse(ops, nbt).result().orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                stack.setCount(Math.max(1, count));
            }
            return stack;
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    static RegistryWrapper.WrapperLookup registries() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return null;
        if (client.world != null) return client.world.getRegistryManager();
        if (client.getNetworkHandler() != null) return client.getNetworkHandler().getRegistryManager();
        return null;
    }
}
