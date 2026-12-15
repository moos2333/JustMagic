package com.moos2333.justmagic.client;

import com.moos2333.justmagic.content.entities.EntitySpellProjectile;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ClientHandler {

    @SideOnly(Side.CLIENT)
    public static void registerEntityRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(
                EntitySpellProjectile.class,
                manager -> new RenderSpellProjectile(manager, Minecraft.getMinecraft().getRenderItem())
        );
    }
}