package com.moos2333.justmagic.client;

import com.moos2333.justmagic.content.entities.EntitySpellProjectile;
import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderSpellProjectile extends RenderSnowball<EntitySpellProjectile> {
    private static final ItemStack FIRE = new ItemStack(Items.FIRE_CHARGE);
    private static final ItemStack WATER = new ItemStack(Items.SNOWBALL);
    private static final ItemStack WIND = new ItemStack(Items.FEATHER);
    private static final ItemStack EARTH = new ItemStack(Item.getItemFromBlock(Blocks.STONE));
    private static final ItemStack LIGHT = new ItemStack(Items.GLOWSTONE_DUST);
    private static final ItemStack DARK = new ItemStack(Item.getItemFromBlock(Blocks.OBSIDIAN));
    private static final ItemStack VOID = new ItemStack(Items.ENDER_PEARL);
    private static final ItemStack DEFAULT = new ItemStack(Items.SNOWBALL);

    public RenderSpellProjectile(RenderManager manager, RenderItem itemRenderer) {
        super(manager, Items.SNOWBALL, itemRenderer);
    }

    @Override
    public ItemStack getStackToRender(EntitySpellProjectile entity) {
        String element = entity.getElement();
        if (element == null) return DEFAULT;
        switch (element) {
            case "fire": return FIRE;
            case "water": return WATER;
            case "wind": return WIND;
            case "earth": return EARTH;
            case "light": return LIGHT;
            case "dark": return DARK;
            case "void": return VOID;
            default: return DEFAULT;
        }
    }
}
