package com.example.seraphimvisuals.util.language;

import com.example.seraphimvisuals.module.Category;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;

public final class LanguageManager {
    private static boolean english = false;
    private static final Map<String, String> RU_TO_EN = new HashMap<>();
    private static final Map<String, String> EFFECT_KEY_EN = new HashMap<>();
    private static final Map<String, String> HUD_ITEM_PATH_EN = new HashMap<>();

    private static void putEffectEn(String idPath, String english) {
        EFFECT_KEY_EN.put("effect.minecraft." + idPath, english);
    }

    private static void putHudItemEn(String idPath, String english) {
        HUD_ITEM_PATH_EN.put(idPath, english);
    }

    private LanguageManager() {
    }

    public static String translateModuleDescription(String description) {
        return english && description != null && !description.isEmpty() ? RU_TO_EN.getOrDefault(description, description) : description;
    }

    public static boolean isEnglish() {
        return english;
    }

    public static void toggle() {
        english = !english;
    }

    public static String translateCategoryName(Category category) {
        if (!english) {
            return category.getName();
        } else if (category == Category.CONFIGS) {
            return "Configs";
        } else if (category == Category.MARKS) {
            return "Markers";
        } else if (category == Category.PLAYER) {
            return "Player";
        } else if (category == Category.VISUALS) {
            return "Visuals";
        } else if (category == Category.MISC) {
            return "Misc";
        } else if (category == Category.INTERFACE) {
            return "Interface";
        } else if (category == Category.UTILITY) {
            return "Utility";
        } else if (category == Category.SERVER_EVENTS) {
            return "Events/Mines";
        } else if (category == Category.MINES) {
            return "Mines";
        } else if (category == Category.THEMES) {
            return "Themes";
        } else if (category == Category.EVENTS) {
            return "IRC chat";
        } else if (category == Category.MESSENGER) {
            return "Messenger";
        } else {
            return category == Category.COSMETICS ? "Cosmetics" : category.getName();
        }
    }

    public static String translateForCategory(Category category, String text) {
        if (text != null && !text.isEmpty()) {
            String source = repairIrcMojibake(text);
            if (!english) {
                return source;
            }

            if (category == Category.VISUALS && "Р В Р В°Р В·Р СР ВµРЎР‚".equals(text)) {
                return "Scale";
            }

            if (category == Category.VISUALS && "Р Р°Р·РјРµСЂ".equals(source)) {
                return "Scale";
            }

            String translated = RU_TO_EN.get(source);
            if (translated != null) {
                return translated;
            }

            String trimmed = source.trim();
            String trimmedTranslated;
            if (!trimmed.equals(source) && (trimmedTranslated = RU_TO_EN.get(trimmed)) != null) {
                int leading = 0;

                while (leading < source.length() && Character.isWhitespace(source.charAt(leading))) {
                    leading++;
                }

                int trailing = 0;

                while (trailing < source.length() - leading && Character.isWhitespace(source.charAt(source.length() - 1 - trailing))) {
                    trailing++;
                }

                String prefix = leading > 0 ? source.substring(0, leading) : "";
                String suffix = trailing > 0 ? source.substring(source.length() - trailing) : "";
                return prefix + trimmedTranslated + suffix;
            } else {
                return source;
            }
        } else {
            return text;
        }
    }

    public static String translateIrcUiText(String text) {
        if (text != null && !text.isEmpty()) {
            String source = repairIrcMojibake(text);
            if (!english) {
                return source;
            }

            String translated = RU_TO_EN.getOrDefault(source, source);
            translated = translated.replace("в†ђ РќР°Р·Р°Рґ", "в†ђ " + RU_TO_EN.getOrDefault("РќР°Р·Р°Рґ", "Back"));
            translated = translated.replace(" (Р’Р°С€ РґСЂСѓРі)", " (" + RU_TO_EN.getOrDefault("Р’Р°С€ РґСЂСѓРі", "Your friend") + ")");
            translated = translated.replace("РЎС‚Р°С‚СѓСЃ: ", RU_TO_EN.getOrDefault("РЎС‚Р°С‚СѓСЃ", "Status") + ": ");
            translated = translated.replace("Р”СЂСѓР·РµР№: ", RU_TO_EN.getOrDefault("Р”СЂСѓР·РµР№:", "Friends:") + " ");
            translated = translated.replace("Р“СЂСѓРїРї: ", RU_TO_EN.getOrDefault("Р“СЂСѓРїРї:", "Groups:") + " ");
            translated = translated.replace("Р—Р°СЏРІРѕРє: ", RU_TO_EN.getOrDefault("Р—Р°СЏРІРѕРє:", "Requests:") + " ");
            translated = translated.replace("Р‘Р»РѕРєРёСЂРѕРІРєРё (", RU_TO_EN.getOrDefault("Р‘Р»РѕРєРёСЂРѕРІРєРё", "Blocked users") + " (");
            translated = translated.replace("Р›РЎ: ", RU_TO_EN.getOrDefault("Р›РЎ:", "DM:") + " ");
            translated = translated.replace("РњРѕРё РєРѕРѕСЂРґРёРЅР°С‚С‹: X: ", "My coordinates: X: ");
            translated = translated.replace("РџРѕРґРєР»СЋС‡РµРЅРёРµ...", "Connecting...");
            translated = translated.replace("РќРёРє РґР»СЏ РїСЂРёРіР»Р°С€РµРЅРёСЏ...", "Nickname to invite...");
            translated = translated.replace("РўРѕР»СЊРєРѕ РІР»Р°РґРµР»РµС† РјРѕР¶РµС‚ РїСЂРёРіР»Р°С€Р°С‚СЊ", "Only the owner can invite");
            translated = translated.replace("РЈРґР°Р»РёС‚СЊ", "Delete");
            translated = translated.replace("Р’С‹Р№С‚Рё", "Leave");
            translated = translated.replace("Р›РёРјРёС‚", "Limit");
            translated = translated.replace("Р“РёС„РєРё Р±СѓРґСѓС‚ РґРѕСЃС‚СѓРїРЅС‹ С‡РµСЂРµР· ", "GIFs will be available in ");
            translated = translated.replace("РџРѕРґРѕР¶РґРёС‚Рµ ", "Wait ");
            return translated.replace("СЃ РїРµСЂРµРґ РѕС‚РїСЂР°РІРєРѕР№", "s before sending");
        } else {
            return text;
        }
    }

    public static String repairIrcMojibake(String text) {
        String current = text;

        for (int i = 0; i < 6 && looksMojibake(current); i++) {
            try {
                String repaired = new String(current.getBytes("windows-1251"), StandardCharsets.UTF_8);
                if (repaired.equals(current) || repaired.indexOf(63) >= 0 || repaired.indexOf(65533) >= 0) {
                    break;
                }

                current = repaired;
            } catch (Exception ignored) {
                break;
            }
        }

        return current.replace('\u00A0', ' ')
            .replace("Р вЂ™Р’В·", "Р’В·")
            .replace("Р вЂ™Р’В«", "Р’В«")
            .replace("Р вЂ™Р’В»", "Р’В»")
            .replace("Р Р†РІР‚В РЎвЂ™", "РІвЂ С’")
            .replace("Р Р†РІР‚В РІР‚в„ў", "РІвЂ вЂ™")
            .replace("Р Р†Р вЂљР’В¦", "...")
            .replace("Р Р†РЎС™РІР‚Сћ", "Р“вЂ”");
    }

    private static boolean looksMojibake(String text) {
        return text.contains("Р ")
            || text.contains("РЎ")
            || text.contains("Гђ")
            || text.contains("Г‘")
            || text.contains("РІР‚")
            || text.contains("Р В ")
            || text.contains("Р РЋ")
            || text.contains("РЎРѓ")
            || text.contains("Р вЂ™Р’В·")
            || text.contains("Р вЂ™Р’В«")
            || text.contains("Р вЂ™Р’В»");
    }

    public static String translateStatusEffectName(StatusEffectInstance effect) {
        return translateStatusEffectName(effect, english);
    }

    public static String translateStatusEffectName(StatusEffectInstance effect, boolean useEnglish) {
        if (!useEnglish) {
            return effect.getEffectType().value().getName().getString();
        }

        String key = effect.getEffectType().value().getTranslationKey();
        return EFFECT_KEY_EN.getOrDefault(key, effect.getEffectType().value().getName().getString());
    }

    public static String translateStatusEffectName(RegistryEntry<StatusEffect> effect, boolean useEnglish) {
        if (!useEnglish) {
            return effect.value().getName().getString();
        }

        String key = effect.value().getTranslationKey();
        return EFFECT_KEY_EN.getOrDefault(key, effect.value().getName().getString());
    }

    public static String translateHudCooldownItemName(Item item) {
        return translateHudCooldownItemName(item, english);
    }

    public static String translateHudCooldownItemName(Item item, boolean useEnglish) {
        if (!useEnglish) {
            return item.getName().getString();
        }

        String path = Registries.ITEM.getId(item).getPath();
        return HUD_ITEM_PATH_EN.getOrDefault(path, item.getName().getString());
    }

