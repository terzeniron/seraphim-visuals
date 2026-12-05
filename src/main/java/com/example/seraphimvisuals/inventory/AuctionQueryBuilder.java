package com.example.seraphimvisuals.inventory;

import java.util.Locale;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class AuctionQueryBuilder {
    public record Result(String query, boolean isRenamed) {
        public static Result empty() { return new Result("", false); }
    }

    private AuctionQueryBuilder() {}

    public static Result build(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Result.empty();
        ItemSignature sig = ItemSignature.fromStack(stack);
        return build(stack, sig);
    }

    public static Result build(ItemStack stack, ItemSignature sig) {
        if (stack == null || stack.isEmpty()) return Result.empty();

        boolean isRenamed = isRenamed(stack);
        ItemSignature effectiveSig = sig != null && !sig.isEmpty() ? sig : ItemSignature.fromStack(stack);

        String query;
        if (effectiveSig.type() == ItemSignature.Type.POTION) {
            query = potionQuery(stack, effectiveSig);
        } else if (isCustomForQuery(stack, effectiveSig)) {
            query = customItemQuery(stack);
        } else {
            query = vanillaName(stack);
        }

        if (query == null) query = "";
        if (effectiveSig.type() == ItemSignature.Type.POTION) {
            query = stripPotionLevels(query);
        }
        query = normalizeQuery(query);
        if (query.isEmpty()) {
            // Last resort: never return empty for a non-empty custom item
            if (isCustomForQuery(stack, effectiveSig)) {
                String fallback = effectiveSig.type() == ItemSignature.Type.POTION
                    ? stripPotionLevels(vanillaName(stack))
                    : vanillaName(stack);
                query = normalizeQuery(fallback);
            }
        }
        return new Result(query, isRenamed);
    }

    static boolean isCustomForQuery(ItemStack stack, ItemSignature sig) {
        if (sig != null && sig.isCustom()) return true;
        if (sig != null && sig.type() == ItemSignature.Type.CUSTOM_ITEM) return true;
        // Defensive: detect custom indicators directly from stack
        if (hasNonEmptyLore(stack)) return true;
        if (hasPublicBukkitValues(stack)) return true;
        return ItemSignature.isEquipmentStack(stack) && ItemSignature.hasAboveMaxEnchantments(stack);
    }

    static String vanillaName(ItemStack stack) {
        ItemStack base = new ItemStack(stack.getItem());
        return base.getName().getString();
    }

    static String potionQuery(ItemStack stack, ItemSignature sig) {
        int effectCount = sig.potionEffects().size();
        boolean hasLore = hasNonEmptyLore(stack);
        if (effectCount == 1 && !hasLore) {
            ItemStack base = new ItemStack(stack.getItem());
            if (stack.contains(DataComponentTypes.POTION_CONTENTS)) {
                base.set(DataComponentTypes.POTION_CONTENTS, stack.get(DataComponentTypes.POTION_CONTENTS));
            }
            base.remove(DataComponentTypes.CUSTOM_NAME);
            String name = base.getName().getString();
            return name == null || name.isBlank() ? vanillaName(stack) : name;
        }
        return customItemQuery(stack);
    }

    static String customItemQuery(ItemStack stack) {
        Text nameText = stack.getName();
        String raw = nameText == null ? "" : nameText.getString();
        String cleaned = cleanDisplayName(raw);
        if (cleaned.isBlank()) {
            // Fallback to raw stripped name; avoid empty query for custom items
            String stripped = Formatting.strip(raw);
            cleaned = stripped == null ? "" : stripped.trim();
        }
        if (cleaned.isBlank()) {
            // Only if display name is truly unusable, fallback to vanilla
            return vanillaName(stack);
        }
        return cleaned;
    }

    static String cleanDisplayName(String raw) {
        String rawName = raw == null ? "" : raw;
        // Remove obfuscated segments before stripping formatting codes (§k... until next §)
        rawName = rawName.replaceAll("(?i)§k[^§]*", "");
        String s = Formatting.strip(rawName);
        if (s == null) s = rawName;
        s = s.replaceAll("(?i)§[0-9a-fk-orx]", "");
        s = s.replaceAll("(?i)#[0-9a-f]{6}", "");
        // Remove leading bracketed prefixes like [★] but only at start, carefully
        String prev;
        int guard = 0;
        do {
            prev = s;
            s = s.replaceFirst("^\\s*\\[[^\\]]{0,16}\\]\\s*", "");
            guard++;
        } while (!s.equals(prev) && guard < 4);
        // Remove common decorative edge symbols, but keep letters/digits/punctuation in middle
        s = s.replaceAll("^[\\s★✦✧◆◇•·●■□▪▫▶►◀◄➤➥»«—–\\-:!~`'\".|]+", "");
        s = s.replaceAll("[\\s★✦✧◆◇•·●■□▪▫▶►◀◄➤➥»«—–\\-:!~`'\".|]+$", "");
        s = s.replaceAll("\\s+", " ").trim();
        // Remove edge "words" made of 2+ identical chars (xxx, |||, iii, ххх, etc.)
        s = s.replaceAll("^(?:(.)\\1+\\s+)+", "").replaceAll("(?:\\s+(.)\\1+)+$", "").trim();
        // If cleaning removed everything, return stripped original without only-bracket removal damage
        if (s.isBlank()) {
            String stripped = Formatting.strip(rawName);
            if (stripped == null) stripped = rawName;
            s = stripped.replaceAll("^\\s*\\[[^\\]]{0,16}\\]\\s*", "").replaceAll("\\s+", " ").trim();
            s = s.replaceAll("^(?:(.)\\1+\\s+)+", "").replaceAll("(?:\\s+(.)\\1+)+$", "").trim();
        }
        return s;
    }

    static boolean hasNonEmptyLore(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return false;
        for (Text line : lore.lines()) {
            String normalized = ItemSignature.normalizeLoreLine(line == null ? "" : line.getString());
            if (!normalized.isEmpty() && !ItemSignature.isAuctionNoise(normalized)) {
                return true;
            }
        }
        return false;
    }

    static boolean hasPublicBukkitValues(ItemStack stack) {
        return !ItemSignature.extractPublicBukkitValueKeys(stack).isEmpty();
    }

    static boolean isRenamed(ItemStack stack) {
        Integer repairCost = stack.get(DataComponentTypes.REPAIR_COST);
        return repairCost != null && repairCost > 0;
    }

    static String normalizeQuery(String q) {
        if (q == null) return "";
        String s = ItemSignature.stripFormatting(q);
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }

    /**
     * Auction search does not accept potion levels. Vanilla and server-made potion
     * names include them as Roman numerals or plain digits, so drop those tokens.
     */
    public static String stripPotionLevels(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String s = ItemSignature.stripFormatting(raw).replace('\u00A0', ' ');
        StringBuilder out = new StringBuilder(s.length());
        for (String token : s.trim().split("\\s+")) {
            String bare = token.replaceAll("[^\\p{L}\\p{N}]", "").toLowerCase(Locale.ROOT);
            if (bare.isEmpty() || isPotionLevelToken(bare)) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(token);
        }
        return out.toString().replaceAll("\\s+", " ").trim();
    }

    private static boolean isPotionLevelToken(String bare) {
        return bare.matches("i|ii|iii|iv|v|vi|vii|viii|ix|x|xi|xii|xiii|xiv|xv")
            || bare.matches("\\d{1,2}")
            || bare.equals("lvl")
            || bare.equals("level")
            || bare.equals("ур")
            || bare.equals("уровень")
            || bare.equals("уровня")
            || bare.equals("уровнях")
            || bare.equals("уровне");
    }
}
