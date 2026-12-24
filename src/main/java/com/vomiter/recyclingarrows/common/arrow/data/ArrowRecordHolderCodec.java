package com.vomiter.recyclingarrows.common.arrow.data;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public final class ArrowRecordHolderCodec {
    private static final String KEY_ARROWS = "Arrows";
    private static final String KEY_ITEM = "Item";
    private static final String KEY_STACK = "Stack";
    private static final String KEY_OCTANTS = "Octants";
    private static final String KEY_COUNT = "Count";

    private ArrowRecordHolderCodec() {
    }

    public static CompoundTag save(IArrowRecordHolder holder, HolderLookup.Provider registries) {
        CompoundTag out = new CompoundTag();
        ListTag list = new ListTag();

        for (StoredArrowStack arrow : holder.getArrows()) {
            CompoundTag entry = new CompoundTag();
            entry.putString(KEY_ITEM, arrow.getArrow().itemId().toString());
            entry.put(KEY_STACK, arrow.getArrow().save(registries));
            ListTag octants = new ListTag();
            for (HitOctant octant : arrow.getOctants()) {
                octants.add(IntTag.valueOf(octant.ordinal()));
            }
            entry.put(KEY_OCTANTS, octants);

            list.add(entry);
        }

        out.put(KEY_ARROWS, list);
        return out;
    }

    public static void load(IArrowRecordHolder holder, CompoundTag tag, HolderLookup.Provider registries) {
        holder.clear();

        if (tag == null || tag.getList(KEY_ARROWS).isEmpty()) {
            return;
        }

        ListTag list = tag.getListOrEmpty(KEY_ARROWS);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompoundOrEmpty(i);

            if (entry.getString(KEY_ITEM).isEmpty()) {
                continue;
            }

            Identifier itemId = Identifier.tryParse(entry.getStringOr(KEY_ITEM, ""));
            if (itemId == null) {
                continue;
            }

            List<HitOctant> octants = new ArrayList<>();

            if (entry.getList(KEY_OCTANTS).isPresent()) {
                ListTag octantList = entry.getListOrEmpty(KEY_OCTANTS);
                for (int j = 0; j < octantList.size(); j++) {
                    int ordinal = octantList.getIntOr(j, 0);
                    octants.add(HitOctant.byOrdinalSafe(ordinal));
                }
            }
            // 舊存檔相容：如果還沒有 Octants，就退回 Count
            else if (entry.getInt(KEY_COUNT).isPresent()) {
                int count = Math.max(0, entry.getIntOr(KEY_COUNT, 0));
                for (int j = 0; j < count; j++) {
                    octants.add(HitOctant.EAST_UP_SOUTH);
                }
            }
            else {
                octants.add(HitOctant.EAST_UP_SOUTH);
            }

            StoredArrow arrow = StoredArrow.load(entry.getCompoundOrEmpty(KEY_STACK), registries);
            if (!arrow.isEmpty() && !octants.isEmpty()) {
                holder.addArrow(new StoredArrowStack(arrow, octants));
            }
        }
    }

    public static void save(IArrowRecordHolder holder, ValueOutput output) {
        var list = output.childrenList(KEY_ARROWS);
        for (StoredArrowStack arrow : holder.getArrows()) {
            ValueOutput entry = list.addChild();
            entry.putString(KEY_ITEM, arrow.getArrow().itemId().toString());
            entry.store(KEY_STACK, ItemStack.CODEC, arrow.getArrow().stack());
            var octants = entry.list(KEY_OCTANTS, Codec.INT);
            for (HitOctant octant : arrow.getOctants()) {
                octants.add(octant.ordinal());
            }
        }
    }

    public static void load(IArrowRecordHolder holder, ValueInput input) {
        holder.clear();
        for (ValueInput entry : input.childrenListOrEmpty(KEY_ARROWS)) {
            var itemId = entry.getString(KEY_ITEM).map(Identifier::tryParse).orElse(null);
            var stack = entry.read(KEY_STACK, ItemStack.CODEC).orElse(ItemStack.EMPTY);
            if (itemId == null || stack.isEmpty()) continue;

            List<HitOctant> octants = new ArrayList<>();
            var savedOctants = entry.list(KEY_OCTANTS, Codec.INT);
            if (savedOctants.isPresent()) {
                for (int ordinal : savedOctants.get()) {
                    octants.add(HitOctant.byOrdinalSafe(ordinal));
                }
            } else {
                for (int i = 0; i < entry.getIntOr(KEY_COUNT, 1); i++) {
                    octants.add(HitOctant.EAST_UP_SOUTH);
                }
            }
            if (!octants.isEmpty()) {
                holder.addArrow(new StoredArrowStack(new StoredArrow(itemId, stack), octants));
            }
        }
    }
}
