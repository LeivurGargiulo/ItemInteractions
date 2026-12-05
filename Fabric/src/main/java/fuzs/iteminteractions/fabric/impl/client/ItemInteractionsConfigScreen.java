package fuzs.iteminteractions.fabric.impl.client;

import dev.leivur.ui.config.ConfigBuilder;
import fuzs.iteminteractions.common.impl.ItemInteractions;
import fuzs.iteminteractions.common.impl.client.core.SimpleKeyType;
import fuzs.iteminteractions.common.impl.config.ClickActionScheme;
import fuzs.iteminteractions.common.impl.config.ClientConfig;
import fuzs.iteminteractions.common.impl.config.ContentsPreview;
import fuzs.iteminteractions.common.impl.config.IndicatorPosition;
import fuzs.iteminteractions.common.impl.config.ItemHeldByCursorTooltip;
import fuzs.iteminteractions.common.impl.config.ItemStorageTooltip;
import fuzs.iteminteractions.common.impl.config.SlotHighlight;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** LeivurUI screen for the client config. Never touch this class unless LeivurUI is loaded. */
public final class ItemInteractionsConfigScreen {

    private static final String KEY = ItemInteractions.MOD_ID + ".config.";
    private static final List<SimpleKeyType> MODIFIERS = Arrays.asList(SimpleKeyType.values());

    private ItemInteractionsConfigScreen() {}

    public static Screen create(Screen parent) {
        ClientConfig c = ItemInteractions.CONFIG.get(ClientConfig.class);
        ClientConfig d = new ClientConfig();
        List<ItemStorageTooltip> storage = Arrays.asList(ItemStorageTooltip.values());
        List<ItemHeldByCursorTooltip> held = Arrays.asList(ItemHeldByCursorTooltip.values());
        return ConfigBuilder.create(Component.translatable(KEY + "title"))
                .onSave(() -> save(c))
                .section(text("tooltips"))
                .dropdown(label("item_storage_tooltip"), storage, () -> c.itemStorageTooltip, v -> c.itemStorageTooltip = v,
                        d.itemStorageTooltip, name()).tooltip(tip("item_storage_tooltip"))
                .dropdown(label("contents_preview"), Arrays.asList(ContentsPreview.values()), () -> c.contentsPreview,
                        v -> c.contentsPreview = v, d.contentsPreview, name()).tooltip(tip("contents_preview"))
                .integer(label("max_contents_preview_height"), () -> c.maxContentsPreviewHeight,
                        v -> c.maxContentsPreviewHeight = v, d.maxContentsPreviewHeight, 1, 9)
                .tooltip(tip("max_contents_preview_height"))
                .toggle(label("item_storage_contents_count"), () -> c.itemStorageContentsCount,
                        v -> c.itemStorageContentsCount = v, d.itemStorageContentsCount)
                .tooltip(tip("item_storage_contents_count"))
                .toggle(label("item_storage_colors"), () -> c.itemStorageColors, v -> c.itemStorageColors = v,
                        d.itemStorageColors).tooltip(tip("item_storage_colors"))
                .choice(label("item_storage_highlight_sprite"), Arrays.asList(SlotHighlight.values()),
                        () -> c.itemStorageHighlightSprite, v -> c.itemStorageHighlightSprite = v,
                        d.itemStorageHighlightSprite, name()).tooltip(tip("item_storage_highlight_sprite"))
                .dropdown(label("vertical_tooltip_scrolling"), MODIFIERS, () -> c.verticalTooltipScrolling,
                        v -> c.verticalTooltipScrolling = v, d.verticalTooltipScrolling, name())
                .tooltip(tip("vertical_tooltip_scrolling"))
                .dropdown(label("item_held_by_cursor_tooltip"), held, () -> c.itemHeldByCursorTooltip,
                        v -> c.itemHeldByCursorTooltip = v, d.itemHeldByCursorTooltip, name())
                .tooltip(tip("item_held_by_cursor_tooltip"))
                .toggle(label("nested_item_tooltips"), () -> c.nestedItemTooltips, v -> c.nestedItemTooltips = v,
                        d.nestedItemTooltips).tooltip(tip("nested_item_tooltips"))
                .section(text("moving"))
                .toggle(label("item_storage_indicator"), () -> c.itemStorageIndicator, v -> c.itemStorageIndicator = v,
                        d.itemStorageIndicator).tooltip(tip("item_storage_indicator"))
                .choice(label("item_storage_indicator_position"), Arrays.asList(IndicatorPosition.values()),
                        () -> c.itemStorageIndicatorPosition, v -> c.itemStorageIndicatorPosition = v,
                        d.itemStorageIndicatorPosition, name()).tooltip(tip("item_storage_indicator_position"))
                .toggle(label("override_item_storage_bar"), () -> c.overrideItemStorageBar,
                        v -> c.overrideItemStorageBar = v, d.overrideItemStorageBar)
                .tooltip(tip("override_item_storage_bar"))
                .dropdown(label("single_item_movement"), MODIFIERS, () -> c.singleItemMovement,
                        v -> c.singleItemMovement = v, d.singleItemMovement, name())
                .tooltip(tip("single_item_movement"))
                .toggle(label("reverse_single_item_scrolling"), () -> c.reverseSingleItemScrolling,
                        v -> c.reverseSingleItemScrolling = v, d.reverseSingleItemScrolling)
                .tooltip(tip("reverse_single_item_scrolling"))
                .choice(label("control_scheme"), Arrays.asList(ClickActionScheme.values()), () -> c.controlScheme,
                        v -> c.controlScheme = v, d.controlScheme, name()).tooltip(tip("control_scheme"))
                .build(parent);
    }

