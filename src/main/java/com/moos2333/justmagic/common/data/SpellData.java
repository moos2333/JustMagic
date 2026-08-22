package com.moos2333.justmagic.common.data;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import java.util.ArrayList;
import java.util.List;

public class SpellData {
    public final List<String> tags;
    public final float manaCost;
    public final float damage;
    public final int duration;

    public SpellData(List<String> tags, float manaCost, float damage, int duration) {
        this.tags = new ArrayList<>(tags);
        this.manaCost = manaCost;
        this.damage = damage;
        this.duration = duration;
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList tagList = new NBTTagList();
        for (String tag : tags) tagList.appendTag(new NBTTagString(tag));
        nbt.setTag("Tags", tagList);
        nbt.setFloat("ManaCost", manaCost);
        nbt.setFloat("Damage", damage);
        nbt.setInteger("Duration", duration);
        return nbt;
    }

    public static SpellData fromNBT(NBTTagCompound nbt) {
        if (nbt == null || !nbt.hasKey("Tags")) return null;
        NBTTagList tagList = (NBTTagList) nbt.getTag("Tags");
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < tagList.tagCount(); i++) {
            tags.add(tagList.getStringTagAt(i));
        }
        return new SpellData(tags, nbt.getFloat("ManaCost"), nbt.getFloat("Damage"), nbt.getInteger("Duration"));
    }
}