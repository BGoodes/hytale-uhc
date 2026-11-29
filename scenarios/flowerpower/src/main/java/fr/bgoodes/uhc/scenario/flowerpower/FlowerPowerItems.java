package fr.bgoodes.uhc.scenario.flowerpower;

import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.item.config.ItemQuality;
import com.hypixel.hytale.server.core.inventory.ItemStack;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

class FlowerPowerItems {

    private static final int FLOWER_TAG = AssetRegistry.getOrCreateTagIndex("Family=Flower");

    private static final Set<String> EXCLUDED_QUALITIES = Set.of("Developer", "Technical", "Template", "Tool", "Debug");
    private static final Set<String> EXCLUDED_CATEGORIES = Set.of("Blocks.Portals", "Blocks.Fluids");
    private static final String TOOL_CATEGORY = "Tool";

    private final List<Item> items = Item.getAssetMap().getAssetMap().values().stream()
            .filter(FlowerPowerItems::isObtainable)
            .toList();

    static boolean isFlower(String id) {
        return BlockType.getAssetMap().getKeysForTag(FLOWER_TAG).contains(id);
    }

    ItemStack random() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Item item = items.get(random.nextInt(items.size()));

        return new ItemStack(item.getId(), random.nextInt(item.getMaxStack()) + 1);
    }

    private static boolean isObtainable(Item item) {
        return !item.isState()
                && !item.isVariant()
                && !isFlower(item.getId())
                && hasValidQuality(item)
                && hasValidCategories(item)
                && isValidBlock(item);
    }

    private static boolean hasValidQuality(Item item) {
        ItemQuality quality = ItemQuality.getAssetMap().getAsset(item.getQualityIndex());

        return quality == null || !EXCLUDED_QUALITIES.contains(quality.getId());
    }

    private static boolean hasValidCategories(Item item) {
        String[] categories = item.getCategories();

        if (categories == null || categories.length == 0) {
            return false;
        }

        for (String category : categories) {
            if (category.startsWith(TOOL_CATEGORY) || EXCLUDED_CATEGORIES.contains(category)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isValidBlock(Item item) {
        BlockType block = item.getBlockId() != null ? BlockType.getAssetMap().getAsset(item.getBlockId()) : null;

        return block == null || block.getGathering() != null;
    }
}
