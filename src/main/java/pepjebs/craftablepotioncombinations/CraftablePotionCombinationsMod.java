package pepjebs.craftablepotioncombinations;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import pepjebs.craftablepotioncombinations.recipe.CraftablePotionCombinationCraftingRecipe;

public class CraftablePotionCombinationsMod implements ModInitializer {

    public static final String MOD_ID = "craftablepotioncombinations";

    @Override
    public void onInitialize() {
        Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                Identifier.fromNamespaceAndPath(MOD_ID, "craftable_potion_combination"),
                CraftablePotionCombinationCraftingRecipe.SERIALIZER
        );
    }
}
