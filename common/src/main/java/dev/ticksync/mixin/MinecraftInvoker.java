package dev.ticksync.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftInvoker {
    @Invoker("startAttack")
    boolean ticksync$startAttack();

    @Invoker("startUseItem")
    void ticksync$startUseItem();
}
