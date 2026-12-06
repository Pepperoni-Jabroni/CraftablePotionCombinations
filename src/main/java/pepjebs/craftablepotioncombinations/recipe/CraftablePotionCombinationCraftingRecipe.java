package pepjebs.craftablepotioncombinations.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class CraftablePotionCombinationCraftingRecipe extends CustomRecipe {

    // The recipe has no settings, so a single instance with "unit" codecs is all the serializer needs
    public static final CraftablePotionCombinationCraftingRecipe INSTANCE = new CraftablePotionCombinationCraftingRecipe();
    public static final RecipeSerializer<CraftablePotionCombinationCraftingRecipe> SERIALIZER =
            new RecipeSerializer<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE));

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int potionCount = 0;
        boolean hasEffect = false;
        Set<PotionContents> seen = new HashSet<>();
        for (var stack : input.items()) {
            if (stack.isEmpty()) continue;
            if (!stack.is(Items.POTION)) return false;
            potionCount++;
            var contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents == null) continue;
            // Two identical potions would just waste one, since the same effect doesn't stack (#3)
            if (!seen.add(contents)) return false;
            if (contents.getAllEffects().iterator().hasNext()) {
                hasEffect = true;
            }
        }
        // Need something to combine (2+ potions) and something to keep (at least one effect),
        // otherwise e.g. a lone water bottle turns into an effectless "Uncraftable Potion" (#5)
        return potionCount >= 2 && hasEffect;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        List<MobEffectInstance> statusEffects = new ArrayList<>();
        int colorR = 0;
        int colorG = 0;
        int colorB = 0;
        int potionCount = 0;
        ItemStack potion = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            var stack = input.getItem(i);
            var contents = stack.get(DataComponents.POTION_CONTENTS);
            if (stack.isEmpty() || contents == null) continue;
            contents.getAllEffects().forEach(statusEffects::add);
            int stackColor = contents.getColor();
            // getColor() is ARGB, so mask each channel (the alpha byte used to leak into red)
            colorR += stackColor >> 16 & 0xFF;
            colorG += stackColor >> 8 & 0xFF;
            colorB += stackColor & 0xFF;
            ++potionCount;
            potion = stack;
        }
        if (potionCount == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack result = potion.copyWithCount(1);
        int color = 0xFF000000
                | (colorR / potionCount << 16)
                | (colorG / potionCount << 8)
                | (colorB / potionCount);
        result.set(DataComponents.POTION_CONTENTS, new PotionContents(
                Optional.empty(), Optional.of(color), statusEffects, Optional.empty()));
        return result;
    }

    @Override
    public RecipeSerializer<CraftablePotionCombinationCraftingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainder = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        boolean firstPotion = true;
        for (int i = 0; i < input.size(); i++) {
            if (input.getItem(i).is(Items.POTION)) {
                if (!firstPotion) {
                    remainder.set(i, new ItemStack(Items.GLASS_BOTTLE));
                }
                firstPotion = false;
            }
        }
        return remainder;
    }
}
