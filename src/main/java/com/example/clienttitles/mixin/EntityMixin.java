package com.example.clienttitles.mixin;

import com.example.clienttitles.ClientTitles;
import com.example.clienttitles.TitleStore;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prepends the client-side title to a player's display name (used by name tags). */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void clienttitles$addTitle(CallbackInfoReturnable<Component> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof Player player)) return;
        if (!self.level().isClientSide()) return; // never touch the integrated server side

        TitleStore.Entry entry = TitleStore.get(player.getName().getString());
        if (entry == null) return;

        Component result = ClientTitles.styled(entry.title, entry.color)
                .copy()
                .append(Component.literal(" "))
                .append(cir.getReturnValue());
        cir.setReturnValue(result);
    }
}
