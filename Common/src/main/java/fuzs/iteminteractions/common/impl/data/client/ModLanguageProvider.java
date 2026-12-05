package fuzs.iteminteractions.common.impl.data.client;

import fuzs.iteminteractions.common.api.v2.client.gui.screens.inventory.tooltip.SelectedItemPreviewProvider;
import fuzs.iteminteractions.common.impl.ItemInteractions;
import fuzs.iteminteractions.common.impl.client.core.KeyType;
import fuzs.iteminteractions.common.impl.client.gui.screens.inventory.tooltip.DynamicClientTooltipComponent;
import fuzs.iteminteractions.common.impl.config.ItemHeldByCursorTooltip;
import fuzs.iteminteractions.common.impl.config.ItemStorageTooltip;
import fuzs.puzzleslib.common.api.client.data.v3.language.AbstractLanguageProvider;
import fuzs.puzzleslib.common.api.data.v3.core.DataProviderContext;

public class ModLanguageProvider extends AbstractLanguageProvider {

    public ModLanguageProvider(DataProviderContext context) {
        super(context);
    }

    @Override
    public void addTranslations() {
        this.add(DynamicClientTooltipComponent.REVEAL_CONTENTS_TRANSLATION_KEY, "%s %s to reveal contents");
        this.add(SelectedItemPreviewProvider.ITEM_COUNT_KEY, "%s (%s)");
        this.add(KeyType.HOLD_COMPONENT, "Hold");
        this.add(KeyType.TOGGLE_COMPONENT, "Toggle");
        this.add(KeyType.SHIFT_COMPONENT, "Shift");
        this.add(KeyType.CONTROL_COMPONENT, "Control");
        this.add(KeyType.COMMAND_COMPONENT, "Command");
        this.add(KeyType.ALT_COMPONENT, "Alt");
        this.add(ItemStorageTooltip.KEY_MAPPING, "Toggle Item Storage Tooltip");
        this.add(ItemHeldByCursorTooltip.KEY_MAPPING, "Toggle Item Held By Cursor Tooltip");
        this.addKeyCategory(ItemInteractions.MOD_ID, ItemInteractions.MOD_NAME);
        // LeivurUI config screen
        this.add("iteminteractions.config.title", "Item Interactions");
        this.add("iteminteractions.config.tooltips", "Tooltips");
        this.add("iteminteractions.config.moving", "Moving items");
        this.add("iteminteractions.config.item_storage_tooltip", "Item contents tooltip");
        this.add("iteminteractions.config.item_storage_tooltip.tooltip", "Expand item tooltips to show their contents. Pick a modifier key to hold; \"Key\" turns it into a toggle bound in the controls menu.");
        this.add("iteminteractions.config.contents_preview", "Contents preview");
        this.add("iteminteractions.config.contents_preview.tooltip", "How the contents of the selected item are previewed on an item contents tooltip, when that item is itself a container.");
        this.add("iteminteractions.config.max_contents_preview_height", "Preview rows");
        this.add("iteminteractions.config.max_contents_preview_height.tooltip", "Maximum number of rows shown for the previewed contents of a selected item.");
        this.add("iteminteractions.config.item_storage_contents_count", "Show total count");
        this.add("iteminteractions.config.item_storage_contents_count.tooltip", "Show the total number of items inside a container item after its name on any item tooltip.");
        this.add("iteminteractions.config.item_storage_colors", "Tint by container color");
        this.add("iteminteractions.config.item_storage_colors.tooltip", "Color item inventories on tooltips according to the container item's color.");
        this.add("iteminteractions.config.item_storage_highlight_sprite", "Selection highlight");
        this.add("iteminteractions.config.item_storage_highlight_sprite.tooltip", "The sprite used for highlighting the selected item in item content tooltips.");
        this.add("iteminteractions.config.vertical_tooltip_scrolling", "Vertical scrolling key");
        this.add("iteminteractions.config.vertical_tooltip_scrolling.tooltip", "Scroll vertically through contents shown on a tooltip. Otherwise scrolling only works horizontally. Pick the modifier key to hold.");
        this.add("iteminteractions.config.item_held_by_cursor_tooltip", "Tooltip of the held item");
        this.add("iteminteractions.config.item_held_by_cursor_tooltip.tooltip", "Show the tooltip of the item held by the cursor so you can scroll through it. Pick a modifier key to hold; \"Key\" turns it into a toggle.");
        this.add("iteminteractions.config.nested_item_tooltips", "Nested contents");
        this.add("iteminteractions.config.nested_item_tooltips.tooltip", "Navigate nested storage contents by pressing a selection key on the highlighted item. Backspace goes back. Contents are only shown, not interactive.");
        this.add("iteminteractions.config.item_storage_indicator", "Plus indicator");
        this.add("iteminteractions.config.item_storage_indicator.tooltip", "Show a plus sign on container items when the stack held by the cursor can be added.");
        this.add("iteminteractions.config.override_item_storage_bar", "Fill bar on containers");
        this.add("iteminteractions.config.override_item_storage_bar.tooltip", "Show a bar on container items indicating the current fill level.");
        this.add("iteminteractions.config.single_item_movement", "Single item key");
        this.add("iteminteractions.config.single_item_movement.tooltip", "Modifier key to hold for single item movement (when enabled in the server config).");
        this.add("iteminteractions.config.reverse_single_item_scrolling", "Reverse single item scrolling");
        this.add("iteminteractions.config.reverse_single_item_scrolling.tooltip", "Invert the scroll wheel direction when moving items with a container item.");
        this.add("iteminteractions.config.control_scheme", "Mouse buttons");
        this.add("iteminteractions.config.control_scheme.tooltip", "Mouse button mappings when moving item contents. Split mirrors vanilla bundles; single maps everything to right click.");
        this.add("iteminteractions.config.item_storage_indicator_position", "Indicator position");
        this.add("iteminteractions.config.item_storage_indicator_position.tooltip", "Corner of the slot where the plus sign is drawn. Top left avoids overlapping the item count.");
        this.add("iteminteractions.config.value.bottom_right", "Bottom right");
        this.add("iteminteractions.config.value.top_left", "Top left");
        this.add("iteminteractions.config.value.always", "Always");
        this.add("iteminteractions.config.value.never", "Never");
        this.add("iteminteractions.config.value.shift", "Shift");
        this.add("iteminteractions.config.value.control", "Control");
        this.add("iteminteractions.config.value.control_or_command", "Control / Command");
        this.add("iteminteractions.config.value.alt", "Alt");
        this.add("iteminteractions.config.value.key", "Key");
        this.add("iteminteractions.config.value.name_only", "Name only");
        this.add("iteminteractions.config.value.individual_items", "Individual items");
        this.add("iteminteractions.config.value.combined_items", "Combined items");
        this.add("iteminteractions.config.value.selection", "Selection");
        this.add("iteminteractions.config.value.highlight", "Highlight");
        this.add("iteminteractions.config.value.split_input", "Split");
        this.add("iteminteractions.config.value.single_input", "Single");
    }
}
