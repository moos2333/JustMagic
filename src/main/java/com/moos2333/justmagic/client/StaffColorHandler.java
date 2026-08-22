package com.moos2333.justmagic.client;

import com.moos2333.justmagic.api.IModularStaff;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ColorHandlerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = "justmagic")
public class StaffColorHandler implements IItemColor {
    @Override
    public int colorMultiplier(ItemStack stack, int tintIndex) {
        if (stack.getItem() instanceof IModularStaff) {
            return ((IModularStaff) stack.getItem()).getPartColor(stack, tintIndex);
        }
        return 0xFFFFFF;
    }

    @SubscribeEvent
    public static void registerColors(ColorHandlerEvent.Item event) {
        StaffColorHandler handler = new StaffColorHandler();
        Item staff = Item.REGISTRY.getObject(new ResourceLocation("justmagic", "staff"));
        Item battleStaff = Item.REGISTRY.getObject(new ResourceLocation("justmagic", "battle_staff"));
        if (staff != null) {
            event.getItemColors().registerItemColorHandler(handler, staff);
        }
        if (battleStaff != null) {
            event.getItemColors().registerItemColorHandler(handler, battleStaff);
        }
    }
}