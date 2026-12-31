package net.hamzahimself.forgedindamascus.client;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID, value = Dist.CLIENT)
public class ConfigCommand {

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(ForgedInDamascus.MOD_ID)
                .then(Commands.literal("config").executes(context -> {
                    Minecraft mc = Minecraft.getInstance();
                    // wait, or closing the chat also closes our screen
                    mc.tell(() -> mc.setScreen(new ConfigurationScreen(
                            ModList.get().getModContainerById(ForgedInDamascus.MOD_ID).orElseThrow(), null)));
                    return 1;
                })));
    }
}
