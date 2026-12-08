package iitest;

import fuzs.iteminteractions.common.api.v2.world.item.storage.BundleContentsStorage;
import fuzs.iteminteractions.common.api.v2.world.item.storage.ContainerStorage;
import fuzs.iteminteractions.common.api.v2.world.item.storage.ItemStorageHolder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.List;

public class NestingTest implements ModInitializer {
    private int failures;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                Player player = FakePlayer.get(server.overworld());
                ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
                shulker.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
                ItemStack bundle = new ItemStack(Items.BUNDLE);
                bundle.set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
                run("shulker", new ItemStorageHolder(new ContainerStorage()), shulker, player);
                run("bundle", new ItemStorageHolder(new BundleContentsStorage()), bundle, player);
            } catch (Throwable t) {
                t.printStackTrace();
                failures++;
            }
            System.out.println("NESTING TEST failures=" + failures);
            Runtime.getRuntime().halt(failures == 0 ? 0 : 1);
        });
    }

    private static ItemStack backpack() {
        ItemStack stack = new ItemStack(Items.CHEST);
        CompoundTag tag = new CompoundTag();
        tag.putString("lumenbackpacks", "backpack");
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    private static int count(ItemStorageHolder holder, ItemStack container, Player player) {
        int n = 0;
        for (ItemStack s : holder.getItemContainer(container, player)) n += s.getCount();
        return n;
    }

    private void run(String name, ItemStorageHolder holder, ItemStack empty, Player player) {
        // control: an ordinary item still goes in both ways
        check(name + " accepts dirt (cursor onto container)", insertOnMe(holder, empty.copy(), new ItemStack(Items.DIRT), player) == 1);
        check(name + " accepts dirt (container onto slot)", insertOnOther(holder, empty.copy(), new ItemStack(Items.DIRT), player) == 1);
        check(name + " refuses backpack (cursor onto container)", insertOnMe(holder, empty.copy(), backpack(), player) == 0);
        check(name + " refuses backpack (container onto slot)", insertOnOther(holder, empty.copy(), backpack(), player) == 0);
        check(name + " refuses backpack (no + indicator)", !holder.canAddItem(empty.copy(), backpack(), player));
        // a plain chest is not a backpack
        check(name + " accepts plain chest", insertOnMe(holder, empty.copy(), new ItemStack(Items.CHEST), player) == 1);
        // a bundle carrying a backpack does not go in either
        ItemStack carrier = new ItemStack(Items.BUNDLE);
        carrier.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(ItemStackTemplate.fromNonEmptyStack(backpack()))));
        check(name + " refuses bundle holding a backpack", !holder.canAddItem(empty.copy(), carrier, player));
        // an already nested backpack can come out, and is not destroyed when the target slot refuses it
        ItemStack legacy = empty.copy();
        if (legacy.is(Items.BUNDLE)) {
            legacy.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(ItemStackTemplate.fromNonEmptyStack(backpack()))));
        } else {
            legacy.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(backpack())));
        }
        SimpleContainer target = new SimpleContainer(1);
        Slot refusing = new Slot(target, 0, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
        ItemStack[] cursor = {legacy};
        holder.overrideStackedOnOther(legacy, SlotAccess.of(() -> cursor[0], s -> cursor[0] = s), ItemStack.EMPTY, refusing, ClickAction.SECONDARY, player);
        check(name + " keeps a nested backpack when the target refuses it", count(holder, legacy, player) == 1);
    }

    private int insertOnMe(ItemStorageHolder holder, ItemStack container, ItemStack held, Player player) {
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, container);
        ItemStack[] cursor = {held};
        holder.overrideOtherStackedOnMe(container, new Slot(inventory, 0, 0, 0), held,
                SlotAccess.of(() -> cursor[0], s -> cursor[0] = s), ClickAction.SECONDARY, player);
        int inside = count(holder, container, player);
        check("totals kept", inside + cursor[0].getCount() == 1);
        return inside;
    }

    private int insertOnOther(ItemStorageHolder holder, ItemStack container, ItemStack other, Player player) {
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, other);
        ItemStack[] cursor = {container};
        holder.overrideStackedOnOther(container, SlotAccess.of(() -> cursor[0], s -> cursor[0] = s), other,
                new Slot(inventory, 0, 0, 0), ClickAction.SECONDARY, player);
        int inside = count(holder, container, player);
        check("totals kept", inside + inventory.getItem(0).getCount() == 1);
        return inside;
    }

    private void check(String what, boolean ok) {
        if (!ok) failures++;
        if (!ok || !what.equals("totals kept")) System.out.println((ok ? "PASS " : "FAIL ") + what);
    }
}