    /** Writes the current values into the config file; Forge Config API Port reloads the file and applies them. */
    private static void save(ClientConfig c) {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(ItemInteractions.MOD_ID + "-client.toml");
        List<String> keys = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        put(keys, values, "item_storage_tooltip", c.itemStorageTooltip);
        put(keys, values, "contents_preview", c.contentsPreview);
        put(keys, values, "max_contents_preview_height", c.maxContentsPreviewHeight);
        put(keys, values, "item_storage_contents_count", c.itemStorageContentsCount);
        put(keys, values, "item_storage_colors", c.itemStorageColors);
        put(keys, values, "item_storage_highlight_sprite", c.itemStorageHighlightSprite);
        put(keys, values, "vertical_tooltip_scrolling", c.verticalTooltipScrolling);
        put(keys, values, "item_held_by_cursor_tooltip", c.itemHeldByCursorTooltip);
        put(keys, values, "nested_item_tooltips", c.nestedItemTooltips);
        put(keys, values, "item_storage_indicator", c.itemStorageIndicator);
        put(keys, values, "item_storage_indicator_position", c.itemStorageIndicatorPosition);
        put(keys, values, "override_item_storage_bar", c.overrideItemStorageBar);
        put(keys, values, "single_item_movement", c.singleItemMovement);
        put(keys, values, "reverse_single_item_scrolling", c.reverseSingleItemScrolling);
        put(keys, values, "control_scheme", c.controlScheme);
        try {
            String text = Files.readString(file);
            Files.writeString(file, TomlValues.setAll(text, keys, values));
        } catch (IOException e) {
            ItemInteractions.LOGGER.warn("Could not save {}", file, e);
        }
    }

    private static void put(List<String> keys, List<Object> values, String key, Object value) {
        keys.add(key);
        values.add(value);
    }

    private static <T extends Enum<T>> Function<T, Component> name() {
        return v -> Component.translatable(KEY + "value." + v.name().toLowerCase(java.util.Locale.ROOT));
    }

    private static String text(String key) {
        return Component.translatable(KEY + key).getString();
    }

    private static Component label(String key) {
        return Component.translatable(KEY + key);
    }

    private static Component tip(String key) {
        return Component.translatable(KEY + key + ".tooltip");
    }
}
