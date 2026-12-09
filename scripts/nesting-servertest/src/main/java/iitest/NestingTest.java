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

import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;

import fuzs.iteminteractions.common.api.v2.world.item.storage.EnderChestStorage;
import fuzs.iteminteractions.common.impl.config.ClickActionScheme;
import fuzs.iteminteractions.common.impl.init.ModRegistry;
import fuzs.iteminteractions.common.impl.world.item.component.ControlScheme;

import java.util.Map;
import java.util.TreeMap;
import java.util.ArrayList;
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
                resultSlots(player);
                fuzz(player);
            } catch (Throwable t) {
                t.printStackTrace();
                failures++;
            }
            System.out.println("NESTING TEST failures=" + failures);
            Runtime.getRuntime().halt(failures == 0 ? 0 : 1);
        });
    }

    /** Taking from an output slot cannot be undone: nothing may be taken unless all of it fits. */
    private void resultSlots(Player player) {
        ItemStorageHolder holder = new ItemStorageHolder(new ContainerStorage());
        // room for 0, 2 and 64 planks; the recipe yields 4
        for (int room : new int[]{0, 2, 64}) {
            ItemStack shulker = shulkerWithRoom(room);
            int before = count(holder, shulker, player);
            CraftingMenu menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(player.level(), player.blockPosition()));
            menu.getSlot(1).set(new ItemStack(Items.OAK_LOG, 3));
            menu.getSlot(0).set(new ItemStack(Items.OAK_PLANKS, 4));
            click(holder, shulker, menu.getSlot(0), player);
            int stored = count(holder, shulker, player) - before;
            int logs = menu.getSlot(1).getItem().getCount();
            // one log = 4 planks: either the craft happened and all 4 are stored, or nothing happened
            check("crafting result, room " + room + " (stored=" + stored + " logs=" + logs + ")",
                    room >= 4 ? stored == 4 && logs == 2 : stored == 0 && logs == 3);
        }
        // an ordinary slot gives only what fits and keeps the rest
        ItemStack shulker = shulkerWithRoom(2);
        int before = count(holder, shulker, player);
        SimpleContainer inventory = new SimpleContainer(1);
        inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 10));
        click(holder, shulker, new Slot(inventory, 0, 0, 0), player);
        check("ordinary slot, partial room", count(holder, shulker, player) - before == 2 && inventory.getItem(0).getCount() == 8);
        // an output slot that refuses re-insertion, with a partly fitting stack (furnace, villager trade)
        shulker = shulkerWithRoom(2);
        before = count(holder, shulker, player);
        inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 10));
        Slot output = new Slot(inventory, 0, 0, 0) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        };
        click(holder, shulker, output, player);
        check("output slot, partial room", count(holder, shulker, player) - before == 0 && inventory.getItem(0).getCount() == 10);
        // bundle with room for 2 of 4
        ItemStorageHolder bundles = new ItemStorageHolder(new BundleContentsStorage());
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        bundle.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(List.of(ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.DIRT, 62)))));
        inventory.setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
        click(bundles, bundle, output, player);
        check("bundle on output slot, partial room", count(bundles, bundle, player) == 62 && inventory.getItem(0).getCount() == 4);
        click(bundles, bundle, new Slot(inventory, 0, 0, 0), player);
        check("bundle on ordinary slot, partial room", count(bundles, bundle, player) == 64 && inventory.getItem(0).getCount() == 2);
        // a stack of shulker boxes is never a storage
        ItemStack stacked = new ItemStack(Items.SHULKER_BOX, 1);
        stacked.setCount(16);
        check("stack of shulker boxes refuses items", !holder.allowModification(stacked, player)
                && !holder.canAddItem(stacked, new ItemStack(Items.DIRT), player));
    }

    /** Random clicks between a cursor and a chest that also holds stacks of shulker boxes: item totals never change. */
    private void fuzz(Player player) {
        List<ItemStorageHolder> holders = List.of(new ItemStorageHolder(new ContainerStorage()),
                new ItemStorageHolder(new BundleContentsStorage()), new ItemStorageHolder(EnderChestStorage.INSTANCE));
        List<net.minecraft.world.item.Item> kinds = List.of(Items.DIRT, Items.OAK_PLANKS, Items.ENDER_PEARL, Items.IRON_SWORD,
                Items.SHULKER_BOX, Items.BUNDLE, Items.ENDER_CHEST);
        java.util.Random random = new java.util.Random(42);
        int bad = 0;
        for (int round = 0; round < 3000 && bad == 0; round++) {
            ModRegistry.CONTROL_SCHEME_ATTACHMENT_TYPE.set(player, new ControlScheme(random.nextBoolean(),
                    ClickActionScheme.values()[random.nextInt(2)]));
            player.getInventory().clearContent();
            player.getEnderChestInventory().clearContent();
            SimpleContainer chest = new SimpleContainer(6);
            for (int i = 0; i < 6; i++) chest.setItem(i, randomStack(kinds, random));
            ItemStack[] cursor = {randomStack(kinds, random)};
            for (int i = 0; i < 8; i++) player.getEnderChestInventory().setItem(i, randomStack(kinds, random));
            Map<String, Integer> before = totals(chest, cursor[0], player);
            for (int step = 0; step < 30; step++) {
                Slot slot = new Slot(chest, random.nextInt(6), 0, 0);
                ClickAction action = ClickAction.values()[random.nextInt(2)];
                SlotAccess access = SlotAccess.of(() -> cursor[0], x -> cursor[0] = x);
                boolean fromCursor = random.nextBoolean();
                ItemStack storage = fromCursor ? cursor[0] : slot.getItem();
                ItemStorageHolder holder = storage.is(Items.SHULKER_BOX) ? holders.get(0)
                        : storage.is(Items.BUNDLE) ? holders.get(1) : storage.is(Items.ENDER_CHEST) ? holders.get(2) : null;
                if (holder == null || !holder.allowModification(storage, player)) {
                    // plain swap, to move things around
                    ItemStack held = cursor[0];
                    cursor[0] = slot.getItem();
                    slot.set(held);
                } else if (fromCursor) {
                    holder.overrideStackedOnOther(storage, access, slot.getItem(), slot, action, player);
                } else {
                    holder.overrideOtherStackedOnMe(storage, slot, cursor[0], access, action, player);
                }
                Map<String, Integer> after = totals(chest, cursor[0], player);
                if (!after.equals(before)) {
                    check("fuzz round " + round + " step " + step + " " + before + " -> " + after, false);
                    bad++;
                    break;
                }
            }
        }
        ModRegistry.CONTROL_SCHEME_ATTACHMENT_TYPE.set(player, ControlScheme.DEFAULT);
        check("fuzz: totals kept over 3000 rounds", bad == 0);
    }

    private static ItemStack randomStack(List<net.minecraft.world.item.Item> kinds, java.util.Random random) {
        if (random.nextInt(4) == 0) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(kinds.get(random.nextInt(kinds.size())));
        if (stack.is(Items.SHULKER_BOX)) {
            // empty boxes also come stacked (LumenStackableShulkers)
            if (random.nextBoolean()) stack.setCount(1 + random.nextInt(16));
        } else {
            stack.setCount(1 + random.nextInt(stack.getMaxStackSize()));
        }
        return stack;
    }

    private static Map<String, Integer> totals(SimpleContainer chest, ItemStack cursor, Player player) {
        Map<String, Integer> totals = new TreeMap<>();
        for (int i = 0; i < chest.getContainerSize(); i++) tally(totals, chest.getItem(i), 1);
        for (int i = 0; i < player.getEnderChestInventory().getContainerSize(); i++) tally(totals, player.getEnderChestInventory().getItem(i), 1);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) tally(totals, player.getInventory().getItem(i), 1);
        tally(totals, cursor, 1);
        return totals;
    }

    private static void tally(Map<String, Integer> totals, ItemStack stack, int times) {
        if (stack.isEmpty()) return;
        totals.merge(stack.getItem().toString(), stack.getCount() * times, Integer::sum);
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) container.nonEmptyItemCopyStream().forEach(x -> tally(totals, x, times * stack.getCount()));
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) bundle.itemCopies().forEach(x -> tally(totals, x, times * stack.getCount()));
    }

    private static ItemStack shulkerWithRoom(int room) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < 26; i++) items.add(new ItemStack(Items.DIRT, 64));
        if (room < 64) items.add(new ItemStack(Items.OAK_PLANKS, 64 - room));
        if (room == 0) items.set(26, new ItemStack(Items.DIRT, 64));
        ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        return shulker;
    }

    private static void click(ItemStorageHolder holder, ItemStack container, Slot slot, Player player) {
        ItemStack[] cursor = {container};
        // default control scheme: one of the two buttons inserts
        for (ClickAction action : new ClickAction[]{ClickAction.PRIMARY, ClickAction.SECONDARY}) {
            if (holder.overrideStackedOnOther(container, SlotAccess.of(() -> cursor[0], s -> cursor[0] = s), slot.getItem(), slot, action, player)) {
                return;
            }
        }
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
