package com.secondaryarmor;

import com.secondaryarmor.client.ClientUI;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(SecondaryArmor.MODID)
public class SecondaryArmor {
    public static final String MODID = "secondaryarmor";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    /** Inventario cosmético del jugador (4 piezas + flags de visibilidad). Se copia al morir (si keepInventory). */
    public static final Supplier<AttachmentType<CosmeticData>> DATA = ATTACHMENTS.register("data",
            () -> AttachmentType.serializable(() -> new CosmeticData()).copyOnDeath().build());

    public SecondaryArmor(IEventBus modBus, ModContainer container) {
        ATTACHMENTS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modBus.addListener(Net::register);
        ServerEvents.register();
        if (FMLEnvironment.dist.isClient()) ClientUI.init();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
