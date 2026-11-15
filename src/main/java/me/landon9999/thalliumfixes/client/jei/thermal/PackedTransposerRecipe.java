package me.landon9999.thalliumfixes.client.jei.thermal;

import me.landon9999.thalliumfixes.client.jei.CompactNbt;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class PackedTransposerRecipe {
    private final byte[] data;
    private final int[][] inputs;
    private final int[][] outputs;
    private final int[][] inputFluids;
    private final int[][] outputFluids;

    public PackedTransposerRecipe(List<List<ItemStack>> inputs, List<List<ItemStack>> outputs,
                                  List<List<FluidStack>> inputFluids, List<List<FluidStack>> outputFluids) {
        Palette items = new Palette();
        Palette fluids = new Palette();
        this.inputs = encode(inputs, items, PackedTransposerRecipe::encodeItem);
        this.outputs = encode(outputs, items, PackedTransposerRecipe::encodeItem);
        this.inputFluids = encode(inputFluids, fluids, stack -> stack.writeToNBT(new NBTTagCompound()));
        this.outputFluids = encode(outputFluids, fluids, stack -> stack.writeToNBT(new NBTTagCompound()));
        NBTTagCompound root = new NBTTagCompound();
        root.setTag("i", items.tags);
        root.setTag("f", fluids.tags);
        data = CompactNbt.encode(root);
    }

    public Snapshot unpack() {
        NBTTagCompound root = CompactNbt.decode(data);
        List<ItemStack> items = decodePalette(root.getTagList("i", 10), PackedTransposerRecipe::decodeItem);
        List<FluidStack> fluids = decodePalette(root.getTagList("f", 10), FluidStack::loadFluidStackFromNBT);
        return new Snapshot(decode(inputs, items), decode(outputs, items),
                decode(inputFluids, fluids), decode(outputFluids, fluids));
    }

    public List<List<ItemStack>> itemView(boolean input) {
        return view(input ? inputs : outputs, snapshot -> input ? snapshot.inputs : snapshot.outputs);
    }

    public List<List<FluidStack>> fluidView(boolean input) {
        return view(input ? inputFluids : outputFluids,
                snapshot -> input ? snapshot.inputFluids : snapshot.outputFluids);
    }

    private <T> List<List<T>> view(int[][] slots, Function<Snapshot, List<List<T>>> selector) {
        List<List<T>> result = new ArrayList<>(slots.length);
        for (int slot = 0; slot < slots.length; slot++) {
            final int selectedSlot = slot;
            result.add(new TransposerAlternatives<>(slots[slot].length,
                    () -> selector.apply(unpack()).get(selectedSlot)));
        }
        return result;
    }

    private static NBTTagCompound encodeItem(ItemStack stack) {
        NBTTagCompound result = new NBTTagCompound();
        result.setTag("s", stack.writeToNBT(new NBTTagCompound()));
        result.setInteger("c", stack.getCount());
        result.setInteger("d", stack.getItemDamage());
        return result;
    }

    private static ItemStack decodeItem(NBTTagCompound tag) {
        NBTTagCompound stack = tag.getCompoundTag("s");
        ItemStack result = new ItemStack(Item.getByNameOrId(stack.getString("id")),
                tag.getInteger("c"), tag.getInteger("d"),
                stack.hasKey("ForgeCaps", 10) ? stack.getCompoundTag("ForgeCaps") : null);
        if (stack.hasKey("tag", 10)) result.setTagCompound(stack.getCompoundTag("tag"));
        return result;
    }

    private static <T> int[][] encode(List<List<T>> slots, Palette palette,
                                      Function<T, NBTTagCompound> encoder) {
        int[][] result = new int[slots.size()][];
        for (int slot = 0; slot < result.length; slot++) {
            List<T> alternatives = slots.get(slot);
            int[] references = new int[alternatives.size()];
            for (int i = 0; i < references.length; i++) {
                NBTTagCompound tag = encoder.apply(alternatives.get(i));
                Integer index = palette.indices.get(tag);
                if (index == null) {
                    index = palette.tags.tagCount();
                    palette.tags.appendTag(tag);
                    palette.indices.put(tag, index);
                }
                references[i] = index;
            }
            result[slot] = references;
        }
        return result;
    }

    private static <T> List<T> decodePalette(NBTTagList tags, Function<NBTTagCompound, T> decoder) {
        List<T> result = new ArrayList<>(tags.tagCount());
        for (int i = 0; i < tags.tagCount(); i++) result.add(decoder.apply(tags.getCompoundTagAt(i)));
        return result;
    }

    private static <T> List<List<T>> decode(int[][] slots, List<T> palette) {
        List<List<T>> result = new ArrayList<>(slots.length);
        for (int[] slot : slots) {
            List<T> alternatives = new ArrayList<>(slot.length);
            for (int reference : slot) alternatives.add(palette.get(reference));
            result.add(alternatives);
        }
        return result;
    }

    private static final class Palette {
        private final NBTTagList tags = new NBTTagList();
        private final Map<NBTTagCompound, Integer> indices = new HashMap<>();
    }

    public static final class Snapshot {
        public final List<List<ItemStack>> inputs;
        public final List<List<ItemStack>> outputs;
        public final List<List<FluidStack>> inputFluids;
        public final List<List<FluidStack>> outputFluids;

        private Snapshot(List<List<ItemStack>> inputs, List<List<ItemStack>> outputs,
                         List<List<FluidStack>> inputFluids, List<List<FluidStack>> outputFluids) {
            this.inputs = inputs;
            this.outputs = outputs;
            this.inputFluids = inputFluids;
            this.outputFluids = outputFluids;
        }
    }
}
