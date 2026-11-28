package com.secondaryarmor;

import com.secondaryarmor.client.ClientNet;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Net {
    /** S2C: estado cosmético de un jugador (para dibujarlo). */
    public record Sync(int entity, List<ItemStack> items, int flags, boolean effects) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(SecondaryArmor.id("sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::entity,
                ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()), Sync::items,
                ByteBufCodecs.VAR_INT, Sync::flags,
                ByteBufCodecs.BOOL, Sync::effects, Sync::new);
        @Override public Type<Sync> type() { return TYPE; }
    }

    /** C2S: alternar un flag (0..11: visibilidad secundaria, visibilidad original, efecto). */
    public record Toggle(byte bit) implements CustomPacketPayload {
        public static final Type<Toggle> TYPE = new Type<>(SecondaryArmor.id("toggle"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Toggle> CODEC =
                StreamCodec.composite(ByteBufCodecs.BYTE, Toggle::bit, Toggle::new);
        @Override public Type<Toggle> type() { return TYPE; }
    }

    /** C2S: poner pieza en slot cosmético desde el inventario creativo. */
    public record CreativeSet(int slot, ItemStack stack) implements CustomPacketPayload {
        public static final Type<CreativeSet> TYPE = new Type<>(SecondaryArmor.id("creative_set"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CreativeSet> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CreativeSet::slot, ItemStack.OPTIONAL_STREAM_CODEC, CreativeSet::stack, CreativeSet::new);
        @Override public Type<CreativeSet> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent e) {
        PayloadRegistrar r = e.registrar("1");
        r.playToClient(Sync.TYPE, Sync.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientNet.handle(p)));
        r.playToServer(Toggle.TYPE, Toggle.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            int b = p.bit();
            if (b < 0 || b >= CosmeticData.BITS) return;
            if (b >= CosmeticData.FX && !Config.COSMETIC_EFFECTS.get()) return; // bloqueado por el servidor
            CosmeticData.get(ctx.player()).toggle(b);
        }));
        r.playToServer(CreativeSet.TYPE, CreativeSet.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            Player pl = ctx.player();
            int i = p.slot();
            ItemStack s = p.stack();
            if (!pl.isCreative() || i < 0 || i > 3 || s.getCount() > 1) return;
            if (!s.isEmpty() && !s.canEquip(CosmeticData.SLOTS[i], pl)) return;
            CosmeticData.get(pl).items.set(i, s);
        }));
    }
}
