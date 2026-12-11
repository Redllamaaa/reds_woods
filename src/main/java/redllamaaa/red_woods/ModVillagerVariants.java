package redllamaaa.red_woods;

import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerType;

public final class ModVillagerVariants {
    public static final ResourceKey<VillagerType> FANTASY = ResourceKey.create(Registries.VILLAGER_TYPE, Red_woods.id("fantasy"));
    public static final ResourceKey<VillagerType> DWARVES = ResourceKey.create(Registries.VILLAGER_TYPE, Red_woods.id("dwarves"));

    private static final Map<String, ResourceKey<VillagerType>> TYPES = Map.of(
            "desert", VillagerType.DESERT,
            "fantasy", FANTASY,
            "dwarves", DWARVES,
            "jungle", VillagerType.JUNGLE,
            "plains", VillagerType.PLAINS,
            "savanna", VillagerType.SAVANNA,
            "snow", VillagerType.SNOW,
            "swamp", VillagerType.SWAMP,
            "taiga", VillagerType.TAIGA
    );

    private ModVillagerVariants() {
    }

    public static void init() {
        Registry.register(BuiltInRegistries.VILLAGER_TYPE, FANTASY, new VillagerType());
        Registry.register(BuiltInRegistries.VILLAGER_TYPE, DWARVES, new VillagerType());
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("villager")
                    .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                    .then(Commands.literal("variant")
                            .then(Commands.argument("targets", EntityArgument.entities())
                                    .then(Commands.argument("type", StringArgument.word())
                                            .suggests(SuggestLiteralString.suggestLiteral(TYPES.keySet().toArray(String[]::new)))
                                            .executes(ModVillagerVariants::setVariant)))));
        });
    }

    public static boolean setVariant(Villager villager, HolderGetter.Provider registries, String variant) {
        ResourceKey<VillagerType> type = TYPES.get(variant);
        if (type == null) {
            return false;
        }
        villager.setVillagerData(villager.getVillagerData().withType(registries, type));
        return true;
    }

    private static int setVariant(CommandContext<CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        String variant = StringArgument.getString(context, "type");
        int changed = 0;
        Collection<? extends Entity> targets = EntityArgument.getEntities(context, "targets");
        for (Entity target : targets) {
            if (target instanceof Villager villager && setVariant(villager, context.getSource().getServer().registryAccess(), variant)) {
                changed++;
            }
        }

        if (changed == 0) {
            context.getSource().sendFailure(Component.literal("No villagers were updated."));
            return 0;
        }

        int total = changed;
        context.getSource().sendSuccess(
                () -> Component.literal("Set " + total + " villager" + (total == 1 ? "" : "s") + " to " + variant + "."),
                true
        );
        return changed;
    }
}