    static {
        RU_TO_EN.put("Р РµР¶РёРј", "Mode");
        RU_TO_EN.put("Р’С‹Р±РѕСЂ", "Selection");
        RU_TO_EN.put("РћР±С‹С‡РЅС‹Р№", "Normal");
        RU_TO_EN.put("РЁРµР№РґРµСЂ", "Shader");
        RU_TO_EN.put("Р‘Р»СЋСЂ", "Blur");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ С€РµР№РґРµСЂР°", "Shader speed");
        RU_TO_EN.put("Р’РѕР»РЅС‹", "Waves");
        RU_TO_EN.put("РџР»Р°Р·РјР°", "Plasma");
        RU_TO_EN.put("Р’РѕРґР°", "Water");
        RU_TO_EN.put("РўРµРЅСЊ", "Shadow");
        RU_TO_EN.put("РќРµРѕРЅ", "Neon");
        RU_TO_EN.put("РЁРµР№РґРµСЂ РєСЂРёСЃС‚Р°Р»Р»РѕРІ", "Crystal shader");
        RU_TO_EN.put("Р’С‹Р±РёСЂР°РµС‚ РіР»Р°РІРЅРѕРµ РјРµРЅСЋ", "Selects the main menu");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ С‚Р°Р№РјРµСЂС‹ С‚СЂР°РїРѕРє", "Shows trap timers");
        RU_TO_EN.put("РўСЂР°РїРєР°", "Trap");
        RU_TO_EN.put("РќРµРёР·Р±РµР¶РЅР°СЏ С‚СЂР°РїРєР°", "Inevitable Trap");
        RU_TO_EN.put("СЃРµРєСѓРЅРґ", "seconds");
        RU_TO_EN.put("Р Р°Р·РјРµС‰РµРЅРёРµ СЂР°Р·РґРµР»РѕРІ", "Category placement");
        RU_TO_EN.put("Р‘Р»СЋСЂ РїР°РЅРµР»РµР№", "Panel blur");
        RU_TO_EN.put("Р‘Р»СЋСЂ С„РѕРЅР°", "Background blur");
        RU_TO_EN.put("РЎРёР»Р° Р±Р»СЋСЂР° РїР°РЅРµР»РµР№", "Panel blur strength");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ GUI", "GUI opacity");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ Р°РЅРёРјР°С†РёР№", "Animation speed");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ Р°РЅРёРјР°С†РёРё", "Animation speed");
        RU_TO_EN.put("РЎРІРµСЂС…Сѓ", "Top");
        RU_TO_EN.put("РЎР»РµРІР°", "Left");
        RU_TO_EN.put("РЎРЅРёР·Сѓ", "Bottom");
        RU_TO_EN.put("РџРѕР· X", "Pos X");
        RU_TO_EN.put("РџРѕР· Y", "Pos Y");
        RU_TO_EN.put("Р Р°Р·РјРµСЂ", "Scale");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ РїР°РЅРµР»Рё", "Panel opacity");
        RU_TO_EN.put("РњР°РєСЃРёРјР°Р»СЊРЅР°СЏ СЏСЂРєРѕСЃС‚СЊ", "Maximum brightness");
        RU_TO_EN.put("РђРІС‚Рѕ С‚РѕС‡РєР°", "Auto point");
        RU_TO_EN.put("РџСЂРѕРїРёСЃС‹РІР°С‚СЊ РїРѕ С‚Р°Р№РјРµСЂСѓ", "Run by timer");
        RU_TO_EN.put("РўР°Р№РјРµСЂ", "Timer");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ /event delay", "Automatic /event delay");
        RU_TO_EN.put("РћР±С‹С‡РЅС‹Р№ РёРіСЂРѕРє", "Normal player");
        RU_TO_EN.put("РљРЅСЏР·СЊ", "Prince");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё РїРµСЂРµРІС‹СЃС‚Р°РІР»СЏРµС‚ РІРµС‰Рё РЅР° Р°СѓРєС†РёРѕРЅРµ", "Automatically relists items on the auction");
        RU_TO_EN.put("РҐРѕС‚Р±Р°СЂ", "Hotbar");
        RU_TO_EN.put("РРЅРІРµРЅС‚Р°СЂСЊ", "Inventory");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ РєСѓР»РґР°СѓРЅС‹ РІ СЃР»РѕС‚Р°С…", "Shows cooldowns in slots");
        RU_TO_EN.put("Р—Р°РїСѓСЃРєР°РµС‚ РєРѕРјР°РЅРґС‹ РїРѕ РєРЅРѕРїРєР°Рј", "Runs commands by keybinds");
        RU_TO_EN.put("РЎРѕР·РґР°С‚СЊ РЅРѕРІС‹Р№ РјР°РєСЂРѕСЃ", "Create new macro");
        RU_TO_EN.put("РљРѕР»РёС‡РµСЃС‚РІРѕ РјР°РєСЂРѕСЃРѕРІ", "Macro count");
        RU_TO_EN.put("РќР° СЃРµР±СЏ", "On self");
        RU_TO_EN.put("РќР° РёРіСЂРѕРєРѕРІ", "On players");
        RU_TO_EN.put("РџРѕР»СѓРїСЂРѕР·СЂР°С‡РЅС‹Рµ РєСЂС‹Р»СЊСЏ Р·Р° СЃРїРёРЅРѕР№", "Translucent wings behind the back");
        RU_TO_EN.put("РљРѕР»РёС‡РµСЃС‚РІРѕ", "Count");
        RU_TO_EN.put("Р¦РІРµС‚ РѕС‚ С‚РµРјС‹", "Theme color");
        RU_TO_EN.put("РЎРІРѕР№ С†РІРµС‚", "Custom color");
        RU_TO_EN.put("Р¦РІРµС‚", "Color");
        RU_TO_EN.put("РЎРІРµС‚Р»СЏС‡РєРё РІРѕРєСЂСѓРі РёРіСЂРѕРєР°", "Fireflies around the player");
        RU_TO_EN.put("РЎРІРµС‡РµРЅРёРµ", "Glow");
        RU_TO_EN.put("РљСЂР°СЃРёРІС‹Рµ РјРµС‚РµРѕСЂРёС‚С‹ РІ РјРёСЂРµ", "Beautiful meteors in the world");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Рµ РјРѕРґРµР»Рё РёРіСЂРѕРєРѕРІ", "Custom player models");
        RU_TO_EN.put("РњРѕРґРµР»СЊ", "Model");
        RU_TO_EN.put("РџР°С‚СЂРёРє", "Patrick");
        RU_TO_EN.put("РђРЅРёРјР°С†РёСЏ С‡Р°С‚Р°", "Chat animation");
        RU_TO_EN.put("РќРёС‡РµРіРѕ РЅРµ РЅР°Р№РґРµРЅРѕ", "Nothing found");
        RU_TO_EN.put("РџРѕРїСЂРѕР±СѓР№ РґСЂСѓРіРѕР№ Р·Р°РїСЂРѕСЃ", "Try another query");
        RU_TO_EN.put("РР·Р±СЂР°РЅРЅС‹С… С„СѓРЅРєС†РёР№ РЅРµ РЅР°Р№РґРµРЅРѕ", "No favorite functions found");
        RU_TO_EN.put("РџСЂРё РЅР°Р¶Р°С‚РёРё РЅР° Р·РІРµР·РґРѕС‡РєСѓ РјРѕР¶РЅРѕ РґРѕР±Р°РІРёС‚СЊ С„СѓРЅРєС†РёСЋ РІ РёР·Р±СЂР°РЅРЅРѕРµ", "Click the star to add a function to favorites");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ С‚РѕР»СЊРєРѕ РёР·Р±СЂР°РЅРЅС‹Рµ С„СѓРЅРєС†РёРё", "Shows only favorite functions");
        RU_TO_EN.put("РћС‚РєСЂС‹РІР°РµС‚ РјРµРЅСЋ СЃ С‚РµРјР°РјРё", "Opens the theme menu");
        RU_TO_EN.put("РћС‚РєСЂС‹РІР°РµС‚ РїРѕРёСЃРє С„СѓРЅРєС†РёРѕРЅР°Р»Р°", "Opens feature search");
        RU_TO_EN.put("РџРµСЂРµРІРѕРґРёС‚ РєР»РёРµРЅС‚ РЅР° РґСЂСѓРіРѕР№ СЏР·С‹Рє", "Translates the client to another language");
        RU_TO_EN.put("РўРёРї РІР·РјР°С…Р°", "Swing type");
        RU_TO_EN.put("РЎРёР»Р° РІР·РјР°С…Р°", "Swing strength");
        RU_TO_EN.put("Р”Р»РёС‚РµР»СЊРЅРѕСЃС‚СЊ РІР·РјР°С…Р°", "Swing duration");
        RU_TO_EN.put("РўРѕР»СЊРєРѕ РїСЂРё РІР·РјР°С…Рµ", "Only while swinging");
        RU_TO_EN.put("РђРЅРёРјР°С†РёРё СѓРґР°СЂР°", "Hit animations");
        RU_TO_EN.put("Р–РµР»РµР№РєР°", "Jelly");
        RU_TO_EN.put("РљСЂР°СЃРёРІС‹Рµ С€Р»СЏРїС‹", "Beautiful hats");
        RU_TO_EN.put("РљСЂР°СЃРёРІР°СЏ Р°РЅРёРјР°С†РёСЏ РЅР° С‚Р°СЂРіРµС‚", "Beautiful target animation");
        RU_TO_EN.put("Р”СѓС…Рё", "Spirits");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ", "Opacity");
        RU_TO_EN.put("Р“СЂР°РґРёРµРЅС‚", "Gradient");
        RU_TO_EN.put("Р¦РІРµС‚ 2", "Color 2");
        RU_TO_EN.put("Р’СЂР°С‰Р°С‚СЊ", "Rotate");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ", "Speed");
        RU_TO_EN.put("РџРµСЂРµС…РѕРґРёС‚СЊ Рє РґСЂСѓРіРёРј", "Switch to others");
        RU_TO_EN.put("Р¦РІРµС‚ РґСѓС…РѕРІ", "Spirit color");
        RU_TO_EN.put("РћС‚РѕР±СЂР°Р¶Р°С‚СЊ РЅР°", "Show on");
        RU_TO_EN.put("РћРїС†РёРё", "Options");
        RU_TO_EN.put("Р§РµСЂРЅС‹Р№", "Black");
        RU_TO_EN.put("Р РЋР Р†Р В°Р С—Р В°Р ВµРЎвЂљ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљРЎвЂ№", "Swaps items");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р ВµРЎРѓРЎвЂљ", "Automatically eats");
        RU_TO_EN.put(
            "Р вЂ”Р В°Р С—РЎР‚Р ВµРЎвЂ°Р В°Р ВµРЎвЂљ Р Р†РЎвЂ№Р В±РЎР‚Р В°РЎРѓРЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљРЎвЂ№ Р С‘Р В· Р Р†РЎвЂ№Р В±РЎР‚Р В°Р Р…Р Р…РЎвЂ№РЎвЂ¦ РЎРѓР В»Р С•РЎвЂљР С•Р Р†", "Prevents dropping items from selected slots"
        );
        RU_TO_EN.put(
            "Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р С”Р В»Р С‘Р С”Р В°Р ВµРЎвЂљ Р СРЎвЂ№РЎв‚¬Р С”Р С•Р в„– РЎРѓ Р В·Р В°Р Т‘Р В°Р Р…Р Р…Р С•Р в„– Р В·Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”Р С•Р в„–", "Automatically clicks the mouse with a set delay"
        );
        RU_TO_EN.put("Р Р€Р В±Р С‘РЎР‚Р В°Р ВµРЎвЂљ Р В·Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”РЎС“ Р С—РЎР‚РЎвЂ№Р В¶Р С”Р В° Р С‘ Р С‘РЎРѓР С—Р С•Р В»РЎРЉР В·Р С•Р Р†Р В°Р Р…Р С‘РЎРЏ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљР С•Р Р†", "Removes delay for jumping and item use");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р Р…Р В°Р В¶Р С‘Р СР В°Р ВµРЎвЂљ Shift Р С—РЎР‚Р С‘ РЎС“Р Т‘Р В°РЎР‚Р Вµ", "Automatically presses Shift on hit");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р С•РЎвЂљР Р†РЎР‚Р В°РЎвЂ°Р В°Р ВµРЎвЂљ Р В±РЎР‚Р С•РЎРѓР В°Р Р…Р С‘Р Вµ Р Р†РЎР‚Р ВµР Т‘Р Р…РЎвЂ№РЎвЂ¦ Р В·Р ВµР В»Р С‘Р в„–", "Prevents throwing harmful potions");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘Р в„– РЎР‚Р ВµРЎРѓР С—Р В°РЎС“Р Р… Р С—Р С•РЎРѓР В»Р Вµ РЎРѓР СР ВµРЎР‚РЎвЂљР С‘", "Automatic respawn after death");
        RU_TO_EN.put("Р вЂРЎвЂ№РЎРѓРЎвЂљРЎР‚Р С•Р Вµ Р С—Р ВµРЎР‚Р ВµР С”Р В»Р В°Р Т‘РЎвЂ№Р Р†Р В°Р Р…Р С‘Р Вµ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљР С•Р Р†", "Quickly moves items");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р СР ВµРЎвЂљ 1", "Item 1");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р СР ВµРЎвЂљ 2", "Item 2");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° РЎРѓР Р†Р В°Р С—Р В°", "Swap key");
        RU_TO_EN.put("Р СћР С•РЎвЂљР ВµР С", "Totem");
        RU_TO_EN.put("Р В©Р С‘РЎвЂљ", "Shield");
        RU_TO_EN.put("Р Р‡Р В±Р В»Р С•Р С”Р С•", "Apple");
        RU_TO_EN.put("Р РЋРЎвЂћР ВµРЎР‚Р В°", "Head");
        RU_TO_EN.put("Р В Р ВµР В¶Р С‘Р СРЎвЂ№", "Modes");
        RU_TO_EN.put("Р вЂўР Т‘Р В°", "Food");
        RU_TO_EN.put("Р \u0098Р Р…Р Р†Р С‘Р В·", "Invis");
        RU_TO_EN.put("Р вЂњР С•Р В»Р С•Р Т‘", "Hunger");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 1", "Slot 1");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 2", "Slot 2");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 3", "Slot 3");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 4", "Slot 4");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 5", "Slot 5");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 6", "Slot 6");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 7", "Slot 7");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 8", "Slot 8");
        RU_TO_EN.put("Р РЋР В»Р С•РЎвЂљ 9", "Slot 9");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В°", "Button");
        RU_TO_EN.put("Р вЂєР ВµР Р†Р В°РЎРЏ", "Left");
        RU_TO_EN.put("Р СџРЎР‚Р В°Р Р†Р В°РЎРЏ", "Right");
        RU_TO_EN.put("Р вЂ”Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”Р В° (РЎРѓР ВµР С”)", "Delay (sec)");
        RU_TO_EN.put("Р СџРЎР‚РЎвЂ№Р В¶Р С•Р С”", "Jump");
        RU_TO_EN.put("Р СџР С™Р Сљ", "RMB");
        RU_TO_EN.put("Р вЂ”Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”Р В° (Р СРЎРѓ)", "Delay (ms)");
        RU_TO_EN.put("Р С™Р С•Р Р…РЎвЂћР С‘Р С–Р С‘", "Configs");
        RU_TO_EN.put("Р СљР ВµРЎвЂљР С”Р С‘", "Markers");
        RU_TO_EN.put("Р—РґРµСЃСЊ РјРѕР¶РЅРѕ РЅР°Р№С‚Рё Р»СЋР±СѓСЋ С„СѓРЅРєС†РёСЋ", "Here you can find any function");
        RU_TO_EN.put("Р СњР В°Р В·Р Р†Р В°Р Р…Р С‘Р Вµ", "Name");
        RU_TO_EN.put("Р СњР В°Р В·Р Р†Р В°Р Р…Р С‘Р Вµ...", "Name...");
        RU_TO_EN.put("РЎРѓР С•Р В·Р Т‘Р В°РЎвЂљРЎРЉ", "Create");
        RU_TO_EN.put("Р РЋР С•Р В·Р Т‘Р В°РЎвЂљРЎРЉ", "Create");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•РЎР‚", "Author");
        RU_TO_EN.put("Р вЂ™Р В°РЎв‚¬Р С‘ Р СР ВµРЎвЂљР С”Р С‘", "Your markers");
        RU_TO_EN.put("Р СљР ВµРЎвЂљР С”Р В°", "Marker");
        RU_TO_EN.put("Р \u0098Р С”Р С•Р Р…Р С”Р В°", "Icon");
        RU_TO_EN.put("Р В¤Р С•Р Р…", "Background");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ", "Text");
        RU_TO_EN.put("Р СџРЎР‚Р С•Р В·РЎР‚Р В°РЎвЂЎР Р…Р С•РЎРѓРЎвЂљРЎРЉ", "Opacity");
        RU_TO_EN.put("Р В Р В°Р В·Р СР ВµРЎР‚", "Size");
        RU_TO_EN.put("Р С™Р С•Р С•РЎР‚Р Т‘Р С‘Р Р…Р В°РЎвЂљРЎвЂ№", "Coordinates");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљР В°", "Colors");
        RU_TO_EN.put("Р вЂ™Р С”Р В»РЎР‹РЎвЂЎР ВµР Р…Р С‘Р Вµ/Р Р†РЎвЂ№Р С”Р В»РЎР‹РЎвЂЎР ВµР Р…Р С‘Р Вµ Р СР С•Р Т‘РЎС“Р В»Р ВµР в„–", "Module toggle sounds");
        RU_TO_EN.put("Р вЂ™РЎвЂ№Р В±Р ВµРЎР‚Р С‘РЎвЂљР Вµ РЎР‚Р ВµР В¶Р С‘Р С: ", "Select mode: ");
        RU_TO_EN.put("Р С™РЎР‚Р С‘РЎвЂљ", "Crit");
        RU_TO_EN.put("Р В Р ВµР В¶Р С‘Р С Р С”РЎР‚Р С‘РЎвЂљР В°", "Crit mode");
        RU_TO_EN.put("Р СџРЎР‚Р С•Р В·РЎР‚Р В°РЎвЂЎР Р…Р С•РЎРѓРЎвЂљРЎРЉ Р В·Р В°Р В»Р С‘Р Р†Р С”Р С‘", "Fill opacity");
        RU_TO_EN.put("Р В Р В°Р В·Р СР ВµРЎвЂ°Р ВµР Р…Р С‘Р Вµ РЎР‚Р В°Р В·Р Т‘Р ВµР В»Р С•Р Р†", "Category placement");
        RU_TO_EN.put("Р вЂ™РЎвЂ№Р В±Р ВµРЎР‚Р С‘РЎвЂљР Вµ РЎР‚Р В°Р В·Р СР ВµРЎР‚", "Select size");
        RU_TO_EN.put("Р С›РЎвЂљР С”РЎР‚РЎвЂ№РЎвЂљРЎРЉ РЎР‚Р ВµР Т‘Р В°Р С”РЎвЂљР С•РЎР‚", "Open editor");
        RU_TO_EN.put("Р вЂќР С‘РЎРѓРЎвЂљР В°Р Р…РЎвЂ Р С‘РЎРЏ(Р С”Р С•Р Р…Р ВµРЎвЂ )", "Distance (end)");
        RU_TO_EN.put("Р СњР В°РЎвЂЎР В°Р В»Р С• РЎвЂљРЎС“Р СР В°Р Р…Р В°", "Fog start");
        RU_TO_EN.put("Р В РЎС“Р С”Р С‘", "Hands");
        RU_TO_EN.put("Р вЂњРЎР‚Р В°Р Т‘Р С‘Р ВµР Р…РЎвЂљ", "Gradient");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ Р С–РЎР‚Р В°Р Т‘Р С‘Р ВµР Р…РЎвЂљР В°", "Gradient color");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В·Р С‘РЎвЂљРЎРЉ", "Show");
        RU_TO_EN.put("Р С’Р С”РЎвЂљР С‘Р Р†Р В°РЎвЂ Р С‘РЎРЏ", "Activation");
        RU_TO_EN.put("Р СњР В°Р В¶Р В°РЎвЂљР С‘Р Вµ", "Press");
        RU_TO_EN.put("Р Р€Р Т‘Р ВµРЎР‚Р В¶Р В°Р Р…Р С‘Р Вµ", "Hold");
        RU_TO_EN.put("Р С™Р С•Р В»Р С‘РЎвЂЎР ВµРЎРѓРЎвЂљР Р†Р С•", "Amount");
        RU_TO_EN.put("Р СџР В»Р В°Р Р†Р Р…Р С•РЎРѓРЎвЂљРЎРЉ Р С—Р С•Р В»Р ВµРЎвЂљР В°", "Flight smoothness");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚. Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ  (РЎРЊРЎвЂљР С• РЎРѓР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ)", "Rotation speed");
        RU_TO_EN.put("Р РЃР С‘РЎР‚Р С‘Р Р…Р В° Р В»Р С‘Р Р…Р С‘Р С‘", "Line width");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ РЎС“Р Т‘Р В°РЎР‚Р В°", "Hit color");
        RU_TO_EN.put("Р С™РЎР‚Р В°РЎРѓР С‘РЎвЂљРЎРЉ Р В±РЎР‚Р С•Р Р…РЎР‹", "Color armor");
        RU_TO_EN.put("Р СџРЎС“Р В»РЎРЉРЎРѓР В°РЎвЂ Р С‘РЎРЏ", "Pulse");
        RU_TO_EN.put("Р В§Р В°РЎР‚Р С”Р В°", "Enchanted G.A");
        RU_TO_EN.put("Р вЂ”Р С•Р В»Р С•РЎвЂљР С•Р Вµ РЎРЏР В±Р В»Р С•Р С”Р С•", "Golden Apple");
        RU_TO_EN.put("Р \u00adР Р…Р Т‘Р ВµРЎР‚-Р В¶Р ВµР СРЎвЂЎРЎС“Р С–", "Ender Pearl");
        RU_TO_EN.put("Р СџР В»Р С•Р Т‘ РЎвЂ¦Р С•РЎР‚РЎС“РЎРѓР В°", "Chorus Fruit");
        RU_TO_EN.put("Р СћРЎР‚Р В°Р С—Р С”Р В°", "Trapka");
        RU_TO_EN.put("Р СџР В»Р В°РЎРѓРЎвЂљ", "Plast");
        RU_TO_EN.put("Р РЋР Р…Р ВµР В¶Р С•Р С”", "Snowball");
        RU_TO_EN.put("Р СџРЎС“Р В·РЎвЂ№РЎР‚Р ВµР С” Р С•Р С—РЎвЂ№РЎвЂљР В°", "Experience Bottle");
        RU_TO_EN.put("Р В Р В°Р В·Р Р…Р С•РЎвЂ Р Р†Р ВµРЎвЂљР Р…РЎвЂ№Р Вµ", "Multicolored");
        RU_TO_EN.put("Р вЂ”Р Р†РЎвЂР В·Р Т‘Р С•РЎвЂЎР С”Р С‘", "Stars");
        RU_TO_EN.put("Р вЂќР С•Р В»Р В»Р В°РЎР‚", "Dollar");
        RU_TO_EN.put("Р РЋР ВµРЎР‚Р Т‘Р ВµРЎвЂЎР С”Р С‘", "Hearts");
        RU_TO_EN.put("Р РЋР Р…Р ВµР В¶Р С‘Р Р…Р С”Р В°", "Snowflake");
        RU_TO_EN.put("Р С™Р С•РЎР‚Р С•Р Р…Р В°", "Crown");
        RU_TO_EN.put("Р В Р В°Р Р…Р Т‘Р С•Р С", "Random");
        RU_TO_EN.put("Р С™Р С•Р С–Р Т‘Р В° Р С—РЎР‚Р С‘Р СР ВµР Р…РЎРЏРЎвЂљРЎРЉ", "When to apply");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р В°РЎвЂљР В°Р С”Р Вµ", "Amount on attack");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р С—РЎР‚РЎвЂ№Р В¶Р С”Р Вµ", "Amount on jump");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р Р† Р СР С‘РЎР‚Р Вµ", "Amount in world");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ РЎвЂљР С•РЎвЂљР ВµР СР Вµ", "Amount on totem");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р В±Р ВµР С–Р Вµ", "Amount on run");
        RU_TO_EN.put("Р Р€Р Т‘Р В°РЎР‚", "Hit");
        RU_TO_EN.put("Р вЂР ВµР С–", "Run");
        RU_TO_EN.put("Р СџР ВµРЎР‚Р С”Р В°", "Ender Pearl");
        RU_TO_EN.put("Р вЂ™ Р СР С‘РЎР‚Р Вµ", "In world");
        RU_TO_EN.put("Р \u00adР Р…Р Т‘Р ВµРЎР‚ Р С—РЎвЂРЎР‚Р В»", "Ender Pearl");
        RU_TO_EN.put("Р РЋРЎвЂљРЎР‚Р ВµР В»Р В°", "Arrow");
        RU_TO_EN.put("Р СћРЎР‚Р ВµР В·РЎС“Р В±Р ВµРЎвЂ ", "Trident");
        RU_TO_EN.put("Р \u0098Р Р…РЎвЂљР ВµРЎР‚Р Р†Р В°Р В»", "Interval");
        RU_TO_EN.put("Р СџР ВµРЎР‚Р Р†Р С•Р Вµ Р В»Р С‘РЎвЂ Р С•", "First person");
        RU_TO_EN.put("Р ТђР Р†Р С•РЎРѓРЎвЂљ", "Tail");
        RU_TO_EN.put("Р вЂєР С‘Р Р…Р С‘РЎРЏ", "Line");
        RU_TO_EN.put("Р РЋР С”РЎР‚РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р С•РЎвЂљ 1-Р С–Р С• Р В»Р С‘РЎвЂ Р В°", "Hide in 1st person");
        RU_TO_EN.put("Р СџРЎР‚Р В°Р Р†Р В°РЎРЏ РЎР‚РЎС“Р С”Р В°", "Right hand");
        RU_TO_EN.put("Р вЂєР ВµР Р†Р В°РЎРЏ РЎР‚РЎС“Р С”Р В°", "Left hand");
        RU_TO_EN.put("Р вЂ™ Р В±РЎР‚Р С•Р Р…Р Вµ", "In armor");
        RU_TO_EN.put("Р РЋ РЎвЂљР С•РЎвЂљР ВµР СР С•Р С", "With totem");
        RU_TO_EN.put("Р вЂ™РЎР‚Р ВµРЎРЏ Р В¶Р С‘Р В·Р Р…Р С‘: (РЎРѓР ВµР С”)", "Lifetime: (sec)");
        RU_TO_EN.put("Р вЂ™РЎР‚Р ВµР СРЎРЏ Р В¶Р С‘Р В·Р Р…Р С‘: (РЎРѓР ВµР С”)", "Lifetime: (sec)");
        RU_TO_EN.put("Р СњР С•Р Р†Р С•Р Вµ Р С‘Р СРЎРЏ", "New name");
        RU_TO_EN.put("Р С›Р С–Р С•Р Р…РЎРЉ", "Fire");
        RU_TO_EN.put("Р СћРЎвЂ№Р С”Р Р†Р В°", "Pumpkin");
        RU_TO_EN.put("Р РЋР Р†Р ВµРЎвЂЎР ВµР Р…Р С‘Р Вµ", "Glow");
        RU_TO_EN.put("Р СћР В°Р В±Р В»Р С‘РЎвЂ Р В°", "Scoreboard");
        RU_TO_EN.put("Р СњР С‘Р С”Р С‘", "NameTags");
        RU_TO_EN.put("Р СћРЎР‚РЎРЏРЎРѓР С”Р В°", "HurtCam");
        RU_TO_EN.put("Р СћР С•РЎвЂљР ВµР С", "Totem");
        RU_TO_EN.put("Р вЂ™Р В·РЎР‚РЎвЂ№Р Р†РЎвЂ№", "Explosions");
        RU_TO_EN.put("Р В¤Р ВµР в„–Р ВµРЎР‚Р Р†Р ВµРЎР‚Р С”Р С‘", "Fireworks");
        RU_TO_EN.put("Р С—РЎР‚Р С•Р В·РЎР‚Р В°РЎвЂЎР Р…Р С•РЎРѓРЎвЂљРЎРЉ Р В·Р В°Р В»Р С‘Р Р†Р С”Р С‘", "Fill opacity");
        RU_TO_EN.put("РЎР‚Р В°Р В·Р СР ВµРЎвЂ°Р ВµР Р…Р С‘Р Вµ РЎР‚Р В°Р В·Р Т‘Р ВµР В»Р С•Р Р†", "Category placement");
        RU_TO_EN.put("Р Р†РЎвЂ№Р В±Р ВµРЎР‚Р С‘РЎвЂљР Вµ РЎР‚Р В°Р В·Р СР ВµРЎР‚", "Select size");
        RU_TO_EN.put("Р С•РЎвЂљР С”РЎР‚РЎвЂ№РЎвЂљРЎРЉ РЎР‚Р ВµР Т‘Р В°Р С”РЎвЂљР С•РЎР‚", "Open editor");
        RU_TO_EN.put("Р Т‘Р С‘РЎРѓРЎвЂљР В°Р Р…РЎвЂ Р С‘РЎРЏ(Р С”Р С•Р Р…Р ВµРЎвЂ )", "Distance (end)");
        RU_TO_EN.put("Р Р…Р В°РЎвЂЎР В°Р В»Р С• РЎвЂљРЎС“Р СР В°Р Р…Р В°", "Fog start");
        RU_TO_EN.put("РЎР‚РЎС“Р С”Р С‘", "Hands");
        RU_TO_EN.put("Р С–РЎР‚Р В°Р Т‘Р С‘Р ВµР Р…РЎвЂљ", "Gradient");
        RU_TO_EN.put("РЎвЂ Р Р†Р ВµРЎвЂљ Р С–РЎР‚Р В°Р Т‘Р С‘Р ВµР Р…РЎвЂљР В°", "Gradient color");
        RU_TO_EN.put("Р С•РЎвЂљР С•Р В±РЎР‚Р В°Р В·Р С‘РЎвЂљРЎРЉ", "Show");
        RU_TO_EN.put("Р В°Р С”РЎвЂљР С‘Р Р†Р В°РЎвЂ Р С‘РЎРЏ", "Activation");
        RU_TO_EN.put("Р Р…Р В°Р В¶Р В°РЎвЂљР С‘Р Вµ", "Press");
        RU_TO_EN.put("РЎС“Р Т‘Р ВµРЎР‚Р В¶Р В°Р Р…Р С‘Р Вµ", "Hold");
        RU_TO_EN.put("Р С”Р С•Р В»Р С‘РЎвЂЎР ВµРЎРѓРЎвЂљР Р†Р С•", "Amount");
        RU_TO_EN.put("Р С—Р В»Р В°Р Р†Р Р…Р С•РЎРѓРЎвЂљРЎРЉ Р С—Р С•Р В»Р ВµРЎвЂљР В°", "Flight smoothness");
        RU_TO_EN.put("РЎРѓР С”Р С•РЎР‚. Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ  (РЎРЊРЎвЂљР С• РЎРѓР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ)", "Rotation speed");
        RU_TO_EN.put("РЎв‚¬Р С‘РЎР‚Р С‘Р Р…Р В° Р В»Р С‘Р Р…Р С‘Р С‘", "Line width");
        RU_TO_EN.put("РЎвЂ Р Р†Р ВµРЎвЂљ РЎС“Р Т‘Р В°РЎР‚Р В°", "Hit color");
        RU_TO_EN.put("Р С”РЎР‚Р В°РЎРѓР С‘РЎвЂљРЎРЉ Р В±РЎР‚Р С•Р Р…РЎР‹", "Color armor");
        RU_TO_EN.put("Р С—РЎС“Р В»РЎРЉРЎРѓР В°РЎвЂ Р С‘РЎРЏ", "Pulse");
        RU_TO_EN.put("РЎвЂЎР В°РЎР‚Р С”Р В°", "Enchanted G.A");
        RU_TO_EN.put("Р В·Р С•Р В»Р С•РЎвЂљР С•Р Вµ РЎРЏР В±Р В»Р С•Р С”Р С•", "Golden Apple");
        RU_TO_EN.put("РЎРЊР Р…Р Т‘Р ВµРЎР‚-Р В¶Р ВµР СРЎвЂЎРЎС“Р С–", "Ender Pearl");
        RU_TO_EN.put("Р С—Р В»Р С•Р Т‘ РЎвЂ¦Р С•РЎР‚РЎС“РЎРѓР В°", "Chorus Fruit");
        RU_TO_EN.put("РЎвЂљРЎР‚Р В°Р С—Р С”Р В°", "Trapka");
        RU_TO_EN.put("Р С—Р В»Р В°РЎРѓРЎвЂљ", "Plast");
        RU_TO_EN.put("РЎРѓР Р…Р ВµР В¶Р С•Р С”", "Snowball");
        RU_TO_EN.put("Р С—РЎС“Р В·РЎвЂ№РЎР‚Р ВµР С” Р С•Р С—РЎвЂ№РЎвЂљР В°", "Experience Bottle");
        RU_TO_EN.put("РЎР‚Р В°Р В·Р Р…Р С•РЎвЂ Р Р†Р ВµРЎвЂљР Р…РЎвЂ№Р Вµ", "Multicolored");
        RU_TO_EN.put("Р В·Р Р†РЎвЂР В·Р Т‘Р С•РЎвЂЎР С”Р С‘", "Stars");
        RU_TO_EN.put("Р Т‘Р С•Р В»Р В»Р В°РЎР‚", "Dollar");
        RU_TO_EN.put("РЎРѓР ВµРЎР‚Р Т‘Р ВµРЎвЂЎР С”Р С‘", "Hearts");
        RU_TO_EN.put("РЎРѓР Р…Р ВµР В¶Р С‘Р Р…Р С”Р В°", "Snowflake");
        RU_TO_EN.put("Р С”Р С•РЎР‚Р С•Р Р…Р В°", "Crown");
        RU_TO_EN.put("РЎР‚Р В°Р Р…Р Т‘Р С•Р С", "Random");
        RU_TO_EN.put("Р С”Р С•Р С–Р Т‘Р В° Р С—РЎР‚Р С‘Р СР ВµР Р…РЎРЏРЎвЂљРЎРЉ", "When to apply");
        RU_TO_EN.put("Р С”Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р В°РЎвЂљР В°Р С”Р Вµ", "Amount on attack");
        RU_TO_EN.put("Р С”Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р С—РЎР‚РЎвЂ№Р В¶Р С”Р Вµ", "Amount on jump");
        RU_TO_EN.put("Р С”Р С•Р В»-Р Р†Р С• Р Р† Р СР С‘РЎР‚Р Вµ", "Amount in world");
        RU_TO_EN.put("Р С”Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ РЎвЂљР С•РЎвЂљР ВµР СР Вµ", "Amount on totem");
        RU_TO_EN.put("Р С”Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘ Р В±Р ВµР С–Р Вµ", "Amount on run");
        RU_TO_EN.put("РЎС“Р Т‘Р В°РЎР‚", "Hit");
        RU_TO_EN.put("Р В±Р ВµР С–", "Run");
        RU_TO_EN.put("Р С—Р ВµРЎР‚Р С”Р В°", "Ender Pearl");
        RU_TO_EN.put("Р С—Р ВµРЎР‚Р С”Р В° (ender pearl)", "Ender Pearl");
        RU_TO_EN.put("Р Р† Р СР С‘РЎР‚Р Вµ", "In world");
        RU_TO_EN.put("РЎРЊР Р…Р Т‘Р ВµРЎР‚ Р С—РЎвЂРЎР‚Р В»", "Ender Pearl");
        RU_TO_EN.put("Р Р†РЎР‚Р ВµР СРЎРЏ Р В¶Р С‘Р В·Р Р…Р С‘: (РЎРѓР ВµР С”)", "Lifetime: (sec)");
        RU_TO_EN.put("РЎРѓРЎвЂљРЎР‚Р ВµР В»Р В°", "Arrow");
        RU_TO_EN.put("РЎвЂљРЎР‚Р ВµР В·РЎС“Р В±Р ВµРЎвЂ ", "Trident");
        RU_TO_EN.put("Р С‘Р Р…РЎвЂљР ВµРЎР‚Р Р†Р В°Р В»", "Interval");
        RU_TO_EN.put("Р С—Р ВµРЎР‚Р Р†Р С•Р Вµ Р В»Р С‘РЎвЂ Р С•", "First person");
        RU_TO_EN.put("Р Т‘Р С‘РЎРѓРЎвЂљР В°Р Р…РЎвЂ Р С‘РЎРЏ", "Distance");
        RU_TO_EN.put("РЎвЂ¦Р Р†Р С•РЎРѓРЎвЂљ", "Tail");
        RU_TO_EN.put("Р В»Р С‘Р Р…Р С‘РЎРЏ", "Line");
        RU_TO_EN.put("РЎРѓР С”РЎР‚РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р С•РЎвЂљ 1-Р С–Р С• Р В»Р С‘РЎвЂ Р В°", "Hide in 1st person");
        RU_TO_EN.put("Р С—РЎР‚Р В°Р Р†Р В°РЎРЏ РЎР‚РЎС“Р С”Р В°", "Right hand");
        RU_TO_EN.put("Р В»Р ВµР Р†Р В°РЎРЏ РЎР‚РЎС“Р С”Р В°", "Left hand");
        RU_TO_EN.put("Р Р† Р В±РЎР‚Р С•Р Р…Р Вµ", "In armor");
        RU_TO_EN.put("РЎРѓ РЎвЂљР С•РЎвЂљР ВµР СР С•Р С", "With totem");
        RU_TO_EN.put("Р Р†РЎР‚Р ВµРЎРЏ Р В¶Р С‘Р В·Р Р…Р С‘: (РЎРѓР ВµР С”)", "Lifetime: (sec)");
        RU_TO_EN.put("Р Р…Р С•Р Р†Р С•Р Вµ Р С‘Р СРЎРЏ", "New name");
        RU_TO_EN.put("Р вЂ™РЎвЂ№Р В±Р ВµРЎР‚Р С‘РЎвЂљР Вµ РЎР‚Р ВµР В¶Р С‘Р С", "Select mode");
        RU_TO_EN.put("Р вЂєР С•Р С–Р С•", "Logo");
        RU_TO_EN.put("Р ТђР С•РЎвЂљР С”Р ВµР С‘", "HotKeys");
        RU_TO_EN.put("Р вЂ”Р ВµР В»РЎРЉРЎРЏ", "Potions");
        RU_TO_EN.put("Р С™Р С•Р С•РЎР‚Р Т‘Р С‘Р Р…Р В°РЎвЂљРЎвЂ№", "Coords");
        RU_TO_EN.put("Р \u00adР С”Р С‘Р С—Р С‘РЎР‚Р С•Р Р†Р С”Р В°", "Armor");
        RU_TO_EN.put("Р \u0098Р Р…Р Р†Р ВµР Р…РЎвЂљР В°РЎР‚РЎРЉ", "Inventory");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р СР ВµРЎвЂљРЎвЂ№ FT", "FT Items");
        RU_TO_EN.put("Р СљР ВµР Т‘Р С‘Р В°Р С—Р В»Р ВµР ВµРЎР‚", "Media Player");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р В°", "Border");
        RU_TO_EN.put("Р РЋР С‘Р В»Р В° Р В±Р В»РЎР‹РЎР‚Р В°", "Blur Strength");
        RU_TO_EN.put("Р вЂ”Р В°Р С”РЎР‚РЎС“Р С–Р В»Р ВµР Р…Р С‘Р Вµ", "Rounding");
        RU_TO_EN.put("Р СњР С‘Р С”", "Name");
        RU_TO_EN.put("Р СџР С‘Р Р…Р С–", "Ping");
        RU_TO_EN.put("Р В¤Р СџР РЋ", "FPS");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ", "Speed");
        RU_TO_EN.put("Р РЋР ВµРЎР‚Р Р†Р ВµРЎР‚", "Server");
        RU_TO_EN.put("Р вЂ™РЎР‚Р ВµР СРЎРЏ", "Time");
        RU_TO_EN.put("Р В Р ВµР Р…Р Т‘Р ВµРЎР‚Р С‘РЎвЂљ РЎв‚¬Р В»РЎРЏР С—РЎвЂ№", "Renders hats");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р ВµР Р…Р С‘Р Вµ Р С‘Р Р…РЎвЂћР С•РЎР‚Р СР В°РЎвЂ Р С‘Р С‘ Р С• РЎвЂ Р ВµР В»Р С‘", "Displays target information");
        RU_TO_EN.put("Р С™РЎР‚Р В°РЎРѓР С‘Р Р†РЎвЂ№Р в„– ESP Р Р…Р В° РЎвЂљР В°РЎР‚Р С–Р ВµРЎвЂљ", "Fancy target ESP");
        RU_TO_EN.put("Р \u0098Р В·Р СР ВµР Р…РЎРЏР ВµРЎвЂљ Р В°Р Р…Р С‘Р СР В°РЎвЂ Р С‘Р С‘ Р С‘ РЎР‚Р В°РЎРѓР С—Р С•Р В»Р С•Р В¶Р ВµР Р…Р С‘Р Вµ РЎР‚РЎС“Р С”", "Changes hand animations and positions");
        RU_TO_EN.put("Р СџР С•Р В»РЎРЉР В·Р С•Р Р†Р В°РЎвЂљР ВµР В»РЎРЉРЎРѓР С”Р С‘Р Вµ Р СР ВµРЎвЂљР С”Р С‘", "Custom markers");
        RU_TO_EN.put("Р С™РЎР‚РЎС“Р С– Р С—РЎР‚Р С‘ Р С—РЎР‚РЎвЂ№Р В¶Р С”Р Вµ", "Circle on jump");
        RU_TO_EN.put("Р СњР В°РЎРѓРЎвЂљРЎР‚Р С•Р в„–Р С”Р В° РЎРЊР В»Р ВµР СР ВµР Р…РЎвЂљР С•Р Р† Р С‘Р Р…РЎвЂљР ВµРЎР‚РЎвЂћР ВµР в„–РЎРѓР В°", "Interface elements settings");
        RU_TO_EN.put("Р \u0098Р В·Р СР ВµР Р…РЎРЏР ВµРЎвЂљ РЎвЂ Р Р†Р ВµРЎвЂљ РЎРѓРЎС“РЎвЂ°Р Р…Р С•РЎРѓРЎвЂљР С‘ Р С—РЎР‚Р С‘ Р С—Р С•Р В»РЎС“РЎвЂЎР ВµР Р…Р С‘Р С‘ РЎС“РЎР‚Р С•Р Р…Р В°", "Changes entity color on damage");
        RU_TO_EN.put("Р СњР В°РЎРѓРЎвЂљРЎР‚Р С•Р в„–Р С”Р С‘ ClickGUI", "ClickGUI settings");
        RU_TO_EN.put("Р РЋР С”РЎР‚РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ Р Р…Р С‘Р С”Р Р…Р ВµР в„–Р С Р С‘Р С–РЎР‚Р С•Р С”Р В°", "Hides player nickname");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ РЎРѓРЎвЂљР В°РЎвЂљРЎС“РЎРѓ Р Р† Discord", "Shows status in Discord");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ Р С‘Р Р…РЎвЂћР С•РЎР‚Р СР В°РЎвЂ Р С‘РЎР‹ Р С• Р ВµР Т‘Р Вµ (Р В·Р С•Р В»Р С•РЎвЂљРЎвЂ№Р Вµ РЎРЏР В±Р В»Р С•Р С”Р С‘)", "Shows food info (golden apples)");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ РЎС“Р Р†Р ВµР Т‘Р С•Р СР В»Р ВµР Р…Р С‘РЎРЏ Р Р…Р В° РЎРЊР С”РЎР‚Р В°Р Р…Р Вµ", "Shows on-screen notifications");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р В°Р ВµРЎвЂљ РЎРѓР Р†Р С•Р в„– Р Р…Р С‘Р С”Р Р…Р ВµР в„–Р С Р С—РЎР‚Р С‘ Р Р†Р С‘Р Т‘Р Вµ Р С•РЎвЂљ РЎвЂљРЎР‚Р ВµРЎвЂљРЎРЉР ВµР С–Р С• Р В»Р С‘РЎвЂ Р В°", "Shows your nickname in third-person view");
        RU_TO_EN.put("Р С’Р Р…Р С‘Р СР В°РЎвЂ Р С‘РЎРЏ Р С—Р С•Р Т‘Р Р…РЎРЏРЎвЂљР С‘РЎРЏ РЎР‚РЎС“Р С”", "Hand raise animation");
        RU_TO_EN.put("Р С›РЎРѓРЎвЂљР В°Р Р†Р В»РЎРЏР ВµРЎвЂљ Р С”РЎР‚Р В°РЎРѓР С‘Р Р†РЎвЂ№Р в„– РЎРѓР В»Р ВµР Т‘ Р В·Р В° Р С‘Р С–РЎР‚Р С•Р С”Р В°Р СР С‘", "Leaves a nice trail behind players");
        RU_TO_EN.put("Р РЋР С—Р В°Р Р†Р Р…Р С‘РЎвЂљ РЎвЂћР ВµР в„–Р С”Р С•Р Р†Р С•Р С–Р С• Р С‘Р С–РЎР‚Р С•Р С”Р В° Р Т‘Р В»РЎРЏ РЎвЂљР ВµРЎРѓРЎвЂљР С•Р Р†", "Spawns a fake player for testing");
        RU_TO_EN.put("Р РЋР С—Р В°Р Р†Р Р…Р С‘РЎвЂљ РЎвЂћР ВµР в„–Р С”Р С•Р Р†Р С•Р С–Р С• Р С‘Р С–РЎР‚Р С•Р С”Р В°", "Spawns a fake player");
        RU_TO_EN.put("РЎРѓР С—Р В°Р Р†Р Р…Р С‘РЎвЂљ РЎвЂћР ВµР в„–Р С”Р С•Р Р†Р С•Р С–Р С• Р С‘Р С–РЎР‚Р С•Р С”Р В°", "Spawns a fake player");
        RU_TO_EN.put("Р РЋР Р†Р С•Р В±Р С•Р Т‘Р Р…Р В°РЎРЏ Р С”Р В°Р СР ВµРЎР‚Р В° (Р С”Р В°Р С” Р Р† F5) Р С—РЎР‚Р С‘ РЎС“Р Т‘Р ВµРЎР‚Р В¶Р В°Р Р…Р С‘Р С‘ Р С”Р В»Р В°Р Р†Р С‘РЎв‚¬Р С‘", "Free camera (like F5) while holding a key");
        RU_TO_EN.put("Р В Р С‘РЎРѓРЎС“Р ВµРЎвЂљ РЎвЂљРЎР‚Р В°Р ВµР С”РЎвЂљР С•РЎР‚Р С‘РЎР‹ Р С—Р С•Р В»РЎвЂРЎвЂљР В° РЎРѓР Р…Р В°РЎР‚РЎРЏР Т‘Р С•Р Р†", "Draws projectile trajectory");
        RU_TO_EN.put("Р СџР С•Р СР С•РЎвЂ°Р Р…Р С‘Р С” Р Т‘Р В»РЎРЏ FunTime", "FunTime helper");
        RU_TO_EN.put("РЎвЂљРЎС“Р СР В°Р Р… Р Р…Р Вµ РЎР‚Р В°Р В±Р С•РЎвЂљР В°Р ВµРЎвЂљ", "Fog not working");
        RU_TO_EN.put("Р РЋР Р†Р ВµРЎвЂљР В»РЎРЏРЎвЂЎР С”Р С‘ Р Р†РЎвЂ№Р В»Р ВµРЎвЂљР В°РЎР‹РЎвЂљ Р С—РЎР‚Р С‘ РЎС“Р Т‘Р В°РЎР‚Р Вµ", "Fireflies appear on hit");
        RU_TO_EN.put("Р С›РЎРѓРЎвЂљР В°Р Р†Р В»РЎРЏР ВµРЎвЂљ РЎРѓРЎвЂљР ВµР С”Р В»РЎРЏР Р…Р Р…РЎС“РЎР‹ Р С”Р С•Р С—Р С‘РЎР‹ Р С‘Р С–РЎР‚Р С•Р С”Р В°", "Leaves a glass copy of the player");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р Вµ РЎвЂ¦Р С‘РЎвЂљР В±Р С•Р С”РЎРѓРЎвЂ№ РЎРѓРЎС“РЎвЂ°Р Р…Р С•РЎРѓРЎвЂљР ВµР в„–", "Custom entity hitboxes");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р В° Р В±Р В»Р С•Р С”Р В°", "Block highlight");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р Вµ Р С—Р В°РЎР‚РЎвЂљР С‘Р С”Р В»РЎвЂ№", "Custom particles");
        RU_TO_EN.put("Р РЋРЎвЂљР В°Р Р†Р С‘РЎвЂљ Р СР ВµРЎвЂљР С”РЎС“ Р Р† РЎвЂљР С•РЎвЂЎР С”Р Вµ Р Р†Р В·Р С–Р В»РЎРЏР Т‘Р В°", "Places a marker at the look point");
        RU_TO_EN.put("Р СџР С•Р СР С•РЎвЂ°Р Р…Р С‘Р С” Р Т‘Р В»РЎРЏ Р В°РЎС“Р С”РЎвЂ Р С‘Р С•Р Р…Р В°", "Auction helper");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р в„– РЎРѓР С”Р С•РЎР‚Р В±Р С•РЎР‚Р Т‘", "Custom scoreboard");
        RU_TO_EN.put("Р СњР В°РЎРѓРЎвЂљРЎР‚Р С•Р в„–Р С”Р В° Р С•РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р ВµР Р…Р С‘РЎРЏ РЎР‚РЎС“Р С” (Р В·Р В°Р В»Р С‘Р Р†Р С”Р В°)", "Hand display settings (fill)");
        RU_TO_EN.put("Р СњР В°РЎРѓРЎвЂљРЎР‚Р С•Р в„–Р С”Р В° Р С•РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р ВµР Р…Р С‘РЎРЏ РЎР‚РЎС“Р С”", "Hand display settings");
        RU_TO_EN.put("Р \u0098Р В·Р СР ВµР Р…РЎРЏР ВµРЎвЂљ Р Р†РЎР‚Р ВµР СРЎРЏ РЎРѓРЎС“РЎвЂљР С•Р С” Р Р…Р Вµ РЎР‚Р В°Р В±Р С•РЎвЂљР В°Р ВµРЎвЂљ", "Changes time of day (not working)");
        RU_TO_EN.put("Р \u0098Р В·Р СР ВµР Р…РЎРЏР ВµРЎвЂљ РЎРѓР С•Р С•РЎвЂљР Р…Р С•РЎв‚¬Р ВµР Р…Р С‘Р Вµ РЎРѓРЎвЂљР С•РЎР‚Р С•Р Р… РЎРЊР С”РЎР‚Р В°Р Р…Р В°", "Changes screen aspect ratio");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р в„– Р С—РЎР‚Р С‘РЎвЂ Р ВµР В»", "Custom crosshair");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р С•РЎвЂљР Р†РЎР‚Р В°РЎвЂ°Р В°Р ВµРЎвЂљ Р С‘РЎРѓР С—Р С•Р В»РЎРЉР В·Р С•Р Р†Р В°Р Р…Р С‘Р Вµ CapsLock", "Prevents using CapsLock");
        RU_TO_EN.put("Р СњР Вµ Р С—Р С•Р В·Р Р†Р С•Р В»РЎРЏР ВµРЎвЂљ Р С—Р С‘РЎРѓР В°РЎвЂљРЎРЉ Р С”Р В°Р С—РЎРѓР С•Р С", "Prevents writing in caps");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р В·Р В°РЎвЂ¦Р С•Р Т‘Р С‘РЎвЂљ Р Р…Р В° РЎР‚Р ВµР В¶Р С‘Р СРЎвЂ№", "Automatically joins modes");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ РЎР‚Р ВµР С–Р С‘РЎРѓРЎвЂљРЎР‚Р С‘РЎР‚РЎС“Р ВµРЎвЂљРЎРѓРЎРЏ Р С‘ Р В»Р С•Р С–Р С‘Р Р…Р С‘РЎвЂљРЎРѓРЎРЏ", "Automatically registers and logs in");
        RU_TO_EN.put("Р СџР В°РЎР‚Р С•Р В»РЎРЉ", "Password");
        RU_TO_EN.put("Р вЂњРЎР‚Р С‘РЎвЂћ", "Grief");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ РЎС“Р Р†Р ВµР Т‘Р С•Р СР В»Р ВµР Р…Р С‘РЎРЏ", "Shows notifications");
        RU_TO_EN.put(
            "Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р Р†РЎвЂ№РЎвЂ¦Р С•Р Т‘Р С‘РЎвЂљ РЎРѓ РЎРѓР ВµРЎР‚Р Р†Р ВµРЎР‚Р В° Р С—РЎР‚Р С‘ Р Р…Р С‘Р В·Р С”Р С•Р С Р В·Р Т‘Р С•РЎР‚Р С•Р Р†РЎРЉР Вµ", "Automatically leaves server on low health"
        );
        RU_TO_EN.put("Р вЂќР ВµРЎвЂљР ВµР С”РЎвЂљР С‘РЎвЂљ Р С‘Р С–РЎР‚Р С•Р С”Р С•Р Р† Р Р† РЎвЂљР В°Р В±Р Вµ", "Detects players in tab");
        RU_TO_EN.put("Р вЂ™Р С‘Р В·РЎС“Р В°Р В»РЎРЉР Р…РЎвЂ№Р в„– РЎРЊРЎвЂћРЎвЂћР ВµР С”РЎвЂљ Р С—РЎР‚Р С‘ Р Р…Р С‘Р В·Р С”Р С•Р С Р В·Р Т‘Р С•РЎР‚Р С•Р Р†РЎРЉР Вµ", "Visual effect at low health");
        RU_TO_EN.put("Р С›РЎвЂљР С”Р В»РЎР‹РЎвЂЎР В°Р ВµРЎвЂљ РЎР‚Р ВµР Р…Р Т‘Р ВµРЎР‚ Р С•Р С—РЎР‚Р ВµР Т‘Р ВµР В»Р ВµР Р…Р Р…РЎвЂ№РЎвЂ¦ РЎРЊР В»Р ВµР СР ВµР Р…РЎвЂљР С•Р Р†", "Disables rendering of certain elements");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р С—Р С‘РЎв‚¬Р ВµРЎвЂљ GG Р С—Р С•РЎРѓР В»Р Вµ Р С‘Р С–РЎР‚РЎвЂ№", "Automatically sends GG after game");
        RU_TO_EN.put("Р СџРЎР‚Р С•Р С‘Р С–РЎР‚РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ Р В·Р Р†РЎС“Р С”Р С‘ Р С—РЎР‚Р С‘ Р Р…Р В°Р В¶Р В°РЎвЂљР С‘Р С‘ Р С”Р В»Р В°Р Р†Р С‘РЎв‚¬", "Plays sounds on key presses");
        RU_TO_EN.put("Р В Р ВµР В¶Р С‘Р С", "Mode");
        RU_TO_EN.put("Р Р‡", "Me");
        RU_TO_EN.put("Р \u0098Р С–РЎР‚Р С•Р С”Р С‘", "Players");
        RU_TO_EN.put("Р РЋР Р†Р С•Р в„– РЎвЂ Р Р†Р ВµРЎвЂљ", "Custom color");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ", "Color");
        RU_TO_EN.put("Р С™Р С•РЎР‚Р С•Р Р…Р В°", "Crown");
        RU_TO_EN.put("Р вЂќРЎС“РЎвЂ¦Р С‘", "Spirits");
        RU_TO_EN.put("Р вЂќР С‘РЎРѓРЎвЂљР В°Р Р…РЎвЂ Р С‘РЎРЏ", "Distance");
        RU_TO_EN.put("Р вЂ™РЎвЂ№РЎРѓР С•РЎвЂљР В°", "Height");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚. Р С—Р ВµРЎР‚Р ВµРЎвЂ¦Р С•Р Т‘Р В°", "Transition speed");
        RU_TO_EN.put("Р СџР ВµРЎР‚Р ВµРЎвЂ¦Р С•Р Т‘Р С‘РЎвЂљРЎРЉ Р С” Р Т‘РЎР‚РЎС“Р С–Р С‘Р С", "Switch to others");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ Р Т‘РЎС“РЎвЂ¦Р С•Р Р†", "Spirits color");
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• Р С—РЎР‚Р С‘ Р Р…Р В°Р Р†Р С•Р Т‘Р С”Р Вµ", "Only on hover");
        RU_TO_EN.put("Р вЂРЎР‚Р С•Р Р…РЎРЏ", "Armor");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р СР ВµРЎвЂљРЎвЂ№", "Items");
        RU_TO_EN.put("Р РЋР Р†Р С•Р в„– РЎвЂ Р Р†Р ВµРЎвЂљ HP", "Custom HP color");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ HP", "HP color");
        RU_TO_EN.put("Р С™РЎР‚Р В°РЎРѓР С‘РЎвЂљРЎРЉ Р С‘Р С”Р С•Р Р…Р С”РЎС“ Р С—РЎР‚Р С‘ РЎС“Р Т‘Р В°РЎР‚Р Вµ", "Tint icon on hit");
        RU_TO_EN.put("Р РЋР Р†Р С•Р в„– РЎвЂ Р Р†Р ВµРЎвЂљ РЎС“Р Т‘Р В°РЎР‚Р В°", "Custom hit color");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ РЎС“Р Т‘Р В°РЎР‚Р В°", "Hit color");
        RU_TO_EN.put("Р вЂєР С‘РЎвЂ Р С•", "Face");
        RU_TO_EN.put("Р С™Р Р†Р В°Р Т‘РЎР‚Р В°РЎвЂљ", "Square");
        RU_TO_EN.put("Р С™РЎР‚РЎС“Р С–", "Circle");
        RU_TO_EN.put("Р РЋРЎвЂљР С‘Р В»РЎРЉ", "Style");
        RU_TO_EN.put("Р РЋР С•РЎР‚РЎвЂљР С‘РЎР‚Р С•Р Р†Р С”Р В°", "Sorting");
        RU_TO_EN.put("Р СћР В°РЎР‚Р С–Р ВµРЎвЂљ", "Target");
        RU_TO_EN.put("Р вЂќРЎС“Р ВµР В»Р С‘", "Duels");
        RU_TO_EN.put("Р СљР С•Р В±РЎвЂ№", "Mobs");
        RU_TO_EN.put("Р вЂ“Р С‘Р Р†Р С•РЎвЂљР Р…РЎвЂ№Р Вµ", "Animals");
        RU_TO_EN.put("Р СћР С‘Р С—", "Type");
        RU_TO_EN.put("Р В Р С•Р СР В±", "Diamond");
        RU_TO_EN.put("Р СџРЎР‚Р С‘Р В·РЎР‚Р В°Р С”Р С‘", "Ghosts");
        RU_TO_EN.put("Р РЋРЎвЂљР С‘Р В»РЎРЉ Р С—РЎР‚Р С‘Р В·РЎР‚Р В°Р С”Р С•Р Р†", "Ghost style");
        RU_TO_EN.put("Р РЃР С‘РЎР‚Р С‘Р Р…Р В°", "Width");
        RU_TO_EN.put("Р вЂќР В»Р С‘Р Р…Р В°", "Length");
        RU_TO_EN.put("Р С™Р С•Р В»-Р Р†Р С• Р С—РЎР‚Р С‘Р В·РЎР‚Р В°Р С”Р С•Р Р†", "Ghost count");
        RU_TO_EN.put("Р СџРЎР‚Р С‘ Р Р…Р В°Р Р†Р С•Р Т‘Р С”Р Вµ", "On hover");
        RU_TO_EN.put("Р СљР ВµР Р…РЎРЏРЎвЂљРЎРЉ Р С—РЎР‚Р С‘ РЎС“Р Т‘Р В°РЎР‚Р Вµ", "Change on hit");
        RU_TO_EN.put("Р СљР ВµР Р…РЎРЏРЎвЂљРЎРЉ Р Р…Р В°", "Change to");
        RU_TO_EN.put("Р РЋРЎвЂљР В°Р Р…Р Т‘Р В°РЎР‚РЎвЂљ", "Standard");
        RU_TO_EN.put("Р вЂ™Р В·Р СР В°РЎвЂ¦", "Swing");
        RU_TO_EN.put("Р вЂ™Р В·Р СР В°РЎвЂ¦ 2", "Swing 2");
        RU_TO_EN.put("Р РЋР Т‘Р Р†Р С‘Р С–", "Shift");
        RU_TO_EN.put("Р вЂєР С•Р СР В°Р Р…Р С‘Р Вµ", "Break");
        RU_TO_EN.put("Р вЂ™РЎвЂ№Р С—Р В°Р Т‘", "Thrust");
        RU_TO_EN.put("Р С™Р С•Р С—РЎРЉРЎвЂ", "Spear");
        RU_TO_EN.put("Р вЂ™Р Р…Р С‘Р В·", "Down");
        RU_TO_EN.put("Р вЂ“Р ВµР В»Р Вµ", "Jelly");
        RU_TO_EN.put("Р СћРЎР‚РЎРЏРЎРѓР С”Р В°", "Shake");
        RU_TO_EN.put("Р СџР ВµРЎР‚Р ВµР СР ВµРЎвЂ°Р ВµР Р…Р С‘Р Вµ", "Translation");
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• РЎРѓ Р С”Р С‘Р В»Р В»Р С”Р С•Р в„–", "Only with Kill Seraphim");
        RU_TO_EN.put("Р СџР С•Р Р†Р С•РЎР‚Р С•РЎвЂљ", "Rotation");
        RU_TO_EN.put("Р РЋР С‘Р В»Р В° Р Р…Р В°Р С”Р В»Р С•Р Р…Р В°", "Tilt strength");
        RU_TO_EN.put("Р вЂ”Р Р…Р В°РЎвЂЎР ВµР Р…Р С‘Р Вµ Р Р…Р В°Р С”Р В»Р С•Р Р…Р В°", "Tilt value");
        RU_TO_EN.put("Р С’Р в„–РЎвЂљР ВµР С 360", "Item 360");
        RU_TO_EN.put("Р вЂ™РЎР‚Р ВµР СРЎРЏ Р В¶Р С‘Р В·Р Р…Р С‘", "Lifetime");
        RU_TO_EN.put("Р вЂќР В°Р В»РЎРЉР Р…Р С•РЎРѓРЎвЂљРЎРЉ (Pizdec)", "Range (Pizdec)");
        RU_TO_EN.put("Р вЂ”Р В°Р В»Р С‘Р Р†Р С”Р В°", "Fill");
        RU_TO_EN.put("Р вЂР В»РЎР‹РЎР‚", "Blur");
        RU_TO_EN.put("Р РЋРЎвЂљР ВµР С”Р В»РЎРЏР Р…Р Р…РЎвЂ№Р в„–", "Glass");
        RU_TO_EN.put("Р С›РЎвЂљРЎвЂљР ВµР Р…Р С•Р С” Р В±Р В»РЎР‹РЎР‚Р В°", "Blur Tint");
        RU_TO_EN.put("Р РЋР Р†Р ВµРЎвЂЎР ВµР Р…Р С‘Р Вµ", "Glow");
        RU_TO_EN.put("Р вЂ”Р ВµР В»РЎРЉРЎРЏ", "Potions");
        RU_TO_EN.put("Р РЋР Р†Р ВµРЎР‚РЎвЂ¦РЎС“", "Top");
        RU_TO_EN.put("Р РЋР Р…Р С‘Р В·РЎС“", "Bottom");
        RU_TO_EN.put("Р РЋР В»Р ВµР Р†Р В°", "Left");
        RU_TO_EN.put("Р С›РЎвЂљРЎРѓР В»Р ВµР В¶Р С‘Р Р†Р В°Р ВµРЎвЂљ Р С—Р С•РЎвЂљР ВµРЎР‚РЎР‹ РЎвЂљР С•РЎвЂљР ВµР СР В° Р С‘Р С–РЎР‚Р С•Р С”Р В°Р СР С‘", "Tracks when players lose a totem");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘Р С—РЎР‚Р С•РЎРѓР СР С•РЎвЂљРЎР‚ РЎв‚¬Р В°Р В»Р С”Р ВµРЎР‚Р С•Р Р†", "Shulker box contents preview");
        RU_TO_EN.put(
            "Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р С—Р С‘РЎв‚¬Р ВµРЎвЂљ РЎРѓР С•Р С•Р В±РЎвЂ°Р ВµР Р…Р С‘РЎРЏ Р С—Р С•РЎРѓР В»Р Вµ РЎС“Р В±Р С‘Р в„–РЎРѓРЎвЂљР Р†Р В° Р С‘/Р С‘Р В»Р С‘ Р С—Р С• РЎвЂљР В°Р в„–Р СР ВµРЎР‚РЎС“",
            "Auto chat after kills and/or on a timer"
        );
        RU_TO_EN.put("Р \u00adРЎвЂћРЎвЂћР ВµР С”РЎвЂљРЎвЂ№ Р С—РЎР‚Р С‘ РЎС“Р В±Р С‘Р в„–РЎРѓРЎвЂљР Р†Р Вµ РЎРѓРЎС“РЎвЂ°Р Р…Р С•РЎРѓРЎвЂљР С‘", "Effects when you kill an entity");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ РЎР‚Р В°Р Т‘Р С‘РЎС“РЎРѓ РЎС“Р Т‘Р В°РЎР‚Р В° Р Р†Р С•Р С”РЎР‚РЎС“Р С– Р С‘Р С–РЎР‚Р С•Р С”Р В°", "Shows attack reach around the player");
        RU_TO_EN.put("Р РЋРЎвЂЎРЎвЂРЎвЂљ Р С—Р С•Р С—Р В°Р Т‘Р В°Р Р…Р С‘Р в„– Р С—Р С• Р С‘Р С–РЎР‚Р С•Р С”Р В°Р С Р Р…Р В°Р Т‘ Р С–Р С•Р В»Р С•Р Р†Р С•Р в„–", "Hit counter above players");
        RU_TO_EN.put("Р Р€Р В»РЎС“РЎвЂЎРЎв‚¬Р ВµР Р…Р С‘РЎРЏ РЎвЂЎР В°РЎвЂљР В°: Р В°Р Р…РЎвЂљР С‘-РЎРѓР С—Р В°Р С Р С‘ Р С‘РЎРѓРЎвЂљР С•РЎР‚Р С‘РЎРЏ", "Chat tweaks: anti-spam and history");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р Р…Р В°Р В¶Р С‘Р СР В°Р ВµРЎвЂљ Shift Р С—РЎР‚Р С‘ РЎС“Р Т‘Р В°РЎР‚Р Вµ Р С—Р С• Р С‘Р С–РЎР‚Р С•Р С”РЎС“", "Auto sneak when hitting a player");
        RU_TO_EN.put("Р вЂРЎвЂ№РЎРѓРЎвЂљРЎР‚Р С•Р Вµ Р С‘РЎРѓР С—Р С•Р В»РЎРЉР В·Р С•Р Р†Р В°Р Р…Р С‘Р Вµ Р С—РЎС“Р В·РЎвЂ№РЎР‚РЎРЉР С”Р С•Р Р† Р С•Р С—РЎвЂ№РЎвЂљР В°", "Faster XP bottle use");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘Р в„– РЎРѓР С—РЎР‚Р С‘Р Р…РЎвЂљ", "Automatic sprint");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° РЎР‚Р ВµР В¶Р С‘Р СР В° Р Р† Р С”Р С•Р Р…РЎвЂљР ВµР в„–Р Р…Р ВµРЎР‚Р В°РЎвЂ¦", "Mode button in containers");
        RU_TO_EN.put("Р вЂ”Р В°РЎвЂ°Р С‘РЎвЂљР В° Р С•РЎвЂљ Р Р†РЎвЂ№РЎвЂ¦Р С•Р Т‘Р В° Р С‘ Р С”Р С•Р СР В°Р Р…Р Т‘ Р Р† PVP", "Blocks risky commands / disconnect in PVP");
        RU_TO_EN.put("Р РЋР Р†Р С•Р В±Р С•Р Т‘Р Р…Р В°РЎРЏ Р С”Р В°Р СР ВµРЎР‚Р В° Р С—РЎР‚Р С‘ РЎС“Р Т‘Р ВµРЎР‚Р В¶Р В°Р Р…Р С‘Р С‘ Р С”Р В»Р В°Р Р†Р С‘РЎв‚¬Р С‘", "Free camera while holding a key");
        RU_TO_EN.put("Р СџРЎР‚Р С‘Р В±Р В»Р С‘Р В¶Р ВµР Р…Р С‘Р Вµ Р С”Р В°Р СР ВµРЎР‚РЎвЂ№", "Camera zoom");
        RU_TO_EN.put("Р СџР В»Р В°Р Р†Р Р…РЎвЂ№Р Вµ Р В°Р Р…Р С‘Р СР В°РЎвЂ Р С‘Р С‘ Р С‘Р Р…РЎвЂљР ВµРЎР‚РЎвЂћР ВµР в„–РЎРѓР В°", "Smooth UI animations");
        RU_TO_EN.put("Р Р€Р Р†Р ВµР Т‘Р С•Р СР В»Р ВµР Р…Р С‘Р Вµ Р С• Р Р…Р С‘Р В·Р С”Р С•Р в„– Р С—РЎР‚Р С•РЎвЂЎР Р…Р С•РЎРѓРЎвЂљР С‘ Р В±РЎР‚Р С•Р Р…Р С‘", "Low armor durability alert");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р В° Р С‘ РЎС“Р Р†Р ВµР В»Р С‘РЎвЂЎР ВµР Р…Р С‘Р Вµ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљР С•Р Р†", "Item highlight and scale");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р в„– РЎвЂ Р Р†Р ВµРЎвЂљ РЎвЂ¦Р С‘РЎвЂљР В±Р С•Р С”РЎРѓР С•Р Р†", "Custom hitbox colors");
        RU_TO_EN.put("Р СљР В°Р С”РЎРѓР С‘Р СР В°Р В»РЎРЉР Р…Р В°РЎРЏ РЎРЏРЎР‚Р С”Р С•РЎРѓРЎвЂљРЎРЉ", "Maximum brightness");
        RU_TO_EN.put("Р СџР В»Р В°РЎвЂ° РЎРѓ Р В»Р С•Р С–Р С•РЎвЂљР С‘Р С—Р С•Р С Seraphim", "Cape with Seraphim logo");
        RU_TO_EN.put("Р \u0098Р В·Р СР ВµР Р…РЎРЏР ВµРЎвЂљ Р Р†РЎР‚Р ВµР СРЎРЏ РЎРѓРЎС“РЎвЂљР С•Р С”", "Changes time of day");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р в„– РЎвЂљРЎС“Р СР В°Р Р…", "Custom fog");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р В°РЎРЏ Р С—Р ВµРЎР‚Р ВµР С—РЎР‚Р С•Р Т‘Р В°Р В¶Р В° Р Р…Р В° Р В°РЎС“Р С”РЎвЂ Р С‘Р С•Р Р…Р Вµ", "Auction house auto relist");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ Р С—Р С•РЎРѓР В»Р Вµ РЎС“Р В±Р С‘Р в„–РЎРѓРЎвЂљР Р†Р В°: ", "Message after kill: ");
        RU_TO_EN.put("67", "Sticker / emote overlay");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р В°Р ВµРЎвЂљ РЎРѓР Р†Р С•Р в„– Р Р…Р С‘Р С”Р Р…Р ВµР в„–Р С Р С•РЎвЂљ 3 Р В»Р С‘РЎвЂ Р В°", "Shows your nickname in third person");
        RU_TO_EN.put("Р С™Р В°РЎРѓРЎвЂљР С•Р СР Р…РЎвЂ№Р Вµ Р В·Р Р†РЎС“Р С”Р С‘", "Custom sounds");
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• Р В·Р В°РЎвЂЎР В°РЎР‚. РЎвЂљР С•РЎвЂљР ВµР СРЎвЂ№", "Enchanted totems only");
        RU_TO_EN.put("Р вЂ”Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”Р В°", "Delay");
        RU_TO_EN.put("Р СћР В°Р В±", "Tab");
        RU_TO_EN.put("Р РЋР СР ВµР Р…Р В° Р С—Р ВµРЎР‚РЎРѓР С—Р ВµР С”РЎвЂљР С‘Р Р†РЎвЂ№", "Perspective change");
        RU_TO_EN.put("Р С›РЎвЂљР С”РЎР‚РЎвЂ№РЎвЂљР С‘Р Вµ Р С‘Р Р…Р Р†Р ВµР Р…РЎвЂљР В°РЎР‚РЎРЏ", "Opening inventory");
        RU_TO_EN.put("Р вЂ”РЎС“Р С", "Zoom");
        RU_TO_EN.put("Р РЋР СР ВµР Р…Р В° РЎРѓР В»Р С•РЎвЂљР С•Р Р†", "Hotbar swap");
        RU_TO_EN.put("Р СџР С•РЎР‚Р С•Р С– (%)", "Threshold (%)");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ %", "Show %");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ РЎв‚¬Р ВµР в„–Р Т‘Р ВµРЎР‚Р В°", "Shader speed");
        RU_TO_EN.put("Р С™Р С•РЎРѓР СР С•РЎРѓ", "Space");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ 1", "Color 1");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ 2", "Color 2");
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• РЎРЏ", "Only me");
        RU_TO_EN.put("Р вЂР В»РЎР‹РЎР‚ Р С—Р В°Р Р…Р ВµР В»Р ВµР в„–", "Panel blur");
        RU_TO_EN.put("Р вЂР В»РЎР‹РЎР‚ РЎвЂћР С•Р Р…Р В°", "Background blur");
        RU_TO_EN.put("Р СџРЎР‚Р С•Р В·РЎР‚Р В°РЎвЂЎР Р…Р С•РЎРѓРЎвЂљРЎРЉ GUI", "GUI opacity");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ Р В°Р Р…Р С‘Р СР В°РЎвЂ Р С‘Р в„–", "Animation speed");
        RU_TO_EN.put("Р С›Р В±Р Р†Р С•Р Т‘Р С”Р В° Р СР С•Р Т‘РЎС“Р В»Р ВµР в„–", "Module outline");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ Р С•Р В±Р Р†Р С•Р Т‘Р С”Р С‘", "Outline color");
        RU_TO_EN.put("Р С›Р В±Р Р†Р С•Р Т‘Р С”Р В°", "Outline");
        RU_TO_EN.put("Р вЂ”Р Р†РЎС“Р С”", "Sound");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚. Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ", "Rotation speed");
        RU_TO_EN.put("Р РЋР С”РЎР‚РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р СР С•Р С‘ Р С—Р С•Р С—Р В°Р Т‘Р В°Р Р…Р С‘РЎРЏ", "Hide my hits");
        RU_TO_EN.put("Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р СР С•Р С‘ Р С—Р С•Р С—Р В°Р Т‘Р В°Р Р…Р С‘РЎРЏ", "Show my hits");
        RU_TO_EN.put("Р РЋР С”РЎР‚РЎвЂ№Р Р†Р В°РЎвЂљРЎРЉ Р ВµРЎРѓР В»Р С‘ Р Р…Р ВµРЎвЂљРЎС“ Р С—Р С•Р С—Р В°Р Т‘Р В°Р Р…Р С‘Р в„–", "Hide when no hits");
        RU_TO_EN.put("Р РЋР В±РЎР‚Р С•РЎРѓР С‘РЎвЂљРЎРЉ РЎРѓРЎвЂљР В°РЎвЂљР С‘РЎРѓРЎвЂљР С‘Р С”РЎС“: ", "Reset stats: ");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р В°РЎвЂљРЎРЉ Р Р…Р В° Р Т‘РЎР‚РЎС“Р С–Р С‘РЎвЂ¦", "Show on others");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р В°РЎвЂљРЎРЉ Р Р…Р В°:", "Show on:");
        RU_TO_EN.put("Р СџР В»Р ВµР ВµРЎР‚ Р Р†Р С• Р Р†РЎРѓР ВµРЎвЂ¦ Р СР ВµР Р…РЎР‹", "Player in all menus");
        RU_TO_EN.put("Р РЋР С‘Р В»Р В° Р С—Р С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р С‘", "Glow strength");
        RU_TO_EN.put("Р СџР В°РЎС“Р В·Р В°/Р СџР В»Р ВµР в„–", "Pause/Play");
        RU_TO_EN.put("Р СџРЎР‚Р ВµР Т‘. РЎвЂљРЎР‚Р ВµР С”", "Prev. track");
        RU_TO_EN.put("Р РЋР В»Р ВµР Т‘. РЎвЂљРЎР‚Р ВµР С”", "Next track");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р В° Р Р† Р С‘Р Р…Р Р†Р ВµР Р…РЎвЂљР В°РЎР‚Р Вµ", "Inventory highlight");
        RU_TO_EN.put("Р Р€Р Р†Р ВµР В»Р С‘РЎвЂЎР ВµР Р…Р С‘Р Вµ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљР С•Р Р†", "Item scale");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р В° РЎРѓР В»Р С•РЎвЂљР С•Р Р†", "Slot highlight");
        RU_TO_EN.put("Р вЂєР С•Р С–Р С‘Р С”Р В°", "Logic");
        RU_TO_EN.put("Р В Р В°Р В·Р СР ВµРЎР‚ Р С”РЎР‚РЎС“Р С–Р В°", "Circle size");
        RU_TO_EN.put("Р СљР С•Р В»Р Р…Р С‘РЎРЏ", "Lightning");
        RU_TO_EN.put("Р В Р В°Р В·РЎР‚РЎС“РЎв‚¬Р ВµР Р…Р С‘Р Вµ", "Shatter");
        RU_TO_EN.put("Р В Р В°Р В·РЎР‚РЎС“РЎв‚¬Р ВµР Р…Р С‘РЎРЏ", "Shatter");
        RU_TO_EN.put("Р Р€РЎвЂ¦Р С•Р Т‘ Р С—Р С•Р Т‘ Р В·Р ВµР СР В»РЎР‹", "Sink underground");
        RU_TO_EN.put("Р СџР В°РЎР‚РЎвЂљР С‘Р С”Р В»РЎвЂ№", "Particles");
        RU_TO_EN.put("Р вЂєР С•Р С–Р С‘Р С”Р В° Р С—Р С•Р В»РЎвЂРЎвЂљР В°", "Flight logic");
        RU_TO_EN.put("Р РЋР Р†Р С•Р В±Р С•Р Т‘Р Р…РЎвЂ№Р в„– Р С—Р С•Р В»РЎвЂРЎвЂљ", "Free flight");
        RU_TO_EN.put("Р вЂ™Р В·Р В»РЎвЂРЎвЂљ", "Takeoff");
        RU_TO_EN.put("Р СџР В°Р Т‘Р ВµР Р…Р С‘Р Вµ", "Fall");
        RU_TO_EN.put("Р РЋР С‘Р В»Р В° РЎРѓР Р†Р ВµРЎвЂЎР ВµР Р…Р С‘РЎРЏ", "Glow strength");
        RU_TO_EN.put("Р \u00adР Р…Р Т‘Р ВµРЎР‚ Р СџРЎвЂРЎР‚Р В»", "Ender Pearl");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р С—РЎР‚Р С•РЎРѓР СР С•РЎвЂљРЎР‚Р В°", "Peek key");
        RU_TO_EN.put("Р СћР С‘Р С— Р Р†Р В·Р СР В°РЎвЂ¦Р В°", "Swing type");
        RU_TO_EN.put("Р РЋР С‘Р В»Р В° Р Р†Р В·Р СР В°РЎвЂ¦Р В°", "Swing strength");
        RU_TO_EN.put("Р вЂќР В»Р С‘РЎвЂљР ВµР В»РЎРЉР Р…Р С•РЎРѓРЎвЂљРЎРЉ Р Р†Р В·Р СР В°РЎвЂ¦Р В°", "Swing duration");
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• Р С—РЎР‚Р С‘ Р Р†Р В·Р СР В°РЎвЂ¦Р Вµ", "Only while swinging");
        RU_TO_EN.put("Р С™РЎР‚Р С‘РЎРѓРЎвЂљР В°Р В»Р В»РЎвЂ№", "Crystals");
        RU_TO_EN.put("Р С™Р С•Р В»Р С‘РЎвЂЎР ВµРЎРѓРЎвЂљР Р†Р С• Р С”РЎР‚Р С‘РЎРѓРЎвЂљР В°Р В»Р В»Р С•Р Р†", "Crystal count");
        RU_TO_EN.put("Р С™Р Р†Р В°Р Т‘РЎР‚Р В°РЎвЂљ 2", "Square 2");
        RU_TO_EN.put("Р В§Р ВµРЎР‚Р ВµР С—", "Skull");
        RU_TO_EN.put("Р вЂР С‘Р Р…Р Т‘", "Bind");
        RU_TO_EN.put("Р С™Р С•Р С•РЎР‚Р Т‘Р С‘Р Р…Р В°РЎвЂљР В° X", "X coordinate");
        RU_TO_EN.put("Р С™Р С•Р С•РЎР‚Р Т‘Р С‘Р Р…Р В°РЎвЂљР В° Y", "Y coordinate");
        RU_TO_EN.put("Р С™Р С•Р С•РЎР‚Р Т‘Р С‘Р Р…Р В°РЎвЂљР В° Z", "Z coordinate");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ", "Text");
        RU_TO_EN.put("Р С’Р Р…РЎвЂљР С‘-Р РЋР С—Р В°Р С", "Anti-spam");
        RU_TO_EN.put("Р РЋР С•РЎвЂ¦РЎР‚Р В°Р Р…РЎРЏРЎвЂљРЎРЉ Р С‘РЎРѓРЎвЂљР С•РЎР‚Р С‘РЎР‹", "Keep history");
        RU_TO_EN.put("Р вЂњРЎР‚Р С•Р СР С”Р С•РЎРѓРЎвЂљРЎРЉ", "Volume");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С• Р \u0098Р Р†Р ВµР Р…РЎвЂљ", "Auto event");
        RU_TO_EN.put("Р СџР ВµРЎР‚Р ВµР Р†РЎвЂ№РЎРѓРЎвЂљР В°Р Р†Р В»Р ВµР Р…Р С‘Р Вµ", "Relisting");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р \u0098Р Р…Р Р†Р ВµРЎРѓРЎвЂљ", "Auto invest");
        RU_TO_EN.put("Р вЂ™Р Р†Р ВµР Т‘Р С‘РЎвЂљР Вµ Р С‘Р СРЎРЏ", "Enter name");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р В°Р С”РЎвЂљР С‘Р Р†Р В°РЎвЂ Р С‘Р С‘", "Activation key");
        RU_TO_EN.put("Р В Р ВµР В¶Р С‘Р С Р С•РЎвЂљР С•Р В±РЎР‚Р В°Р В¶Р ВµР Р…Р С‘РЎРЏ", "Display mode");
        RU_TO_EN.put("Р С’Р Р…Р В°РЎР‚РЎвЂ¦Р С‘РЎРЏ", "Anarchy");
        RU_TO_EN.put("Р вЂ™ Р С•РЎвЂљР Т‘Р ВµР В»РЎРЉР Р…Р С•Р С Р С•Р С”Р С•РЎв‚¬Р С”Р Вµ", "In a separate window");
        RU_TO_EN.put("Р С›Р В±РЎвЂ№РЎвЂЎР Р…РЎвЂ№Р в„–", "Normal");
        RU_TO_EN.put("Р \u00adР Р…Р Т‘Р ВµРЎР‚", "Ender");
        RU_TO_EN.put("Р СњР ВµРЎвЂљ", "None");
        RU_TO_EN.put("Р С›Р В±Р В»Р В°Р С”Р В°", "Clouds");
        RU_TO_EN.put("Р С™Р Р…РЎРЏР В·РЎРЉ", "Knyaz");
        RU_TO_EN.put("Р С›Р В±РЎвЂ№РЎвЂЎР Р…РЎвЂ№Р в„– Р С‘Р С–РЎР‚Р С•Р С”", "Regular player");
        RU_TO_EN.put("Р РЋР ВµРЎР‚Р Т‘Р ВµРЎвЂЎР С”Р С•", "Heart");
        RU_TO_EN.put("Р С™РЎР‚Р ВµРЎРѓРЎвЂљ", "Cross");
        RU_TO_EN.put("Р С™РЎС“Р В±", "Cube");
        RU_TO_EN.put("Р С›РЎвЂљР С•Р В±РЎР‚Р В°Р В·Р С‘РЎвЂљРЎРЉ: ", "Show: ");
        RU_TO_EN.put("Р С™Р В»Р С‘Р С”Р Р…Р С‘РЎвЂљР Вµ Р СџР С™Р Сљ Р Т‘Р В»РЎРЏ Р Р…Р В°РЎРѓРЎвЂљРЎР‚Р С•Р ВµР С”", "Right-click for settings");
        RU_TO_EN.put("Р СџР С™Р Сљ Р Т‘Р В»РЎРЏ Р Р…Р В°РЎРѓРЎвЂљРЎР‚Р С•Р ВµР С”", "Right-click for settings");
        RU_TO_EN.put("Р В§Р ВµРЎР‚Р Р…РЎвЂ№Р в„–", "Black");
        RU_TO_EN.put("Р В§РЎвЂРЎР‚Р Р…РЎвЂ№Р в„–", "Black");
        RU_TO_EN.put("Р›Р°РІР°", "Lava");
        RU_TO_EN.put("Р’РѕРґР°", "Water");
        RU_TO_EN.put("Р—Р°Р»РёРІРєР°", "Fill");
        RU_TO_EN.put("РЁРµР№РґРµСЂ", "Shader");
        RU_TO_EN.put("РћР±РІРѕРґРєР° Р±Р»РѕРєРѕРІ", "Block outline");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ РєРѕРЅС‚СѓСЂР°", "Outline opacity");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°С‚СЊ Р·Р°Р»РёРІРєСѓ", "Show fill");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ Р·Р°Р»РёРІРєРё", "Fill opacity");
        RU_TO_EN.put("РЎРІРѕР№ С†РІРµС‚", "Custom color");
        RU_TO_EN.put("Р¦РІРµС‚ 1", "Color 1");
        RU_TO_EN.put("Р¦РІРµС‚ 2", "Color 2");
        RU_TO_EN.put("Р“СЂР°РґРёРµРЅС‚", "Gradient");
        RU_TO_EN.put("РЈР±РёСЂР°РµС‚ Р¶РёРґРєРѕСЃС‚Рё", "Removes fluids");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ С‚Р°Р№РјРµСЂС‹ СЃС‚СЂСѓРєС‚СѓСЂ", "Shows structure timers");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ С‚Р°Р№РјРµСЂС‹ С‚СЂР°РїРѕРє", "Shows trap timers");
        RU_TO_EN.put("РўСЂР°РїРєР°", "Trap");
        RU_TO_EN.put("РџР»Р°СЃС‚", "Plast");
        RU_TO_EN.put("РќРµРёР·Р±РµР¶РЅР°СЏ С‚СЂР°РїРєР°", "Inevitable trap");
        RU_TO_EN.put("Р”СЂР°РєРѕРЅСЊСЏ Р»РѕРІСѓС€РєР°", "Dragon trap");
        RU_TO_EN.put("Р”СЂР°РєРѕРЅСЊСЏ С‚СЂР°РїРєР°", "Dragon trap");
        RU_TO_EN.put("СЃРµРєСѓРЅРґ", "seconds");
        RU_TO_EN.put("РЇСЃРЅРѕ", "Clear");
        RU_TO_EN.put("РҐРѕС‚Р±Р°СЂ", "Hotbar");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ РєСѓР»РґР°СѓРЅС‹ РІ СЃР»РѕС‚Р°С…", "Shows cooldowns in slots");
        RU_TO_EN.put("Р—Р°СЂСЏРґ РІРµС‚СЂР°", "Wind charge");
        RU_TO_EN.put("РљРѕРјР°РЅРґР° 1", "Command 1");
        RU_TO_EN.put("РљРЅРѕРїРєР° 1", "Button 1");
        RU_TO_EN.put("РљРѕРјР°РЅРґР° 2", "Command 2");
        RU_TO_EN.put("РљРЅРѕРїРєР° 2", "Button 2");
        RU_TO_EN.put("РљРѕРјР°РЅРґР° 3", "Command 3");
        RU_TO_EN.put("РљРЅРѕРїРєР° 3", "Button 3");
        RU_TO_EN.put("РљРѕРјР°РЅРґР° 4", "Command 4");
        RU_TO_EN.put("РљРЅРѕРїРєР° 4", "Button 4");
        RU_TO_EN.put("Р—Р°РїСѓСЃРєР°РµС‚ РєРѕРјР°РЅРґС‹ РїРѕ РєРЅРѕРїРєР°Рј", "Runs commands by keys");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ РїР°РЅРµР»Рё", "Panel opacity");
        RU_TO_EN.put("Logo Scale", "Logo scale");
        RU_TO_EN.put("Р вЂР ВµР В»РЎвЂ№Р в„–", "White");
        RU_TO_EN.put("Р РЋР ВµРЎР‚РЎвЂ№Р в„–", "Gray");
        RU_TO_EN.put("Р вЂќР С‘РЎРѓРЎвЂљР В°Р Р…РЎвЂ Р С‘РЎРЏ (Р С™Р С•Р Р…Р ВµРЎвЂ )", "Distance (end)");
        RU_TO_EN.put("Р РЋР С”Р С•РЎР‚Р С•РЎРѓРЎвЂљРЎРЉ Р Р†РЎР‚Р В°РЎвЂ°Р ВµР Р…Р С‘РЎРЏ", "Rotation speed");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ Р С—Р С•Р Т‘РЎРѓР Р†Р ВµРЎвЂљР С”Р С‘", "Glow color");
        RU_TO_EN.put("Р РЋР Р…Р ВµР В¶Р С‘Р Р…Р С”Р С‘", "Snowflakes");
        RU_TO_EN.put("Р \u0098Р Р…РЎвЂљР ВµРЎР‚Р Р†Р В°Р В»", "Interval");
        RU_TO_EN.put("Р В Р ВµР В¶Р С‘Р С:", "Mode:");
        RU_TO_EN.put("Р СџР С•РЎРѓР В»Р Вµ РЎС“Р В±Р С‘Р в„–РЎРѓРЎвЂљР Р†Р В°", "After kill");
        RU_TO_EN.put("Р СџР С• Р Р†РЎР‚Р ВµР СР ВµР Р…Р С‘", "On timer");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ Р С—Р С•РЎРѓР В»Р Вµ РЎС“Р В±Р С‘Р в„–РЎРѓРЎвЂљР Р†Р В°: ", "Message after kill: ");
        RU_TO_EN.put("Р В§Р В°РЎРѓРЎвЂљР С•РЎвЂљР В° Р С•РЎвЂљР С—РЎР‚Р В°Р Р†Р С”Р С‘ (Р Р† РЎРѓР ВµР С”): ", "Send interval (sec): ");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ: ", "Text: ");
        RU_TO_EN.put("Р В Р С‘РЎРѓР С•Р Р†Р В°РЎвЂљРЎРЉ РЎР‚Р В°Р Т‘Р С‘РЎС“РЎРѓ", "Draw radius");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° РЎвЂљРЎР‚Р В°Р С—Р С”Р С‘", "Trap key");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р Т‘Р ВµР В·Р С•РЎР‚Р С‘Р ВµР Р…РЎвЂљР В°РЎвЂ Р С‘Р С‘", "Disorientation key");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° РЎРЏР Р†Р Р…Р С•Р в„– Р С—РЎвЂ№Р В»Р С‘", "Blatant dust key");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р В±Р С•Р В¶РЎРЉР ВµР в„– Р В°РЎС“РЎР‚РЎвЂ№", "God key");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р С—Р В»Р В°РЎРѓРЎвЂљР В°", "Plast key");
        RU_TO_EN.put("Р СџРЎС“РЎРѓРЎвЂљР С•", "Empty");
        RU_TO_EN.put(" Р С", " m");
        RU_TO_EN.put("Р С™РЎС“Р В»Р Т‘Р В°РЎС“Р Р…РЎвЂ№", "Cooldowns");
        RU_TO_EN.put("Р РЋР С—Р С‘РЎРѓР С•Р С” РЎвЂљР ВµР С", "Theme list");
        RU_TO_EN.put("Р СњР В°РЎРѓРЎвЂљРЎР‚Р С•Р в„–Р С”Р В° РЎвЂљР ВµР С", "Theme settings");
        RU_TO_EN.put("Р СњР С•Р Р†Р В°РЎРЏ РЎвЂљР ВµР СР В°", "New theme");
        RU_TO_EN.put("Р В¦Р Р†Р ВµРЎвЂљ Р С—Р В°Р Р…Р ВµР В»Р ВµР в„–", "Panel color");
        RU_TO_EN.put("Р вЂ™Р С‘Р В·РЎС“Р В°Р В»РЎРЉР Р…РЎвЂ№Р Вµ Р СР С•Р Т‘РЎС“Р В»Р С‘", "Visual modules");
        RU_TO_EN.put("Р \u0098Р С”Р С•Р Р…Р С”Р С‘ Р Р† Р С–РЎС“Р С‘", "GUI icons");
        RU_TO_EN.put("Р \u0098Р С”Р С•Р Р…Р С”Р С‘ Р Р† РЎвЂ¦РЎС“Р Т‘Р Вµ", "HUD icons");
        RU_TO_EN.put("Р СњР В°Р В·Р Р†Р В°Р Р…Р С‘РЎРЏ Р С”Р В°РЎвЂљР ВµР С–Р С•РЎР‚Р С‘Р в„–", "Category titles");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р Р†Р С”Р В». Р СР С•Р Т‘РЎС“Р В»РЎРЏ", "Module on button");
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° Р Р†РЎвЂ№Р С”Р В». Р СР С•Р Т‘РЎС“Р В»РЎРЏ", "Module off button");
        RU_TO_EN.put("Р вЂ™Р С”Р В»РЎР‹РЎвЂЎР ВµР Р…Р Р…РЎвЂ№Р Вµ Р СР С•Р Т‘РЎС“Р В»Р С‘", "Enabled modules");
        RU_TO_EN.put("Р вЂ™РЎвЂ№Р С”Р В»РЎР‹РЎвЂЎР ВµР Р…Р Р…РЎвЂ№Р Вµ Р СР С•Р Т‘РЎС“Р В»Р С‘", "Disabled modules");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ Р Р† Р В»Р С•Р С–Р С•", "Logo text");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ Р Р† РЎвЂ¦РЎС“Р Т‘Р Вµ", "HUD list text");
        RU_TO_EN.put("Р вЂ”Р В°Р С–Р С•Р В»Р С•Р Р†Р С”Р С‘ РЎвЂ¦РЎС“Р Т‘Р В°", "HUD headers");
        RU_TO_EN.put("Р РЋР В»Р В°Р в„–Р Т‘Р ВµРЎР‚", "Slider");
        RU_TO_EN.put("Р С™РЎР‚РЎС“Р С– РЎРѓР В»Р В°Р в„–Р Т‘Р ВµРЎР‚Р В°", "Slider knob");
        RU_TO_EN.put("Р СџР С•Р Т‘РЎРѓР С”Р В°Р В·Р С”Р С‘", "Tooltips");
        RU_TO_EN.put("Р В¤Р С•Р Р… РЎвЂ¦РЎС“Р Т‘Р В°", "HUD background");
        RU_TO_EN.put("Р СћР ВµР СРЎвЂ№", "Themes");
        RU_TO_EN.put("Р СџР В»Р В°РЎРѓРЎвЂљ", "Plast");
        RU_TO_EN.put("Р СћРЎР‚Р В°Р С—Р С”Р В°", "Trap");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ РЎР‚Р ВµРЎРѓР С—Р В°Р Р†Р Р…Р С‘РЎвЂљ Р С—Р С•РЎРѓР В»Р Вµ РЎРѓР СР ВµРЎР‚РЎвЂљР С‘", "Automatically respawns after death");
        RU_TO_EN.put("Р РЋР С•Р С•Р В±РЎвЂ°Р ВµР Р…Р С‘Р Вµ Р С—Р С•РЎРѓР В»Р Вµ РЎР‚Р ВµРЎРѓР С—Р В°Р Р†Р Р…Р В°", "Respawn message");
        RU_TO_EN.put("Р СћР ВµР С”РЎРѓРЎвЂљ РЎРѓР С•Р С•Р В±РЎвЂ°Р ВµР Р…Р С‘РЎРЏ", "Message text");
        RU_TO_EN.put(
            "Р вЂ™Р С‘Р В·РЎС“Р В°Р В»РЎРЉР Р…Р С• Р СР ВµР Р…РЎРЏР ВµРЎвЂљ Р СР ВµРЎРѓРЎвЂљР В°Р СР С‘ Р В»Р ВµР Р†РЎС“РЎР‹ Р С‘ Р С—РЎР‚Р В°Р Р†РЎС“РЎР‹ РЎР‚РЎС“Р С”РЎС“ Р С—Р С• Р С•РЎвЂљР Т‘Р ВµР В»РЎРЉР Р…Р С•Р СРЎС“ Р В±Р С‘Р Р…Р Т‘РЎС“",
            "Visually swaps left and right hands using a separate bind"
        );
        RU_TO_EN.put("Р С™Р Р…Р С•Р С—Р С”Р В° РЎРѓР СР ВµР Р…РЎвЂ№ РЎР‚РЎС“Р С”", "Hand swap key");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘ Р С—Р ВµРЎР‚Р ВµР С—Р С•Р Т‘Р С”Р В»РЎР‹РЎвЂЎР В°Р ВµРЎвЂљРЎРѓРЎРЏ Р С—Р С•РЎРѓР В»Р Вµ Р С”Р С‘Р С”Р В°", "Automatically reconnects after a kick");
        RU_TO_EN.put("Р вЂ”Р В°Р Т‘Р ВµРЎР‚Р В¶Р С”Р В° Р С—Р ВµРЎР‚Р ВµР В·Р В°РЎвЂ¦Р С•Р Т‘Р В°", "Reconnect delay");
        RU_TO_EN.put(
            "Р СџР С•Р С”Р В°Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљ Р С‘Р Р…РЎвЂћР С•РЎР‚Р СР В°РЎвЂ Р С‘РЎР‹ Р С• РЎР‚Р ВµР В°Р В»РЎРЉР Р…Р С• Р С—Р С•Р Т‘Р Р…РЎРЏРЎвЂљРЎвЂ№РЎвЂ¦ Р С—РЎР‚Р ВµР Т‘Р СР ВµРЎвЂљР В°РЎвЂ¦", "Shows info about actually picked up items"
        );
        RU_TO_EN.put("Р СћР С•Р В»РЎРЉР С”Р С• Р Т‘Р С•Р Р…Р В°РЎвЂљР ВµРЎР‚РЎРѓР С”Р С‘Р Вµ", "Donor items only");
        RU_TO_EN.put("Р вЂќР ВµР В»Р В°Р ВµРЎвЂљ Р СР С•Р Т‘Р ВµР В»РЎРЉ Р С‘Р С–РЎР‚Р С•Р С”Р В° Р В·Р В°Р СР ВµРЎвЂљР Р…Р С• Р СР ВµР Р…РЎРЉРЎв‚¬Р Вµ", "Makes the player model noticeably smaller");
        RU_TO_EN.put("Р вЂќРЎР‚РЎС“Р С–Р С‘Р Вµ Р С‘Р С–РЎР‚Р С•Р С”Р С‘", "Other players");
        RU_TO_EN.put("Р Р€Р В»РЎС“РЎвЂЎРЎв‚¬Р ВµР Р…Р С‘Р Вµ РЎвЂЎР В°РЎвЂљР В°", "Chat improvements");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘Р Вµ РЎРѓР С•Р С•Р В±РЎвЂ°Р ВµР Р…Р С‘РЎРЏ", "Automatic messages");
        RU_TO_EN.put("Р С’Р Р†РЎвЂљР С•Р СР В°РЎвЂљР С‘РЎвЂЎР ВµРЎРѓР С”Р С‘Р в„– /event delay", "Automatic /event delay");
        RU_TO_EN.put("Р \u0098Р Р†Р ВµР Р…РЎвЂљРЎвЂ№ Р С‘ РЎв‚¬Р В°РЎвЂ¦РЎвЂљРЎвЂ№ FunTime", "FunTime events and mines");
        putEffectEn("speed", "Speed");
        putEffectEn("slowness", "Slowness");
        putEffectEn("haste", "Haste");
        putEffectEn("mining_fatigue", "Mining Fatigue");
        putEffectEn("strength", "Strength");
        putEffectEn("instant_health", "Instant Health");
        putEffectEn("instant_damage", "Instant Damage");
        putEffectEn("jump_boost", "Jump Boost");
        putEffectEn("nausea", "Nausea");
        putEffectEn("regeneration", "Regeneration");
        putEffectEn("resistance", "Resistance");
        putEffectEn("fire_resistance", "Fire Resistance");
        putEffectEn("water_breathing", "Water Breathing");
        putEffectEn("invisibility", "Invisibility");
        putEffectEn("blindness", "Blindness");
        putEffectEn("night_vision", "Night Vision");
        putEffectEn("hunger", "Hunger");
        putEffectEn("weakness", "Weakness");
        putEffectEn("poison", "Poison");
        putEffectEn("wither", "Wither");
        putEffectEn("health_boost", "Health Boost");
        putEffectEn("absorption", "Absorption");
        putEffectEn("saturation", "Saturation");
        putEffectEn("glowing", "Glowing");
        putEffectEn("levitation", "Levitation");
        putEffectEn("luck", "Luck");
        putEffectEn("unluck", "Bad Luck");
        putEffectEn("slow_falling", "Slow Falling");
        putEffectEn("conduit_power", "Conduit Power");
        putEffectEn("dolphins_grace", "Dolphin's Grace");
        putEffectEn("bad_omen", "Bad Omen");
        putEffectEn("hero_of_the_village", "Hero of the Village");
        putEffectEn("darkness", "Darkness");
        putEffectEn("trial_omen", "Trial Omen");
        putEffectEn("wind_charged", "Wind Charged");
        putEffectEn("weaving", "Weaving");
        putEffectEn("oozing", "Oozing");
        putEffectEn("infested", "Infested");
        putHudItemEn("ender_pearl", "Ender Pearl");
        putHudItemEn("chorus_fruit", "Chorus Fruit");
        putHudItemEn("shield", "Shield");
        putHudItemEn("totem_of_undying", "Totem of Undying");
        putHudItemEn("ender_eye", "Eye of Ender");
        putHudItemEn("snowball", "Snowball");
        putHudItemEn("egg", "Egg");
        putHudItemEn("splash_potion", "Splash Potion");
        putHudItemEn("lingering_potion", "Lingering Potion");
        putHudItemEn("experience_bottle", "Bottle o' Enchanting");
        putHudItemEn("trident", "Trident");
        putHudItemEn("crossbow", "Crossbow");
        putHudItemEn("goat_horn", "Goat Horn");
        putHudItemEn("wind_charge", "Wind Charge");
        putHudItemEn("mace", "Mace");
        putHudItemEn("sugar", "Sugar");
        putHudItemEn("netherite_scrap", "Netherite Scrap");
        putHudItemEn("dried_kelp", "Dried Kelp");
        putHudItemEn("phantom_membrane", "Phantom Membrane");
        RU_TO_EN.put("РџСЂРёР±Р»РёР·РёС‚СЊ", "Zoom in");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ СЃС‚Р°С‚СѓСЃ РёРіСЂС‹ РІ Discord", "Shows game status in Discord");
        RU_TO_EN.put("РРєРѕРЅРєР° Сѓ РёРіСЂРѕРєРѕРІ СЃ Seraphim", "Seraphim icon on players");
        RU_TO_EN.put("Р Р°Р·РјРµСЂ GUI", "GUI size");
        RU_TO_EN.put("Р‘РёРЅРґ ClickGUI", "ClickGUI bind");
        RU_TO_EN.put("РђРєС†РµРЅС‚РЅС‹Р№ С†РІРµС‚", "Accent color");
        RU_TO_EN.put("Р“Р»РѕР±Р°Р»СЊРЅС‹Р№ С‡Р°С‚", "Global chat");
        RU_TO_EN.put("Р“Р»РѕР±Р°Р»СЊРЅС‹Р№ Р§Р°С‚", "Global chat");
        RU_TO_EN.put("РќР°Р·РІР°РЅРёРµ РіСЂСѓРїРїС‹...", "Group name...");
        RU_TO_EN.put("Р—Р°СЏРІРєРё", "Requests");
        RU_TO_EN.put("Р§Р°С‚С‹", "Chats");
        RU_TO_EN.put("Р“СЂСѓРїРїС‹", "Groups");
        RU_TO_EN.put("РќРµС‚ Р·Р°СЏРІРѕРє", "No requests");
        RU_TO_EN.put("РќРµС‚ С‡Р°С‚РѕРІ", "No chats");
        RU_TO_EN.put("РќРµС‚ РіСЂСѓРїРї", "No groups");
        RU_TO_EN.put("Р’Р°С€ РґСЂСѓРі", "Your friend");
        RU_TO_EN.put("Р”СЂСѓР·СЊСЏ", "Friends");
        RU_TO_EN.put("РќР°СЃС‚СЂРѕР№РєРё", "Settings");
        RU_TO_EN.put("РЎРѕР·РґР°С‚СЊ", "Create");
        RU_TO_EN.put("РќРёРє РґСЂСѓРіР°", "Friend nickname");
        RU_TO_EN.put("РЎС‚Р°С‚СѓСЃ", "Status");
        RU_TO_EN.put("РќРµС‚ СЃРѕРѕР±С‰РµРЅРёР№", "No messages");
        RU_TO_EN.put("РЎРѕРѕР±С‰РµРЅРёРµ...", "Message...");
        RU_TO_EN.put("РњРѕР№ РїСЂРѕС„РёР»СЊ", "My profile");
        RU_TO_EN.put("Р”СЂСѓР·РµР№:", "Friends:");
        RU_TO_EN.put("Р“СЂСѓРїРї:", "Groups:");
        RU_TO_EN.put("Р—Р°СЏРІРѕРє:", "Requests:");
        RU_TO_EN.put("РќР°Р·Р°Рґ", "Back");
        RU_TO_EN.put("РњРѕРё РєРѕРѕСЂРґРёРЅР°С‚С‹", "My coordinates");
        RU_TO_EN.put("Р“РёС„РєРё", "GIFs");
        RU_TO_EN.put("Р–РёРІРѕС‚РЅС‹Рµ", "Animals");
        RU_TO_EN.put("РџСЂРѕС‡РµРµ", "Other");
        RU_TO_EN.put("Р—Р°СЏРІРєР° РѕС‚РїСЂР°РІР»РµРЅР°", "Request sent");
        RU_TO_EN.put("РџРѕР»СЊР·РѕРІР°С‚РµР»СЊ РЅРµ РЅР°Р№РґРµРЅ", "User not found");
        RU_TO_EN.put("Р‘Р»РѕРєРёСЂРѕРІР°С‚СЊ Р›РЎ", "Block DMs");
        RU_TO_EN.put("РЎРєСЂС‹РІР°С‚СЊ РјРѕР№ СЃС‚Р°С‚СѓСЃ", "Hide my status");
        RU_TO_EN.put("РЎРєСЂС‹РІР°С‚СЊ СЃРµСЂРІРµСЂ РёРіСЂС‹", "Hide game server");
        RU_TO_EN.put("РћС‚РѕР±СЂР°Р¶Р°С‚СЊ РјСѓР·С‹РєСѓ", "Display music");
        RU_TO_EN.put("РЈРІРµРґРѕРјР»РµРЅРёСЏ", "Notifications");
        RU_TO_EN.put("Р›РёС‡РЅС‹Рµ СЃРѕРѕР±С‰РµРЅРёСЏ", "Private messages");
        RU_TO_EN.put("Р—РІСѓРє СѓРІРµРґРѕРјР»РµРЅРёР№", "Notification sound");
        RU_TO_EN.put("Р‘Р»РѕРєРёСЂРѕРІРєРё", "Blocked users");
        RU_TO_EN.put("РћС„С„Р»Р°Р№РЅ", "Offline");
        RU_TO_EN.put("РћРЅР»Р°Р№РЅ", "Online");
        RU_TO_EN.put("РРіСЂР°РµС‚ РЅР°:", "Playing on:");
        RU_TO_EN.put("Р‘С‹Р»", "Was");
        RU_TO_EN.put("СѓС‡Р°СЃС‚РЅРёРєРѕРІ", "members");
        RU_TO_EN.put("Р›РЎ:", "DM:");
        RU_TO_EN.put("РґРІРѕР№РЅРѕР№", "Double");
        RU_TO_EN.put("С‚СЂРѕР№РЅРѕР№", "Triple");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ СЂРµСЃРїР°РІРЅ РїРѕСЃР»Рµ СЃРјРµСЂС‚Рё", "Automatic respawn after death");
        RU_TO_EN.put("Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ СЂРµСЃРїР°РІРЅ РїРѕСЃР»Рµ СЃРјРµСЂС‚Рё", "Automatic respawn after death");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ shift РїСЂРё СѓРґР°СЂРµ", "Automatic Shift on hit");
        RU_TO_EN.put("Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ shift РїСЂРё СѓРґР°СЂРµ", "Automatic Shift on hit");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ РєР»РёРє", "Auto click");
        RU_TO_EN.put("Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ РєР»РёРє", "Auto click");
        RU_TO_EN.put("РџР»Р°РІРЅС‹Рµ Р°РЅРёРјР°С†РёРё", "Smooth animations");
        RU_TO_EN.put("РїР»Р°РІРЅС‹Рµ Р°РЅРёРјР°С†РёРё", "Smooth animations");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°С‚СЊ РїСЂРѕС†РµРЅС‚", "Show percentage");
        RU_TO_EN.put("РїРѕРєР°Р·С‹РІР°С‚СЊ РїСЂРѕС†РµРЅС‚", "Show percentage");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ РєРѕРЅС‚СѓСЂР°", "Outline opacity");
        RU_TO_EN.put("РїСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ РєРѕРЅС‚СѓСЂР°", "Outline opacity");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°С‚СЊ Р·Р°Р»РёРІРєСѓ", "Show fill");
        RU_TO_EN.put("РїРѕРєР°Р·С‹РІР°С‚СЊ Р·Р°Р»РёРІРєСѓ", "Show fill");
        RU_TO_EN.put("Р”РµР»Р°РµС‚ РјРѕРґРµР»СЊ РёРіСЂРѕРєР° РјРµРЅСЊС€Рµ", "Makes the player model smaller");
        RU_TO_EN.put("РґРµР»Р°РµС‚ РјРѕРґРµР»СЊ РёРіСЂРѕРєР° РјРµРЅСЊС€Рµ", "Makes the player model smaller");
        RU_TO_EN.put("РћР±РІРѕРґРєР° Р±Р»РѕРєРѕРІ", "Block outline");
        RU_TO_EN.put("РѕР±РІРѕРґРєР° Р±Р»РѕРєРѕРІ", "Block outline");
        RU_TO_EN.put("РџР»Р°С‰ СЃ Р»РѕРіРѕС‚РёРїРѕРј", "Logo cape");
        RU_TO_EN.put("РїР»Р°С‰ СЃ Р»РѕРіРѕС‚РёРїРѕРј", "Logo cape");
        RU_TO_EN.put("Р’РёР·СѓР°Р»СЊРЅРѕ РјРµРЅСЏРµС‚ СЂСѓРєРё РјРµСЃС‚Р°РјРё", "Visually swaps hands");
        RU_TO_EN.put("РІРёР·СѓР°Р»СЊРЅРѕ РјРµРЅСЏРµС‚ СЂСѓРєРё РјРµСЃС‚Р°РјРё", "Visually swaps hands");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Рµ СЂСѓРєРё", "Custom hands");
        RU_TO_EN.put("РєР°СЃС‚РѕРјРЅС‹Рµ СЂСѓРєРё", "Custom hands");
        RU_TO_EN.put("РљСЂР°СЃРёРІС‹Рµ СЃРІРµС‚Р»СЏС‡РєРё РїСЂРё СѓРґР°СЂРµ", "Pretty fireflies on hit");
        RU_TO_EN.put("РєСЂР°СЃРёРІС‹Рµ СЃРІРµС‚Р»СЏС‡РєРё РїСЂРё СѓРґР°СЂРµ", "Pretty fireflies on hit");
        RU_TO_EN.put("РљСЂР°СЃРёРІС‹Рµ С€Р»СЏРїС‹", "Pretty hats");
        RU_TO_EN.put("РєСЂР°СЃРёРІС‹Рµ С€Р»СЏРїС‹", "Pretty hats");
        RU_TO_EN.put("РЎС‡С‘С‚ РїРѕРїР°РґР°РЅРёР№ РїРѕ РёРіСЂРѕРєР°Рј", "Hit counter");
        RU_TO_EN.put("СЃС‡С‘С‚ РїРѕРїР°РґР°РЅРёР№ РїРѕ РёРіСЂРѕРєР°Рј", "Hit counter");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ СЂР°РґРёСѓСЃ СѓРґР°СЂР°", "Shows hit range");
        RU_TO_EN.put("РїРѕРєР°Р·С‹РІР°РµС‚ СЂР°РґРёСѓСЃ СѓРґР°СЂР°", "Shows hit range");
        RU_TO_EN.put("РљСЂР°СЃРёРІР°СЏ РјРѕРґРµР»СЊ РёРіСЂРѕРєРѕРІ", "Fancy player model");
        RU_TO_EN.put("РєСЂР°СЃРёРІР°СЏ РјРѕРґРµР»СЊ РёРіСЂРѕРєРѕРІ", "Fancy player model");
        RU_TO_EN.put("РћСЃС‚Р°РІР»СЏРµС‚ РєСЂР°СЃРёРІСѓСЋ РєРѕРїРёСЋ РёРіСЂРѕРєР°", "Leaves a fancy player copy");
        RU_TO_EN.put("РѕСЃС‚Р°РІР»СЏРµС‚ РєСЂР°СЃРёРІСѓСЋ РєРѕРїРёСЋ РёРіСЂРѕРєР°", "Leaves a fancy player copy");
        RU_TO_EN.put("РђРЅРёРјР°С†РёРё СѓРґР°СЂР°", "Hit animations");
        RU_TO_EN.put("Р°РЅРёРјР°С†РёРё СѓРґР°СЂР°", "Hit animations");
        RU_TO_EN.put("РљСЂР°СЃРёРІС‹Р№ РІРёР·СѓР°Р» РЅР° С‚Р°СЂРіРµС‚Рµ", "Fancy target visual");
        RU_TO_EN.put("РєСЂР°СЃРёРІС‹Р№ РІРёР·СѓР°Р» РЅР° С‚Р°СЂРіРµС‚Рµ", "Fancy target visual");
        RU_TO_EN.put("Р­Р»РµРјРµРЅС‚ РёРЅС‚РµСЂС„РµР№СЃР°", "Interface element");
        RU_TO_EN.put("СЌР»РµРјРµРЅС‚ РёРЅС‚РµСЂС„РµР№СЃР°", "Interface element");
        RU_TO_EN.put("РРЅС„РѕСЂРјР°С†РёСЏ Рѕ С‚Р°СЂРіРµС‚Рµ", "Target info");
        RU_TO_EN.put("РёРЅС„РѕСЂРјР°С†РёСЏ Рѕ С‚Р°СЂРіРµС‚Рµ", "Target info");
        RU_TO_EN.put("РќР°СЃС‚СЂРѕР№РєР° РІРёР·СѓР°Р»Р° РјРёСЂР°", "World visual settings");
        RU_TO_EN.put("РЅР°СЃС‚СЂРѕР№РєР° РІРёР·СѓР°Р»Р° РјРёСЂР°", "World visual settings");
        RU_TO_EN.put("РћСЃС‚Р°РІР»СЏРµС‚ РєСЂР°СЃРёРІС‹Р№ СЃР»РµРґ Р·Р° СЃРѕР±РѕР№", "Leaves a pretty trail");
        RU_TO_EN.put("РѕСЃС‚Р°РІР»СЏРµС‚ РєСЂР°СЃРёРІС‹Р№ СЃР»РµРґ Р·Р° СЃРѕР±РѕР№", "Leaves a pretty trail");
        RU_TO_EN.put("РС‰РµС‚ Р°РЅР°СЂС…РёСЋ СЃ РЅР°РёРјРµРЅСЊС€РёРј РѕРЅР»Р°Р№РЅРѕРј", "Finds anarchy with the lowest online");
        RU_TO_EN.put("РёС‰РµС‚ Р°РЅР°СЂС…РёСЋ СЃ РЅР°РёРјРµРЅСЊС€РёРј РѕРЅР»Р°Р№РЅРѕРј", "Finds anarchy with the lowest online");
        RU_TO_EN.put("РџРѕРјРѕС‰РЅРёРє СЃ Р°СѓРєС†РёРѕРЅРѕРј", "Auction helper");
        RU_TO_EN.put("РїРѕРјРѕС‰РЅРёРє СЃ Р°СѓРєС†РёРѕРЅРѕРј", "Auction helper");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё РїРµСЂРµРІС‹СЃС‚Р°РІР»СЏРµС‚ РІРµС‰Рё РЅР° Р°СѓРєС†РёРѕРЅРµ", "Automatically relists items on the auction");
        RU_TO_EN.put("Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРё РїРµСЂРµРІС‹СЃС‚Р°РІР»СЏРµС‚ РІРµС‰Рё РЅР° Р°СѓРєС†РёРѕРЅРµ", "Automatically relists items on the auction");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё РёРЅРІРµСЃС‚ РјРѕРЅРµС‚", "Automatic coin invest");
        RU_TO_EN.put("Р°РІС‚РѕРјР°С‚РёС‡РµСЃРєРё РёРЅРІРµСЃС‚ РјРѕРЅРµС‚", "Automatic coin invest");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ СЃС‚Р°С‚СѓСЃ РёРіСЂС‹ РІ", "Shows game status in");
        RU_TO_EN.put("РїРѕРєР°Р·С‹РІР°РµС‚ СЃС‚Р°С‚СѓСЃ РёРіСЂС‹ РІ", "Shows game status in");
        RU_TO_EN.put("РЎС‚Р°РІРёС‚ РјРµС‚РєСѓ", "Places a marker");
        RU_TO_EN.put("СЃС‚Р°РІРёС‚ РјРµС‚РєСѓ", "Places a marker");
        RU_TO_EN.put("РРєРѕРЅРєР° Сѓ РёРіСЂРѕРєРѕРІ СЃ", "Icon on players with");
        RU_TO_EN.put("РёРєРѕРЅРєР° Сѓ РёРіСЂРѕРєРѕРІ СЃ", "Icon on players with");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ РёРЅС„РѕСЂРјР°С†РёСЋ Рѕ РїРѕРґРЅСЏС‚С‹С… РїСЂРµРґРјРµС‚Р°С…", "Shows info about picked up items");
        RU_TO_EN.put("РїРѕРєР°Р·С‹РІР°РµС‚ РёРЅС„РѕСЂРјР°С†РёСЋ Рѕ РїРѕРґРЅСЏС‚С‹С… РїСЂРµРґРјРµС‚Р°С…", "Shows info about picked up items");
        RU_TO_EN.put("Р±РёРЅРґ", "Bind");
        RU_TO_EN.put("СЂР°Р·РјРµСЂ", "Size");
        RU_TO_EN.put("РєР°СЃС‚РѕРјРЅС‹Р№ С†РІРµС‚", "Custom color");
        RU_TO_EN.put("СЂРµР¶РёРј РїРѕРєСЂР°СЃРєРё", "Paint mode");
        RU_TO_EN.put("РѕС‚С‚РµРЅРѕРє", "Hue");
        RU_TO_EN.put("РїРѕР»РЅР°СЏ", "Full");
        RU_TO_EN.put("СЂРµРЅРґРµСЂРёС‚СЊ СЃРµР±СЏ РѕС‚ 1 Р»РёС†Р°", "Render self in first person");
        RU_TO_EN.put("С‡Р°СЃС‚РёС†С‹", "Particles");
        RU_TO_EN.put("РєРѕРЅС‚СѓСЂ", "Outline");
        RU_TO_EN.put("РёРЅС‚РµСЂРІР°Р» (РјСЃ)", "Interval (ms)");
        RU_TO_EN.put("РєР°СЃС‚РѕРјРЅРѕРµ РІСЂРµРјСЏ", "Custom time");
        RU_TO_EN.put("РєР°СЃС‚РѕРјРЅР°СЏ РїРѕРіРѕРґР°", "Custom weather");
        RU_TO_EN.put("С‚СѓРјР°РЅ", "Fog");
        RU_TO_EN.put("РЅРµР±Рѕ", "Sky");
        RU_TO_EN.put("С†РІРµС‚ РЅРµР±Р°", "Sky color");
        RU_TO_EN.put("РїСЂРёР±Р»РёР·РёС‚СЊ", "Zoom in");
        RU_TO_EN.put("РєРЅРѕРїРєР° РїРѕРёСЃРєР°", "Search button");
        RU_TO_EN.put("Р°РІС‚Рѕ С‚РѕС‡РєР°", "Auto point");
        RU_TO_EN.put("РїРѕСЂРѕРі РјРѕРЅРµС‚", "Coin threshold");
        RU_TO_EN.put("СЃСѓРјРјР° РІР»РѕР¶РµРЅРёСЏ", "Investment amount");
        RU_TO_EN.put("РїР°РЅРµР»СЊ РёРІРµРЅС‚РѕРІ", "Events panel");
        RU_TO_EN.put("РІРєР»СЋС‡РµРЅРёРµ РјРѕРґСѓР»СЏ", "Module enable");
        RU_TO_EN.put("РІС‹РєР»СЋС‡РµРЅРёРµ", "Disable");
        RU_TO_EN.put("СЌС„С„РµРєС‚С‹", "Effects");
        RU_TO_EN.put("СЃРІР°Рї", "Swap");
        RU_TO_EN.put("РІСЂРµРјСЏ РґРѕ РёРІРµРЅС‚Р°", "Time until event");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ shift РїСЂРё СѓРґР°СЂРµ", "Automatic Shift on hit");
        RU_TO_EN.put("РџР»Р°С‰ СЃ Р»РѕРіРѕС‚РёРїРѕРј Seraphim", "Cape with Seraphim logo");
        RU_TO_EN.put("РїР»Р°С‰ СЃ Р»РѕРіРѕС‚РёРїРѕРј Seraphim", "Cape with Seraphim logo");
        RU_TO_EN.put("РўРёРї СЃРІР°РїР°", "Swap type");
        RU_TO_EN.put("С‚РёРї СЃРІР°РїР°", "Swap type");
        RU_TO_EN.put("РС‰РµС‚ Р°РЅР°СЂС…РёСЋ СЃ РЅР°РёРјРµРЅСЊС€РµРј РѕРЅР»Р°Р№РЅРѕРј", "Finds anarchy with the lowest online");
        RU_TO_EN.put("РёС‰РµС‚ Р°РЅР°СЂС…РёСЋ СЃ РЅР°РёРјРµРЅСЊС€РµРј РѕРЅР»Р°Р№РЅРѕРј", "Finds anarchy with the lowest online");
        RU_TO_EN.put("РџРѕСЂРѕРі РјРѕРЅРµС‚", "Coin threshold");
        RU_TO_EN.put("РЎСѓРјРјР° РІР»РѕР¶РµРЅРёСЏ", "Investment amount");
        RU_TO_EN.put("РљРЅРѕРїРєР° РїРѕРёСЃРєР°", "Search button");
        RU_TO_EN.put("РђРІС‚Рѕ С‚РѕС‡РєР°", "Auto point");
        RU_TO_EN.put("РџР°РЅРµР»СЊ РёРІРµРЅС‚РѕРІ", "Events panel");
        RU_TO_EN.put("Р’РєР»СЋС‡РµРЅРёРµ РјРѕРґСѓР»СЏ", "Module enable");
        RU_TO_EN.put("Р’С‹РєР»СЋС‡РµРЅРёРµ", "Disable");
        RU_TO_EN.put("Р­С„С„РµРєС‚С‹", "Effects");
        RU_TO_EN.put("РЎРІР°Рї", "Swap");
        RU_TO_EN.put("Р’СЂРµРјСЏ РґРѕ РёРІРµРЅС‚Р°", "Time until event");
        RU_TO_EN.put("РџСЂРёР±Р»РёР·РёС‚СЊ", "Zoom in");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё РµСЃС‚", "Automatically eats");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ СЃРїСЂРёРЅС‚", "Automatic sprint");
        RU_TO_EN.put("РЎРІР°РїР°РµС‚ РїСЂРµРґРјРµС‚С‹", "Swaps items");
        RU_TO_EN.put("Р‘С‹СЃС‚СЂРѕРµ РёСЃРїРѕР»СЊР·РѕРІР°РЅРёРµ РїСѓР·С‹СЂСЊРєРѕРІ РѕРїС‹С‚Р°", "Fast experience bottle use");
        RU_TO_EN.put("Р‘С‹СЃС‚СЂРѕРµ РїРµСЂРµРєР»Р°РґС‹РІР°РЅРёРµ РїСЂРµРґРјРµС‚РѕРІ", "Quick item moving");
        RU_TO_EN.put("Р—Р°РїСЂРµС‰Р°РµС‚ РІС‹Р±СЂР°СЃС‹РІР°С‚СЊ РїСЂРµРґРјРµС‚С‹ РёР· РІС‹Р±СЂР°РЅРЅС‹С… СЃР»РѕС‚РѕРІ", "Prevents dropping items from selected slots");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёР№ Shift РїСЂРё СѓРґР°СЂРµ", "Automatic Shift on hit");
        RU_TO_EN.put("РќР°СЃС‚СЂРѕР№РєРё ClickGUI", "ClickGUI settings");
        RU_TO_EN.put("РЈРІРµРґРѕРјР»РµРЅРёРµ Рѕ РЅРёР·РєРѕР№ РїСЂРѕС‡РЅРѕСЃС‚Рё Р±СЂРѕРЅРё", "Low armor durability alert");
        RU_TO_EN.put("РР·РјРµРЅСЏРµС‚ СЃРѕРѕС‚РЅРѕС€РµРЅРёРµ СЃС‚РѕСЂРѕРЅ СЌРєСЂР°РЅР°", "Changes the screen aspect ratio");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Р№ РїСЂРёС†РµР»", "Custom crosshair");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Р№ С†РІРµС‚ С…РёС‚Р±РѕРєСЃРѕРІ", "Custom hitbox color");
        RU_TO_EN.put("РР·РјРµРЅСЏРµС‚ С†РІРµС‚ СЃСѓС‰РЅРѕСЃС‚Рё РїСЂРё РїРѕР»СѓС‡РµРЅРёРё СѓСЂРѕРЅР°", "Changes entity color when taking damage");
        RU_TO_EN.put("РќР°СЃС‚СЂРѕР№РєР° СЌР»РµРјРµРЅС‚РѕРІ РёРЅС‚РµСЂС„РµР№СЃР°", "Interface elements settings");
        RU_TO_EN.put("РџРѕРґСЃРІРµС‚РєР° Рё СѓРІРµР»РёС‡РµРЅРёРµ РїСЂРµРґРјРµС‚РѕРІ", "Item highlight and scaling");
        RU_TO_EN.put("РљСЂСѓРі РїСЂРё РїСЂС‹Р¶РєРµ", "Jump circle");
        RU_TO_EN.put("Р­С„С„РµРєС‚С‹ РїСЂРё СѓР±РёР№СЃС‚РІРµ СЃСѓС‰РЅРѕСЃС‚Рё", "Effects on entity kill");
        RU_TO_EN.put("РћС‚РѕР±СЂР°Р¶Р°РµС‚ СЃРІРѕР№ РЅРёРєРЅРµР№Рј РѕС‚ 3 Р»РёС†Р°", "Shows your nickname in third person");
        RU_TO_EN.put("РћС‚РєР»СЋС‡Р°РµС‚ СЂРµРЅРґРµСЂ РѕРїСЂРµРґРµР»С‘РЅРЅС‹С… РїСЂРµРґРјРµС‚РѕРІ", "Disables rendering of certain items");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Рµ РїР°СЂС‚РёРєР»С‹", "Custom particles");
        RU_TO_EN.put("Р РёСЃСѓРµС‚ С‚СЂР°РµРєС‚РѕСЂРёСЋ РїРѕР»С‘С‚Р° СЃРЅР°СЂСЏРґР°", "Draws projectile trajectory");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Р№ СЃРєРѕСЂР±РѕСЂРґ", "Custom scoreboard");
        RU_TO_EN.put("РџСЂРµРґРїСЂРѕСЃРјРѕС‚СЂ С€Р°Р»РєРµСЂРѕРІ", "Shulker preview");
        RU_TO_EN.put("Р­Р»РµРјРµРЅС‚ РёРЅС‚РµСЂС„РµР№СЃР°, РёРЅС„РѕСЂРјР°С†РёСЏ Рѕ С‚Р°СЂРіРµС‚Рµ", "Interface element, target info");
        RU_TO_EN.put("РќР°СЃС‚СЂРѕР№РєР° РѕС‚РѕР±СЂР°Р¶РµРЅРёСЏ СЂСѓРє", "Hand display settings");
        RU_TO_EN.put("Р’РѕР»РЅС‹ РїСЂРё РїСЂС‹Р¶РєРµ РёР»Рё СѓРґР°СЂРµ", "Waves on jump or hit");
        RU_TO_EN.put("Р”РѕР±Р°РІР»СЏРµС‚ РІ РјРёСЂ Р±РµРіСѓС‰РёРµ Р»РёРЅРёРё", "Adds flowing lines to the world");
        RU_TO_EN.put("РџСЂРёР±Р»РёР¶РµРЅРёРµ РєР°РјРµСЂС‹", "Camera zoom");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё СЂРµРіРёСЃС‚СЂРёСЂСѓРµС‚СЃСЏ Рё Р»РѕРіРёРЅРёС‚СЃСЏ", "Automatically registers and logs in");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРёРµ СЃРѕРѕР±С‰РµРЅРёСЏ", "Automatic messages");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё РїРµСЂРµРїРѕРґРєР»СЋС‡Р°РµС‚СЃСЏ РїРѕСЃР»Рµ РєРёРєР°", "Automatically reconnects after kick");
        RU_TO_EN.put("РЈР»СѓС‡С€РµРЅРёРµ С‡Р°С‚Р°", "Chat enhancement");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Рµ Р·РІСѓРєРё", "Custom sounds");
        RU_TO_EN.put("РРІРµРЅС‚С‹ Рё С€Р°С…С‚С‹ FunTime", "FunTime events and mines");
        RU_TO_EN.put("РЎРїР°РІРЅРёС‚ С„РµР№РєРѕРІРѕРіРѕ РёРіСЂРѕРєР°", "Spawns a fake player");
        RU_TO_EN.put("РЎРІРѕР±РѕРґРЅР°СЏ РєР°РјРµСЂР° РїСЂРё СѓРґРµСЂР¶Р°РЅРёРё РєР»Р°РІРёС€Рё", "Free camera while holding a key");
        RU_TO_EN.put("РџРѕРјРѕС‰РЅРёРє РґР»СЏ FunTime", "FunTime helper");
        RU_TO_EN.put("РђРІС‚РѕРјР°С‚РёС‡РµСЃРєРё Р·Р°С…РѕРґРёС‚ РЅР° СЂРµР¶РёРјС‹", "Automatically joins game modes");
        RU_TO_EN.put("РќРµ РїРѕР·РІРѕР»СЏРµС‚ РїРёСЃР°С‚СЊ РєР°РїСЃРѕРј", "Prevents typing in caps");
        RU_TO_EN.put("РџРѕРєР°Р·С‹РІР°РµС‚ СѓРІРµРґРѕРјР»РµРЅРёСЏ РЅР° СЌРєСЂР°РЅРµ", "Shows notifications on screen");
        RU_TO_EN.put("Р—Р°С‰РёС‚Р° РѕС‚ РІС‹С…РѕРґР° Рё РєРѕРјР°РЅРґ РІ PVP", "Protection from logout and commands in PVP");
        RU_TO_EN.put("СЃРєСЂС‹РІР°РµС‚ РЅРёРєРЅРµР№Рј РёРіСЂРѕРєР°", "hides the player's nickname");
        RU_TO_EN.put("РѕС‚СЃР»РµР¶РёРІР°РµС‚ РїРѕС‚РµСЂСЋ С‚РѕС‚РµРјР° РёРіСЂРѕРєР°РјРё", "tracks players' totem pops");
        RU_TO_EN.put("Р РµР¶РёРјС‹", "Modes");
        RU_TO_EN.put("Р•РґР°", "Food");
        RU_TO_EN.put("РРЅРІРёР·", "Invis");
        RU_TO_EN.put("РћС‚РєР»СЋС‡Р°РµС‚ СЂРµРЅРґРµСЂ РѕРїСЂРµРґРµР»РµРЅРЅС‹С… СЌР»РµРјРµРЅС‚РѕРІ", "Disables rendering of certain elements");
        RU_TO_EN.put("Р РёСЃСѓРµС‚ С‚СЂР°РµРєС‚РѕСЂРёСЋ РїРѕР»С‘С‚Р° СЃРЅР°СЂСЏРґРѕРІ", "Draws projectile trajectories");
        RU_TO_EN.put("РћС‚СЃР»РµР¶РёРІР°РµС‚ РїРѕС‚РµСЂСЋ С‚РѕС‚РµРјР° РёРіСЂРѕРєР°РјРё", "Tracks players' totem pops");
        RU_TO_EN.put("РЎРєСЂС‹РІР°РµС‚ РЅРёРєРЅРµР№Рј РёРіСЂРѕРєР°", "Hides the player's nickname");
        RU_TO_EN.put("Р“РѕР»РѕРґ", "Hunger");
        RU_TO_EN.put("РЎР»РѕС‚", "Slot");
        RU_TO_EN.put("Р”РІРѕР№РЅРѕР№", "Double");
        RU_TO_EN.put("РўСЂРѕР№РЅРѕР№", "Triple");
        RU_TO_EN.put("РџСЂРµРґРјРµС‚ 1", "Item 1");
        RU_TO_EN.put("РџСЂРµРґРјРµС‚ 2", "Item 2");
        RU_TO_EN.put("РўРѕР»СЊРєРѕ Р·Р°С‡Р°СЂ. С‚РѕС‚РµРјС‹", "Only enchanted totems");
        RU_TO_EN.put("РљРЅРѕРїРєР° СЃРІР°РїР°", "Swap key");
        RU_TO_EN.put("Р СѓРєРё", "Hands");
        RU_TO_EN.put("РџСЂР°РІР°СЏ", "Right");
        RU_TO_EN.put("Р›РµРІР°СЏ", "Left");
        RU_TO_EN.put("РЎРёР»Р° Р±Р»СЋСЂР°", "Blur strength");
        RU_TO_EN.put("РћС‚С‚РµРЅРѕРє Р±Р»СЋСЂР°", "Blur hue");
        RU_TO_EN.put("РџРѕСЂРѕРі (%)", "Threshold (%)");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ РІСЂР°С‰РµРЅРёСЏ", "Rotation speed");
        RU_TO_EN.put("РћС‚РѕР±СЂР°Р¶Р°С‚СЊ РЅР° РґСЂСѓРіРёС…", "Show on others");
        RU_TO_EN.put("РўР°Р±", "Tab");
        RU_TO_EN.put("РЎРјРµРЅР° РїРµСЂСЃРїРµРєС‚РёРІС‹", "Perspective switch");
        RU_TO_EN.put("РћС‚РєСЂС‹С‚РёРµ РёРЅРІРµРЅС‚Р°СЂСЏ", "Inventory opening");
        RU_TO_EN.put("РЎРјРµРЅР° СЃР»РѕС‚РѕРІ", "Slot switching");
        RU_TO_EN.put("РћС‚РєСЂС‹С‚СЊ СЂРµРґР°РєС‚РѕСЂ", "Open editor");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅС‹Р№ С†РІРµС‚", "Custom color");
        RU_TO_EN.put("РљРЅРѕРїРєР° СЃРјРµРЅС‹ СЂСѓРє", "Hand swap key");
        RU_TO_EN.put("Р‘РµР»С‹Р№", "White");
        RU_TO_EN.put("РЎРµСЂС‹Р№", "Gray");
        RU_TO_EN.put("РўРѕР»СЊРєРѕ СЏ", "Only me");
        RU_TO_EN.put("Р’С‹СЃРѕС‚Р°", "Height");
        RU_TO_EN.put("РЎРєСЂС‹РІР°С‚СЊ РјРѕРё РїРѕРїР°РґР°РЅРёСЏ", "Hide my hits");
        RU_TO_EN.put("Р РµРЅРґРµСЂРёС‚СЊ СЃРµР±СЏ РѕС‚ 1 Р»РёС†Р°", "Render self in first person");
        RU_TO_EN.put("РЎРєСЂС‹РІР°С‚СЊ РµСЃР»Рё РЅРµС‚Сѓ РїРѕРїР°РґР°РЅРёР№", "Hide if there are no hits");
        RU_TO_EN.put("Р РµР¶РёРј Р·Р°Р»РёРІРєРё", "Fill mode");
        RU_TO_EN.put("РћР±С‹С‡РЅР°СЏ", "Normal");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ С€РµР№РґРµСЂР°", "Shader opacity");
        RU_TO_EN.put("Р’С‹Р±РµСЂРёС‚Рµ СЂРµР¶РёРј", "Select mode");
        RU_TO_EN.put("РЎРєРѕСЂ. РІСЂР°С‰РµРЅРёСЏ", "Rotation speed");
        RU_TO_EN.put("Р›РѕРіРѕ", "Logo");
        RU_TO_EN.put("РҐРѕС‚РєРµРё", "Hotkeys");
        RU_TO_EN.put("Р—РµР»СЊСЏ", "Potions");
        RU_TO_EN.put("РљСѓР»РґР°СѓРЅС‹", "Cooldowns");
        RU_TO_EN.put("РљРѕРѕСЂРґРёРЅР°С‚С‹", "Coordinates");
        RU_TO_EN.put("Р­РєРёРїРёСЂРѕРІРєР°", "Equipment");
        RU_TO_EN.put("РџСЂРµРґРјРµС‚С‹ FT", "FT items");
        RU_TO_EN.put("РњРµРґРёР°РїР»РµРµСЂ", "Media player");
        RU_TO_EN.put("Р—Р°РєСЂСѓРіР»РµРЅРёРµ", "Rounding");
        RU_TO_EN.put("РџСЂРµРґ. С‚СЂРµРє", "Prev. track");
        RU_TO_EN.put("РЎР»РµРґ. С‚СЂРµРє", "Next track");
        RU_TO_EN.put("РџР°СѓР·Р°", "Pause");
        RU_TO_EN.put("Р РµР¶РёРј РїРѕРєСЂР°СЃРєРё", "Paint mode");
        RU_TO_EN.put("РћС‚С‚РµРЅРѕРє", "Hue");
        RU_TO_EN.put("РџРѕР»РЅР°СЏ", "Full");
        RU_TO_EN.put("РљСЂР°СЃРёС‚СЊ Р±СЂРѕРЅСЋ", "Color armor");
        RU_TO_EN.put("РњРѕР±С‹", "Mobs");
        RU_TO_EN.put("РњРѕР»РЅРёСЏ", "Lightning");
        RU_TO_EN.put("Р Р°Р·СЂСѓС€РµРЅРёРµ", "Destruction");
        RU_TO_EN.put("Р§Р°СЃС‚РёС†С‹", "Particles");
        RU_TO_EN.put("РћРіРѕРЅСЊ", "Fire");
        RU_TO_EN.put("РЎРµСЂРґС†Р°", "Hearts");
        RU_TO_EN.put("РћР±Р»Р°РєРѕ", "Cloud");
        RU_TO_EN.put("РќРµС‚", "No");
        RU_TO_EN.put("Р­РЅРґРµСЂ", "Ender");
        RU_TO_EN.put("РџРѕРґСЃРІРµС‚РєР° СЃР»РѕС‚РѕРІ", "Slot highlight");
        RU_TO_EN.put("РЈРІРµР»РёС‡РµРЅРёРµ РїСЂРµРґРјРµС‚РѕРІ", "Item scaling");
        RU_TO_EN.put("РџСѓР»СЊСЃР°С†РёСЏ", "Pulse");
        RU_TO_EN.put("Р¤РѕРЅ", "Background");
        RU_TO_EN.put("РљСЂСѓРі", "Circle");
        RU_TO_EN.put("РљРІР°РґСЂР°С‚", "Square");
        RU_TO_EN.put("РџРѕРґСЃРІРµС‚РєР° РІ РёРЅРІРµРЅС‚Р°СЂРµ", "Inventory highlight");
        RU_TO_EN.put("Р§Р°СЂРєР°", "Enchanted G.A");
        RU_TO_EN.put("Р—РѕР»РѕС‚РѕРµ СЏР±Р»РѕРєРѕ", "Golden Apple");
        RU_TO_EN.put("Р­РЅРґРµСЂ-Р¶РµРјС‡СѓРі", "Ender Pearl");
        RU_TO_EN.put("РџР»РѕРґ С…РѕСЂСѓСЃР°", "Chorus Fruit");
        RU_TO_EN.put("РўРѕС‚РµРј", "Totem");
        RU_TO_EN.put("РЎРЅРµР¶РѕРє", "Snowball");
        RU_TO_EN.put("РџСѓР·С‹СЂРµРє РѕРїС‹С‚Р°", "Experience Bottle");
        RU_TO_EN.put("Р—РІС‘Р·РґРѕС‡РєРё", "Stars");
        RU_TO_EN.put("РЎРµСЂРґРµС‡РєРѕ", "Heart");
        RU_TO_EN.put("РЎРЅРµР¶РёРЅРєРё", "Snowflakes");
        RU_TO_EN.put("Р”РѕР»Р»Р°СЂ", "Dollar");
        RU_TO_EN.put("РљРѕСЂРѕРЅР°", "Crown");
        RU_TO_EN.put("Р§РµСЂРµРї", "Skull");
        RU_TO_EN.put("РљСЂРµСЃС‚", "Cross");
        RU_TO_EN.put("РљСѓР±", "Cube");
        RU_TO_EN.put("Р Р°РЅРґРѕРј", "Random");
        RU_TO_EN.put("Р Р°Р·РЅРѕС†РІРµС‚РЅС‹Рµ", "Multicolored");
        RU_TO_EN.put("Р›РѕРіРёРєР° РїРѕР»С‘С‚Р°", "Flight logic");
        RU_TO_EN.put("РЎРІРѕР±РѕРґРЅС‹Р№ РїРѕР»С‘С‚", "Free flight");
        RU_TO_EN.put("Р’Р·Р»С‘С‚", "Takeoff");
        RU_TO_EN.put("РџР°РґРµРЅРёРµ", "Fall");
        RU_TO_EN.put("РљРѕРіРґР° РїСЂРёРјРµРЅСЏС‚СЊ", "When to apply");
        RU_TO_EN.put("РЈРґР°СЂ", "Hit");
        RU_TO_EN.put("Р‘РµРі", "Run");
        RU_TO_EN.put("Р’ РјРёСЂРµ", "In world");
        RU_TO_EN.put("РџСЂС‹Р¶РѕРє", "Jump");
        RU_TO_EN.put("РџРµСЂРєР°", "Ender Pearl");
        RU_TO_EN.put("Р’СЂРµРјСЏ Р¶РёР·РЅРё", "Lifetime");
        RU_TO_EN.put("Р›РѕРіРёРєР°", "Logic");
        RU_TO_EN.put("Р Р°Р·РјРµСЂ РєСЂСѓРіР°", "Circle size");
        RU_TO_EN.put("РљРѕР»-РІРѕ РїСЂРё Р°С‚Р°РєРµ", "Amount on attack");
        RU_TO_EN.put("РљРѕР»-РІРѕ РїСЂРё РїСЂС‹Р¶РєРµ", "Amount on jump");
        RU_TO_EN.put("РљРѕР»-РІРѕ РІ РјРёСЂРµ", "Amount in world");
        RU_TO_EN.put("РљРѕР»-РІРѕ РїСЂРё Р±РµРіРµ", "Amount on run");
        RU_TO_EN.put("РљРѕР»-РІРѕ РїСЂРё С‚РѕС‚РµРјРµ", "Amount on totem");
        RU_TO_EN.put("РўС‹РєРІР°", "Pumpkin");
        RU_TO_EN.put("РўР°Р±Р»РёС†Р°", "Table");
        RU_TO_EN.put("РќРёРєРё", "Nicknames");
        RU_TO_EN.put("РўСЂСЏСЃРєР°", "Shake");
        RU_TO_EN.put("РРЅС‚РµСЂРІР°Р» (РјСЃ)", "Interval (ms)");
        RU_TO_EN.put("Р”РІРѕР№РЅРѕР№", "Double");
        RU_TO_EN.put("РўСЂРѕР№РЅРѕР№", "Triple");
        RU_TO_EN.put("РЎР»РѕС‚ 1", "Slot 1");
        RU_TO_EN.put("РЎР»РѕС‚ 2", "Slot 2");
        RU_TO_EN.put("РЎР»РѕС‚ 3", "Slot 3");
        RU_TO_EN.put("РЎР»РѕС‚ 4", "Slot 4");
        RU_TO_EN.put("РЎР»РѕС‚ 5", "Slot 5");
        RU_TO_EN.put("РЎР»РѕС‚ 6", "Slot 6");
        RU_TO_EN.put("РЎР»РѕС‚ 7", "Slot 7");
        RU_TO_EN.put("РЎР»РѕС‚ 8", "Slot 8");
        RU_TO_EN.put("РЎР»РѕС‚ 9", "Slot 9");
        RU_TO_EN.put("РЎРѕРѕР±С‰РµРЅРёРµ РїРѕСЃР»Рµ СЂРµСЃРїР°РІРЅР°", "Message after respawn");
        RU_TO_EN.put("РўРµРєСЃС‚ СЃРѕРѕР±С‰РµРЅРёСЏ", "Message text");
        RU_TO_EN.put("РљРЅРѕРїРєР°", "Button");
        RU_TO_EN.put("Р—Р°РґРµСЂР¶РєР° (СЃРµРє)", "Delay (sec)");
        RU_TO_EN.put("Р­РЅРґРµСЂ РїС‘СЂР»", "Ender Pearl");
        RU_TO_EN.put("РЎС‚СЂРµР»Р°", "Arrow");
        RU_TO_EN.put("РўСЂРµР·СѓР±РµС†", "Trident");
        RU_TO_EN.put("Р РѕРјР±", "Diamond");
        RU_TO_EN.put("РљРІР°РґСЂР°С‚ 2", "Square 2");
        RU_TO_EN.put("РџСЂРёР·СЂР°РєРё", "Ghosts");
        RU_TO_EN.put("РљСЂРёСЃС‚Р°Р»Р»С‹", "Crystals");
        RU_TO_EN.put("РљРЅРѕРїРєР° РїСЂРѕСЃРјРѕС‚СЂР°", "View key");
        RU_TO_EN.put("РРіСЂРѕРєРё", "Players");
        RU_TO_EN.put("РўРѕР»СЊРєРѕ РїСЂРё РЅР°РІРѕРґРєРµ", "Only on hover");
        RU_TO_EN.put("Р‘СЂРѕРЅСЏ", "Armor");
        RU_TO_EN.put("РџСЂРµРґРјРµС‚С‹", "Items");
        RU_TO_EN.put("РЎС‚РёР»СЊ", "Style");
        RU_TO_EN.put("РљСЂР°СЃРёС‚СЊ РёРєРѕРЅРєСѓ РїСЂРё СѓРґР°СЂРµ", "Color the icon on hit");
        RU_TO_EN.put("РЎРІРѕР№ С†РІРµС‚ СѓРґР°СЂР°", "Custom hit color");
        RU_TO_EN.put("Р¦РІРµС‚ СѓРґР°СЂР°", "Hit color");
        RU_TO_EN.put("РњРµРЅСЏС‚СЊ РїСЂРё СѓРґР°СЂРµ", "Change on hit");
        RU_TO_EN.put("РњРµРЅСЏС‚СЊ РЅР°", "Change to");
        RU_TO_EN.put("РџСЂРё РЅР°РІРѕРґРєРµ", "On hover");
        RU_TO_EN.put("РЎРѕСЂС‚РёСЂРѕРІРєР°", "Sorting");
        RU_TO_EN.put("Р”РёСЃС‚Р°РЅС†РёСЏ", "Distance");
        RU_TO_EN.put("РўР°СЂРіРµС‚", "Target");
        RU_TO_EN.put("РљРѕР»РёС‡РµСЃС‚РІРѕ РєСЂРёСЃС‚Р°Р»Р»РѕРІ", "Crystal count");
        RU_TO_EN.put("РћС‚РѕР±СЂР°Р¶Р°С‚СЊ РЅР°:", "Show on:");
        RU_TO_EN.put("Р”Р°Р»СЊРЅРѕСЃС‚СЊ", "Range");
        RU_TO_EN.put("Р›РёРЅРёСЏ", "Line");
        RU_TO_EN.put("РҐРІРѕСЃС‚", "Tail");
        RU_TO_EN.put("Р”Р»РёРЅР°", "Length");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅРѕРµ РІСЂРµРјСЏ", "Custom time");
        RU_TO_EN.put("Р’СЂРµРјСЏ", "Time");
        RU_TO_EN.put("РљР°СЃС‚РѕРјРЅР°СЏ РїРѕРіРѕРґР°", "Custom weather");
        RU_TO_EN.put("РћР±Р»Р°РєР°", "Clouds");
        RU_TO_EN.put("РўСѓРјР°РЅ", "Fog");
        RU_TO_EN.put("РќРµР±Рѕ", "Sky");
        RU_TO_EN.put("РџСЂР°РІР°СЏ СЂСѓРєР°", "Right hand");
        RU_TO_EN.put("РљРѕРѕСЂРґРёРЅР°С‚Р° X", "Coordinate X");
        RU_TO_EN.put("РљРѕРѕСЂРґРёРЅР°С‚Р° Y", "Coordinate Y");
        RU_TO_EN.put("РљРѕРѕСЂРґРёРЅР°С‚Р° Z", "Coordinate Z");
        RU_TO_EN.put("Р›РµРІР°СЏ СЂСѓРєР°", "Left hand");
        RU_TO_EN.put("Р РµР¶РёРј:", "Mode:");
        RU_TO_EN.put("РџРѕСЃР»Рµ СѓР±РёР№СЃС‚РІР°", "After kill");
        RU_TO_EN.put("РџРѕ РІСЂРµРјРµРЅРё", "By time");
        RU_TO_EN.put("РўРµРєСЃС‚ РїРѕСЃР»Рµ СѓР±РёР№СЃС‚РІР°:", "Text after kill:");
        RU_TO_EN.put("Р§Р°СЃС‚РѕС‚Р° РѕС‚РїСЂР°РІРєРё (РІ СЃРµРє):", "Send frequency (sec):");
        RU_TO_EN.put("РўРµРєСЃС‚:", "Text:");
        RU_TO_EN.put("РџР°СЂРѕР»СЊ", "Password");
        RU_TO_EN.put("Р—Р°РґРµСЂР¶РєР° РїРµСЂРµР·Р°С…РѕРґР°", "Reconnect delay");
        RU_TO_EN.put("РђРЅС‚Рё-РЎРїР°Рј", "Anti-spam");
        RU_TO_EN.put("РЎРѕС…СЂР°РЅСЏС‚СЊ РёСЃС‚РѕСЂРёСЋ", "Save history");
        RU_TO_EN.put("РСЃРїСЂР°РІР»РµРЅРёРµ РєРѕРјР°РЅРґ", "Command correction");
        RU_TO_EN.put("Р“СЂРѕРјРєРѕСЃС‚СЊ", "Volume");
        RU_TO_EN.put("Р’РєР»СЋС‡РµРЅРёРµ/РІС‹РєР»СЋС‡РµРЅРёРµ РјРѕРґСѓР»РµР№", "Module toggle sounds");
        RU_TO_EN.put("Р’С‹Р±РµСЂРёС‚Рµ СЂРµР¶РёРј:", "Select mode:");
        RU_TO_EN.put("РљСЂРёС‚", "Crit");
        RU_TO_EN.put("Р РµР¶РёРј РєСЂРёС‚Р°", "Crit mode");
        RU_TO_EN.put("Р’ Р±СЂРѕРЅРµ", "In armor");
        RU_TO_EN.put("РЎ С‚РѕС‚РµРјРѕРј", "With totem");
        RU_TO_EN.put("Р’РІРµРґРёС‚Рµ РёРјСЏ", "Enter name");
        RU_TO_EN.put("РљРЅРѕРїРєР° Р°РєС‚РёРІР°С†РёРё", "Activation key");
        RU_TO_EN.put("Р’СЂРµРјСЏ Р¶РёР·РЅРё: (РІ СЃРµРє)", "Lifetime: (sec)");
        RU_TO_EN.put("РљРЅРѕРїРєР° РґРµР·РѕСЂРёРµРЅС‚Р°С†РёРё", "Disorientation key");
        RU_TO_EN.put("РљРЅРѕРїРєР° С‚СЂР°РїРєРё", "Trap key");
        RU_TO_EN.put("РљРЅРѕРїРєР° СЏРІРЅРѕР№ РїС‹Р»Рё", "Obvious dust key");
        RU_TO_EN.put("РљРЅРѕРїРєР° Р±РѕР¶СЊРµР№ Р°СѓСЂС‹", "God key");
        RU_TO_EN.put("РљРЅРѕРїРєР° РїР»Р°СЃС‚Р°", "Plast key");
        RU_TO_EN.put("Р РёСЃРѕРІР°С‚СЊ СЂР°РґРёСѓСЃ", "Draw radius");
        RU_TO_EN.put("Р”СѓСЌР»Рё", "Duels");
        RU_TO_EN.put("РўРѕР»СЊРєРѕ РґРѕРЅР°С‚РµСЂСЃРєРёРµ", "Donor only");
        RU_TO_EN.put("РќРѕРІРѕРµ РёРјСЏ", "New name");
        RU_TO_EN.put("РђРЅР°СЂС…РёСЏ", "Anarchy");
        RU_TO_EN.put("РќР°Р·РІР°РЅРёРµ", "Name");
        RU_TO_EN.put("СЃРѕР·РґР°С‚СЊ", "Create");
        RU_TO_EN.put("РђРІС‚РѕСЂ", "Author");
        RU_TO_EN.put("РРєРѕРЅРєР°", "Icon");
        RU_TO_EN.put("РўРµРєСЃС‚", "Text");
        RU_TO_EN.put("Р’Р°С€Рё РјРµС‚РєРё", "Your markers");
        RU_TO_EN.put("Р¤РѕРЅ РёРєРѕРЅРѕРє", "Icon background");
        RU_TO_EN.put("РќРµР·РµСЂРёС‚РѕРІР°СЏ Р±СЂРѕРЅСЏ", "Netherite Armor");
        RU_TO_EN.put("РђР»РјР°Р·РЅР°СЏ Р±СЂРѕРЅСЏ", "Diamond Armor");
        RU_TO_EN.put("Р¦РІРµС‚ HP", "HP Color");
        RU_TO_EN.put("Р¦РІРµС‚ РЅРµР±Р°", "Sky Color");
        RU_TO_EN.put("РџСЂРёР±Р»РёР·РёС‚СЊ", "Zoom");
        RU_TO_EN.put("РџСЂРёР±Р»РёР·РёС‚СЊ:", "Zoom:");
        RU_TO_EN.put("РџСЂРёР±Р»РёР·РёС‚СЊ: ", "Zoom: ");
        RU_TO_EN.put("Р”РІРѕР№РЅРѕР№", "Double");
        RU_TO_EN.put("РўСЂРѕР№РЅРѕР№", "Triple");
        RU_TO_EN.put("РўРµРєСЃС‚ РїРѕСЃР»Рµ СѓР±РёР№СЃС‚РІР°:", "Text After Kill:");
        RU_TO_EN.put("РўРµРєСЃС‚ РїРѕСЃР»Рµ СѓР±РёР№СЃС‚РІР°: ", "Text After Kill: ");
        RU_TO_EN.put("Р§Р°СЃС‚РѕС‚Р° РѕС‚РїСЂР°РІРєРё (РІ СЃРµРє):", "Send Frequency (sec):");
        RU_TO_EN.put("Р§Р°СЃС‚РѕС‚Р° РѕС‚РїСЂР°РІРєРё (РІ СЃРµРє): ", "Send Frequency (sec): ");
        RU_TO_EN.put("РўРµРєСЃС‚: ", "Text: ");
        RU_TO_EN.put("Р’С‹Р±РµСЂРёС‚Рµ СЂРµР¶РёРј:", "Select Mode:");
        RU_TO_EN.put("Р’С‹Р±РµСЂРёС‚Рµ СЂРµР¶РёРј: ", "Select Mode: ");
        RU_TO_EN.put("Р’СЂРµРјСЏ Р¶РёР·РЅРё: (СЃРµРє)", "Lifetime: (sec)");
        RU_TO_EN.put("Р’Р·СЂС‹РІС‹", "Explosions");
        RU_TO_EN.put("РЎР±СЂРѕСЃРёС‚СЊ СЃС‚Р°С‚РёСЃС‚РёРєСѓ", "Reset Stats");
        RU_TO_EN.put("РЎР±СЂРѕСЃРёС‚СЊ СЃС‚Р°С‚РёСЃС‚РёРєСѓ:", "Reset Stats:");
        RU_TO_EN.put("РЎР±СЂРѕСЃРёС‚СЊ СЃС‚Р°С‚РёСЃС‚РёРєСѓ: ", "Reset Stats: ");
        RU_TO_EN.put("РџР°СѓР·Р°/РџР»РµР№", "Pause/Play");
        RU_TO_EN.put("Р—РІСѓРє", "Sound");
        RU_TO_EN.put("РЎРёР»Р° СЃРІРµС‡РµРЅРёСЏ", "Glow Strength");
        RU_TO_EN.put("РџРµСЂРІРѕРµ Р»РёС†Рѕ", "First Person");
        RU_TO_EN.put("РЎРєСЂС‹РІР°С‚СЊ РѕС‚ 1-РіРѕ Р»РёС†Р°", "Hide in 1st Person");
        RU_TO_EN.put("Р–РёРґРєРѕРµ СЃС‚РµРєР»Рѕ", "Liquid Glass");
        RU_TO_EN.put("РЎРёР»Р° РІРѕР»РЅС‹", "Wave Strength");
        RU_TO_EN.put("Р Р°РґРёСѓСЃ РІРѕР»РЅС‹", "Wave Radius");
        RU_TO_EN.put("Р’СЂРµРјСЏ РІРѕР»РЅС‹", "Wave Duration");
        RU_TO_EN.put("Р’СЂРµРјСЏ Р¶РёР·РЅРё", "Lifetime");
        RU_TO_EN.put("Р Р°Р·РјРµСЂ СЃС‚РµРєР»Р°", "Glass Size");
        RU_TO_EN.put("РЎРёР»Р° РёСЃРєР°Р¶РµРЅРёСЏ", "Distortion Strength");
        RU_TO_EN.put("Р”Р°Р»СЊРЅРѕСЃС‚СЊ", "Range");
        RU_TO_EN.put("Р—Р°Р»РёРІРєР°", "Fill");
        RU_TO_EN.put("РџСЂРѕР·СЂР°С‡РЅРѕСЃС‚СЊ Р·Р°Р»РёРІРєРё", "Fill Opacity");
        RU_TO_EN.put("РЁРµР№РґРµСЂ", "Shader");
        RU_TO_EN.put("Р РµР¶РёРј С€РµР№РґРµСЂР°", "Shader Mode");
        RU_TO_EN.put("РЎРєРѕСЂРѕСЃС‚СЊ С€РµР№РґРµСЂР°", "Shader Speed");
        RU_TO_EN.put("РџР°СЂРѕРІРѕРµ СЃРІРµС‡РµРЅРёРµ", "Vapor Glow");
        RU_TO_EN.put("No modes", "No modes");
    }
}
