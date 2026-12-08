package fuzs.iteminteractions.common.impl.world.item.container;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * LumenBackpacks backpacks are vanilla items marked with {@code custom_data {lumenbackpacks:"backpack"}}; they must never
 * end up inside a shulker box or bundle. Detected from the data alone, so there is no dependency on that mod.
 */
public final class BackpackNesting {

    private BackpackNesting() {}

    /** Whether the stack is a backpack, or carries one inside. */
    public static boolean holdsBackpack(ItemStack itemStack) {
        return holdsBackpack(itemStack, 0);
    }

    private static boolean holdsBackpack(ItemStack itemStack, int depth) {
        if (itemStack.isEmpty()) {
            return false;
        }

        CustomData customData = itemStack.get(DataComponents.CUSTOM_DATA);
        if (customData != null && "backpack".equals(customData.copyTag().getStringOr("lumenbackpacks", ""))) {
            return true;
        }

        // absurdly deep: refuse
        if (depth > 4) {
            return true;
        }

        ItemContainerContents container = itemStack.get(DataComponents.CONTAINER);
        if (container != null && container.nonEmptyItemCopyStream()
                .anyMatch((ItemStack item) -> holdsBackpack(item, depth + 1))) {
            return true;
        }

        BundleContents bundle = itemStack.get(DataComponents.BUNDLE_CONTENTS);
        return bundle != null && bundle.itemCopies().anyMatch((ItemStack item) -> holdsBackpack(item, depth + 1));
    }
}
