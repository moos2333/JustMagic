package com.moos2333.justmagic.client;

import com.moos2333.justmagic.content.entities.EntitySpellProjectile;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderSpellProjectile extends RenderSnowball<EntitySpellProjectile> {
    private static final ResourceLocation DRAGON_FIREBALL_TEXTURE =
            new ResourceLocation("textures/entity/enderdragon/dragon_fireball.png");

    private final ItemStack fire;
    private final ItemStack water;
    private final ItemStack wind;
    private final ItemStack earth;
    private final ItemStack light;
    private final ItemStack voidStack;
    private final ItemStack fallback;

    public RenderSpellProjectile(RenderManager manager, RenderItem itemRenderer) {
        super(manager, Items.SNOWBALL, itemRenderer);
        this.fire = new ItemStack(Items.FIRE_CHARGE);
        this.water = new ItemStack(Items.SNOWBALL);
        this.wind = new ItemStack(Items.FEATHER);
        this.earth = new ItemStack(Items.FIREWORK_CHARGE);
        this.light = new ItemStack(Items.GLOWSTONE_DUST);
        this.voidStack = new ItemStack(Items.FLINT);
        this.fallback = new ItemStack(Items.SNOWBALL);
    }

    @Override
    public void doRender(EntitySpellProjectile entity, double x, double y, double z, float entityYaw, float partialTicks) {
        if ("dark".equals(entity.getElement())) {
            renderDragonFireball(entity, x, y, z);
        } else {
            super.doRender(entity, x, y, z, entityYaw, partialTicks);
        }
    }

    private void renderDragonFireball(EntitySpellProjectile entity, double x, double y, double z) {
        GlStateManager.pushMatrix();
        this.bindTexture(DRAGON_FIREBALL_TEXTURE);
        GlStateManager.translate((float) x, (float) y, (float) z);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float) (this.renderManager.options.thirdPersonView == 2 ? -1 : 1) * -this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
        if (this.renderOutlines) {
            GlStateManager.enableColorMaterial();
            GlStateManager.enableOutlineMode(this.getTeamColor(entity));
        }
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferbuilder = tessellator.getBuffer();
        bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        bufferbuilder.pos(-0.5D, -0.25D, 0.0D).tex(0.0D, 1.0D).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(0.5D, -0.25D, 0.0D).tex(1.0D, 1.0D).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(0.5D, 0.75D, 0.0D).tex(1.0D, 0.0D).normal(0.0F, 1.0F, 0.0F).endVertex();
        bufferbuilder.pos(-0.5D, 0.75D, 0.0D).tex(0.0D, 0.0D).normal(0.0F, 1.0F, 0.0F).endVertex();
        tessellator.draw();
        if (this.renderOutlines) {
            GlStateManager.disableOutlineMode();
            GlStateManager.disableColorMaterial();
        }
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    @Override
    public ItemStack getStackToRender(EntitySpellProjectile entity) {
        ItemStack result;
        String element = entity.getElement();
        if (element == null) return fallback;
        switch (element) {
            case "fire": result = fire; break;
            case "water": result = water; break;
            case "wind": result = wind; break;
            case "earth": result = earth; break;
            case "light": result = light; break;
            case "void": result = voidStack; break;
            default: result = fallback; break;
        }
        return result.isEmpty() ? fallback : result;
    }
}
