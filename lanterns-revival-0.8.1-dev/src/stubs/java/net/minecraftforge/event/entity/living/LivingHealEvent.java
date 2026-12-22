package net.minecraftforge.event.entity.living;
import net.minecraft.world.entity.LivingEntity;
public class LivingHealEvent { private final LivingEntity entity; private float amount; public LivingHealEvent(LivingEntity e,float a){entity=e;amount=a;} public LivingEntity getEntity(){return entity;} public float getAmount(){return amount;} public void setAmount(float a){amount=a;} }
