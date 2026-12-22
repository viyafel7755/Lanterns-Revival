package net.minecraft.world.entity.player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
public class Player extends LivingEntity { public CompoundTag getPersistentData(){return new CompoundTag();} public void sendSystemMessage(Component c){} }
