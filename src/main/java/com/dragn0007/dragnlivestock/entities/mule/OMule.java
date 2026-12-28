package com.dragn0007.dragnlivestock.entities.mule;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.client.event.LivestockOverhaulClientEvent;
import com.dragn0007.dragnlivestock.common.gui.OMuleMenu;
import com.dragn0007.dragnlivestock.entities.ai.GroundTieGoal;
import com.dragn0007.dragnlivestock.entities.horse.OHorse;
import com.dragn0007.dragnlivestock.entities.horse.OHorseModel;
import com.dragn0007.dragnlivestock.entities.util.AbstractOMount;
import com.dragn0007.dragnlivestock.entities.util.LOAnims;
import com.dragn0007.dragnlivestock.entities.util.marking_layer.EquineEyeColorOverlay;
import com.dragn0007.dragnlivestock.entities.util.marking_layer.EquineMarkingOverlay;
import com.dragn0007.dragnlivestock.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Random;

public class OMule extends AbstractOMount implements GeoEntity {

	@Override
	public Vec3 getLeashOffset() {
		return new Vec3(0D, (double)this.getEyeHeight() * 0.9F, (double)(this.getBbWidth() * 1.1F));
		//              ^ Side offset                      ^ Height offset                   ^ Length offset
	}

	public OMule(EntityType<? extends OMule> type, Level level) {
		super(type, level);
	}

	public static final ResourceLocation LOOT_TABLE = new ResourceLocation(LivestockOverhaul.MODID, "entities/o_mule");
	public static final ResourceLocation VANILLA_LOOT_TABLE = new ResourceLocation("minecraft", "entities/mule");
	public static final ResourceLocation TFC_LOOT_TABLE = new ResourceLocation("tfc", "entities/mule");
	@Override
	public @NotNull ResourceLocation getDefaultLootTable() {
		if (ModList.get().isLoaded("tfc")) return TFC_LOOT_TABLE;
		else if (LivestockOverhaulCommonConfig.USE_VANILLA_LOOT.get()) return VANILLA_LOOT_TABLE;
		else return LOOT_TABLE;
	}

	@Override
	public Component getTypeName() {
		if (LivestockOverhaulCommonConfig.VANILLA_NAMES.get()) return Component.translatable("entity.minecraft.mule");
		else return super.getTypeName();
	}

	@Override
	public void openInventory(Player player) {
		if(player instanceof ServerPlayer serverPlayer && this.isTamed()) {
			NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider((containerId, inventory, p) ->
					new OMuleMenu(containerId, inventory, this.inventory, this), this.getDisplayName()), (data) -> {
				data.writeInt(this.getInventorySize());
				data.writeInt(this.getId());
			});
		}
	}

	@Override
	public boolean hurt(DamageSource pSource, float pAmount) {return super.hurt(pSource, pAmount);}

	public int getInventorySize() {
		if (this.hasChest()) return 18;
		else return 3;
	}

	@Override
	protected void randomizeAttributes(RandomSource pRandom) {}

	public static AttributeSupplier.Builder createBaseHorseAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.JUMP_STRENGTH)
				.add(Attributes.MAX_HEALTH, 53.0D)
				.add(Attributes.MOVEMENT_SPEED, 0.255F)
				.add(Attributes.ATTACK_DAMAGE, 2D);
	}

	public void randomizeAttributes() {
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.generateRandomMaxHealth());
		this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.generateRandomSpeed());
		this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(this.generateRandomJumpStrength());
	}

	@Override
	public void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new GroundTieGoal(this));

		this.goalSelector.addGoal(1, new HurtByTargetGoal(this));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4, true));
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 0.0F));
		this.goalSelector.addGoal(1, new BreedGoal(this, 1.0D, AbstractOMount.class));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25D));
		this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, Wolf.class, false));

		this.goalSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, entity ->
				entity.getType().is(LOTags.Entity_Types.WOLVES) && (entity instanceof TamableAnimal && !((TamableAnimal) entity).isTame()) && !this.isBaby()
		));

		this.goalSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, entity ->
				entity.getType().is(LOTags.Entity_Types.FOXES) && (entity instanceof TamableAnimal && !((TamableAnimal) entity).isTame()) && !this.isBaby()
		));
	}

	public float generateRandomMaxHealth() {
		return 17.0F + (float)this.random.nextInt(8) + (float)this.random.nextInt(9);
	}

	public double generateRandomJumpStrength() {
		return (double)0.3F + this.random.nextDouble() * 0.2D + this.random.nextDouble() * 0.2D + this.random.nextDouble() * 0.2D;
	}

	public double generateRandomSpeed() {
		return ((double)0.40F + this.random.nextDouble() * 0.3D + this.random.nextDouble() * 0.3D + this.random.nextDouble() * 0.3D) * 0.25D;
	}

	@Override
	public boolean canPerformRearing() {return false;}

	protected final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

	private <T extends GeoAnimatable> PlayState predicate(AnimationState<T> tAnimationState) {
		double x = this.getX() - this.xo;
		double z = this.getZ() - this.zo;
		double currentSpeed = this.getDeltaMovement().lengthSqr();
		double speedThreshold = 0.025;
		double speedRunThreshold = 0.02;
		double speedTrotThreshold = 0.015;
		double wagonSpeedRunThreshold = 0.09;
		double wagonSpeedTrotThreshold = 0.06;
		double movementSpeed = this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
		double animationSpeed = Math.max(0.1, movementSpeed);
		AnimationController<T> controller = tAnimationState.getController();

		boolean isMoving = (x * x + z * z) > 0.0001;
		boolean isMovingBackwards = false;
		boolean isLeftStrafing = false;
		boolean isRightStrafing = false;
		if (this.isVehicle() && isMoving && this.getControllingPassenger() != null) {
			isMovingBackwards = Objects.requireNonNull(this.getControllingPassenger()).zza < 0;
			isLeftStrafing = Objects.requireNonNull(this.getControllingPassenger()).xxa > 0.0001;
			isRightStrafing = Objects.requireNonNull(this.getControllingPassenger()).xxa < 0;
		}

		if ((!this.isTamed() || this.isWearingRodeoHarness()) && this.isVehicle() && !this.isJumping()) {
			controller.setAnimation(LOAnims.BUCK);
			controller.setAnimationSpeed(1.3);
		} else if (this.isJumping()) {
			controller.setAnimation(LOAnims.JUMP);
			controller.setAnimationSpeed(1.0);
		} else if (this.isInWater()) {
			controller.setAnimation(LOAnims.SWIM);
			controller.setAnimationSpeed(1.0);
		} else {
			if (isMoving && !isMovingBackwards) {

				//wagon control
				if (this.isNoAi() && !this.isVehicle()) {
					if (currentSpeed < wagonSpeedTrotThreshold) {
						controller.setAnimation(LOAnims.WALK);
						controller.setAnimationSpeed(Math.max(0.1, 0.80 * controller.getAnimationSpeed() + animationSpeed));
					} else if (currentSpeed > wagonSpeedTrotThreshold && currentSpeed < wagonSpeedRunThreshold) {
						controller.setAnimation(LOAnims.TROT);
						controller.setAnimationSpeed(Math.max(0.1, 0.78 * controller.getAnimationSpeed() + animationSpeed));
					} else if (currentSpeed > wagonSpeedRunThreshold) {
						controller.setAnimation(LOAnims.RUN);
						controller.setAnimationSpeed(Math.max(0.1, 0.78 * controller.getAnimationSpeed() + animationSpeed));
					} else {
						controller.setAnimation(LOAnims.TROT);
						controller.setAnimationSpeed(Math.max(0.1, 0.82 * controller.getAnimationSpeed() + animationSpeed));
					}

					//gallop
				} else if (this.isAggressive() || (this.isVehicle() && this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(SPRINT_SPEED_MOD)) || (!this.isVehicle() && currentSpeed > speedThreshold)) {
					controller.setAnimation(LOAnims.SPRINT);
					controller.setAnimationSpeed(Math.max(0.1, 0.82 * controller.getAnimationSpeed() + animationSpeed));

					//trot
				} else if ((this.isVehicle() && this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(TROT_SPEED_MOD)) || (!this.isVehicle() && currentSpeed > speedTrotThreshold)) {
					controller.setAnimationSpeed(Math.max(0.1, 0.78 * controller.getAnimationSpeed() + animationSpeed));
					if (isLeftStrafing) {
						controller.setAnimation(LOAnims.LEFT_TROT_STRAFE);
					} else if (isRightStrafing) {
						controller.setAnimation(LOAnims.RIGHT_TROT_STRAFE);
					} else {
						controller.setAnimation(LOAnims.TROT);
					}

					//canter
				} else if ((this.isVehicle() && !this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(WALK_SPEED_MOD) && !this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(SPRINT_SPEED_MOD) && !this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(TROT_SPEED_MOD))
						|| (!this.isVehicle() && currentSpeed > speedRunThreshold && currentSpeed < speedThreshold)) {
					if (isLeftStrafing) {
						controller.setAnimation(LOAnims.LEFT_TROT_STRAFE);
						controller.setAnimationSpeed(Math.max(0.1, 0.84 * controller.getAnimationSpeed() + animationSpeed));
					} else if (isRightStrafing) {
						controller.setAnimation(LOAnims.RIGHT_TROT_STRAFE);
						controller.setAnimationSpeed(Math.max(0.1, 0.84 * controller.getAnimationSpeed() + animationSpeed));
					} else {
						controller.setAnimation(LOAnims.RUN);
						controller.setAnimationSpeed(Math.max(0.1, 0.78 * controller.getAnimationSpeed() + animationSpeed));
						if (this.isOnSand())
							controller.setAnimationSpeed(Math.max(0.1, 0.75 * controller.getAnimationSpeed() + animationSpeed));
					}

					//walk
				} else if (this.isVehicle() && this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(WALK_SPEED_MOD)) {
					controller.setAnimationSpeed(Math.max(0.1, 0.83 * controller.getAnimationSpeed() + animationSpeed));
					if (isLeftStrafing) {
						controller.setAnimation(LOAnims.LEFT_WALK_STRAFE);
					} else if (isRightStrafing) {
						controller.setAnimation(LOAnims.RIGHT_WALK_STRAFE);
					} else {
						controller.setAnimation(LOAnims.WALK);
					}

					if (LivestockOverhaulClientEvent.HORSE_SPANISH_WALK_TOGGLE.isDown()) {
						controller.setAnimation(RawAnimation.begin().then("spanish_walk", Animation.LoopType.LOOP));
						controller.setAnimationSpeed(Math.max(0.1, 0.78 * controller.getAnimationSpeed() + animationSpeed));
					}
				} else {
					controller.setAnimationSpeed(Math.max(0.1, 0.80 * controller.getAnimationSpeed() + animationSpeed));
					if (isLeftStrafing) {
						controller.setAnimation(LOAnims.LEFT_WALK_STRAFE);
					} else if (isRightStrafing) {
						controller.setAnimation(LOAnims.RIGHT_WALK_STRAFE);
					} else {
						controller.setAnimation(LOAnims.WALK);
					}
				}

				//backwards movement
			} else if (this.isVehicle() && isMovingBackwards) {
				controller.setAnimation(LOAnims.BACKWARDS_WALK);
				controller.setAnimationSpeed(Math.max(0.1, 0.83 * controller.getAnimationSpeed() + animationSpeed));
				if (this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(WALK_SPEED_MOD))
					controller.setAnimationSpeed(Math.max(0.1, 0.76 * controller.getAnimationSpeed() + animationSpeed));

				//idle
			} else {
				if (this.isGroundTied() && LivestockOverhaulCommonConfig.GROUND_TIE.get())
					controller.setAnimation(LOAnims.GROUND_TIE);
				else
					controller.setAnimation(LOAnims.IDLE);
				controller.setAnimationSpeed(1.0);
			}
		}
		return PlayState.CONTINUE;
	}

	protected <T extends GeoAnimatable> PlayState emotePredicate(software.bernie.geckolib.core.animation.AnimationState<T> tAnimationState) {
		AnimationController<T> controller = tAnimationState.getController();
		if(tAnimationState.isMoving() || !this.shouldEmote) {
			controller.forceAnimationReset();
			controller.stop();
			this.shouldEmote = false;
			return PlayState.STOP;
		}
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "controller", 2, this::predicate));
		controllers.add(LOAnims.genericAttackAnimation(this, LOAnims.ATTACK));
		controllers.add(new AnimationController<>(this, "emoteController", 5, this::emotePredicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {return this.geoCache;}

	@Override
	public void playEmote(String emoteName, String loopType) {
		AnimationController<?> controller = this.getAnimatableInstanceCache().getManagerForId(this.getId()).getAnimationControllers().get("emoteController");
		controller.forceAnimationReset();
		controller.stop();
		controller.setAnimation(RawAnimation.begin().then(emoteName, Animation.LoopType.fromString(loopType)));
		this.shouldEmote = true;
	}

	public int maxSprint = 20 * LivestockOverhaulCommonConfig.BASE_HORSE_SPRINT_TIME.get();
	public int sprintTick = maxSprint;
	public int stockSprintAddition = 800;
	public int draftSprintAddition = 400;

	@Override
	public void tick() {
		super.tick();

		if (this.isOnSand()) {
			if (!this.hasSlownessEffect()) {
				this.applySlownessEffect();
			}
		} else {
			if (this.hasSlownessEffect()) {
				this.removeSlownessEffect();
			}
		}

		Entity controllingPassenger = this.getControllingPassenger();
		Entity entity = controllingPassenger;
		int sprintLeftInSeconds = sprintTick / 20;
		double x = this.getX() - this.xo;
		double z = this.getZ() - this.zo;
		boolean isMoving = (x * x + z * z) > 0.0001;

		if (this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(SPRINT_SPEED_MOD) && !(sprintTick <= 0) && this.hasControllingPassenger() && isMoving) {
			sprintTick--;
			if (controllingPassenger != null && !(sprintTick <= 0)) {
				if (this.level().isClientSide && sprintTick % 20 == 0 && controllingPassenger instanceof Player player && LivestockOverhaulClientConfig.HORSE_SPRINT_TIMER.get()) {
					player.displayClientMessage(Component.translatable("Sprint Left: " + sprintLeftInSeconds + "s").withStyle(ChatFormatting.GOLD), true);
				}
			}
		}

		if ((!this.getAttribute(Attributes.MOVEMENT_SPEED).hasModifier(SPRINT_SPEED_MOD) || !isMoving)) {
			if (((this.getBreed() == 0 && sprintTick < (maxSprint + stockSprintAddition)) ||
					(this.getBreed() == 2 && sprintTick < (maxSprint + draftSprintAddition)) ||
					(this.getBreed() == 1 && sprintTick < maxSprint)) && isMoving) {
				sprintTick++;
			} else if (((this.getBreed() == 0 && sprintTick < (maxSprint + stockSprintAddition)) ||
					(this.getBreed() == 2 && sprintTick < (maxSprint + draftSprintAddition)) ||
					(this.getBreed() == 1 && sprintTick < maxSprint)) && !isMoving) {
				sprintTick++;
				sprintTick++;
			}
		}

		if (sprintTick <= 0 && controllingPassenger != null) {
			AttributeInstance movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
			this.handleSpeedRequest(-1);
			movementSpeed.removeModifier(SPRINT_SPEED_MOD);
			if (controllingPassenger != null) {
				if (this.level().isClientSide && controllingPassenger instanceof Player player && LivestockOverhaulClientConfig.HORSE_SPRINT_TIMER.get()) {
					player.displayClientMessage(Component.translatable("Sprint Depleted").withStyle(ChatFormatting.DARK_RED), true);
				}
			}
		} else if (entity == null || !this.hasControllingPassenger()) {
			return;
		}
	}

	@Override
	public boolean canAddPassenger(Entity entity) {
		if (!(this.getBreed() == 2)) {
			return this.getPassengers().isEmpty();
		} else if (this.getBreed() == 2) {
			return this.getPassengers().size() < 2;
		} else {
			return false;
		}
	}

	@Override
	public LivingEntity getControllingPassenger() {
		LivingEntity firstPassenger = (LivingEntity) this.getFirstPassenger();
		if (firstPassenger != null && this.isSaddled()) return firstPassenger;
		return null;
	}

	@Override
	public void positionRider(Entity entity, Entity.MoveFunction moveFunction) {
		if (this.hasPassenger(entity)) {
			double offsetX = 0;
			double offsetY = 1.2;
			double offsetZ = -0.2;

			int i = this.getPassengers().indexOf(entity);

			if (this.getBreed() == 0) offsetY = 0.85;

			if (this.getBreed() == 1) {
				offsetY = 0.6;
				offsetZ = -0.1;
			}

			if (this.getBreed() == 2) {
				switch (i) {
					case 0:
						offsetY = 1.2;
						break;
					case 1:
						offsetY = 1.2;
						offsetZ = -0.7;
						break;
				}
			}

			double radYaw = Math.toRadians(this.getYRot());
			double offsetXRotated = offsetX * Math.cos(radYaw) - offsetZ * Math.sin(radYaw);
			double offsetYRotated = offsetY;
			double offsetZRotated = offsetX * Math.sin(radYaw) + offsetZ * Math.cos(radYaw);
			double x = this.getX() + offsetXRotated;
			double y = this.getY() + offsetYRotated;
			double z = this.getZ() + offsetZRotated;

			entity.setPos(x, y, z);
		}
	}

	@Override
	public SoundEvent getAmbientSound() {
		super.getAmbientSound();
		return SoundEvents.MULE_AMBIENT;
	}

	@Override
	public SoundEvent getDeathSound() {return SoundEvents.MULE_DEATH;}

	@Nullable
	@Override
	public SoundEvent getEatingSound() {return SoundEvents.MULE_EAT;}

	@Override
	public SoundEvent getHurtSound(DamageSource damageSource) {
		super.getHurtSound(damageSource);
		return SoundEvents.MULE_HURT;
	}

	@Override
	public SoundEvent getAngrySound() {
		super.getAngrySound();
		return SoundEvents.MULE_ANGRY;
	}

	public static final EntityDataAccessor<Integer> BREED = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public ResourceLocation getModelResource() {return MuleBreeds.breedFromOrdinal(getBreed()).resourceLocation;}
	public int getBreed() {return this.entityData.get(BREED);}
	public void setBreed(int breed) {this.entityData.set(BREED, breed);}

	public static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public int getVariant() {return this.entityData.get(VARIANT);}
	public void setVariant(int variant) {
		this.entityData.set(VARIANT, variant);
		this.entityData.set(VARIANT_TEXTURE, OHorseModel.Variant.variantFromOrdinal(variant).resourceLocation.toString());
	}
	public static final EntityDataAccessor<String> VARIANT_TEXTURE = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.STRING);
	public String getTextureResource() {return this.entityData.get(VARIANT_TEXTURE);}
	public void setVariantTexture(String variant) {this.entityData.set(VARIANT_TEXTURE, variant);}

	public static final EntityDataAccessor<Integer> OVERLAY = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public int getOverlayVariant() {return this.entityData.get(OVERLAY);}
	public void setOverlayVariant(int variant) {
		this.entityData.set(OVERLAY, variant);
		this.entityData.set(OVERLAY_TEXTURE, EquineMarkingOverlay.overlayFromOrdinal(variant).resourceLocation.toString());
	}
	public static final EntityDataAccessor<String> OVERLAY_TEXTURE = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.STRING);
	public String getOverlayLocation() {return this.entityData.get(OVERLAY_TEXTURE);}
	public void setOverlayVariantTexture(String variant) {this.entityData.set(OVERLAY_TEXTURE, variant);}

	public static final EntityDataAccessor<Integer> EYES = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public int getEyeVariant() {return this.entityData.get(EYES);}
	public void setEyeVariant(int eyeVariant) {this.entityData.set(EYES, eyeVariant);}

	public static final EntityDataAccessor<Integer> FEATHERING = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public int getFeathering() {return this.entityData.get(FEATHERING);}
	public void setFeathering(int feathering) {this.entityData.set(FEATHERING, feathering);}

	public static final EntityDataAccessor<ItemStack> FLOWER_ITEM = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.ITEM_STACK);
	public ItemStack getFlowerItem() {return this.entityData.get(FLOWER_ITEM);}
	public void setFlowerItem(ItemStack decorItem) {this.entityData.set(FLOWER_ITEM, decorItem);}

	public static final EntityDataAccessor<Integer> FLOWER_TYPE = SynchedEntityData.defineId(OMule.class, EntityDataSerializers.INT);
	public int getFlowerType() {return this.entityData.get(FLOWER_TYPE);}
	public void setFlowerType(int decompVariant) {this.entityData.set(FLOWER_TYPE, decompVariant);}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("Variant")) {this.setVariant(tag.getInt("Variant"));}
		if (tag.contains("Overlay")) {this.setOverlayVariant(tag.getInt("Overlay"));}
		if (tag.contains("Variant_Texture")) {this.setVariantTexture(tag.getString("Variant_Texture"));}
		if (tag.contains("Overlay_Texture")) {this.setOverlayVariantTexture(tag.getString("Overlay_Texture"));}
		if (tag.contains("Gender")) {this.setGender(tag.getInt("Gender"));}
		if (tag.contains("Breed")) {this.setBreed(tag.getInt("Breed"));}
		if (tag.contains("Feathering")) {this.setFeathering(tag.getInt("Feathering"));}
		if (tag.contains("Eyes")) {this.setEyeVariant(tag.getInt("Eyes"));}
		if (tag.contains("SprintTime")) {this.sprintTick = tag.getInt("SprintTime");}
		if (tag.contains("Flower_Type")) {this.setFlowerType(tag.getInt("Flower_Type"));}
		if(tag.contains("FlowerItem")) {
			ItemStack decorItem = ItemStack.of(tag.getCompound("FlowerItem"));
			this.setFlowerItem(decorItem);
		}
		this.dynamicCoatRolled = tag.getBoolean("DynamicCoatRolled");
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Variant", this.getVariant());
		tag.putInt("Overlay", this.getOverlayVariant());
		tag.putString("Variant_Texture", this.getTextureResource().toString());
		tag.putString("Overlay_Texture", this.getOverlayLocation().toString());
		tag.putInt("Gender", this.getGender());
		tag.putInt("Breed", this.getBreed());
		tag.putInt("Feathering", this.getFeathering());
		tag.putInt("Eyes", this.getEyeVariant());
		tag.putInt("SprintTime", this.sprintTick);
		tag.putInt("Flower_Type", this.getFlowerType());
		if(!this.getFlowerItem().isEmpty()) {
			tag.put("FlowerItem", this.getFlowerItem().save(new CompoundTag()));
		}
		tag.putBoolean("DynamicCoatRolled", this.dynamicCoatRolled);
	}

	@Override
	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor serverLevelAccessor, DifficultyInstance instance, MobSpawnType spawnType, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
		if (data == null) {
			data = new AgeableMobGroupData(0.2F);
		}
		Random random = new Random();
		this.setGender(random.nextInt(Gender.values().length));
		this.setBreed(random.nextInt(MuleBreeds.values().length));

		if (LivestockOverhaulCommonConfig.SPAWN_BY_BREED.get()) {
			this.setColor();
			this.setMarking();
			this.setFeatheringByBreed();
		} else {
			this.setVariant(random.nextInt(OHorseModel.Variant.values().length));
			this.setOverlayVariant(random.nextInt(EquineMarkingOverlay.values().length));
			this.setFeathering(random.nextInt(OHorse.Feathering.values().length));
		}

		if (LivestockOverhaulCommonConfig.EYES_BY_COLOR.get()) {
			this.setEyeColorByChance();
		} else {
			this.setEyeVariant(random.nextInt(EquineEyeColorOverlay.values().length));
		}

		this.randomizeAttributes();
		return super.finalizeSpawn(serverLevelAccessor, instance, spawnType, data, tag);
	}

	@Override
	public void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(VARIANT, 0);
		this.entityData.define(OVERLAY, 0);
		this.entityData.define(VARIANT_TEXTURE, OHorseModel.Variant.BAY.resourceLocation.toString());
		this.entityData.define(OVERLAY_TEXTURE, EquineMarkingOverlay.NONE.resourceLocation.toString());
		this.entityData.define(GENDER, 0);
		this.entityData.define(BREED, 0);
		this.entityData.define(FEATHERING, 0);
		this.entityData.define(EYES, 0);
		this.entityData.define(FLOWER_ITEM, ItemStack.EMPTY);
		this.entityData.define(FLOWER_TYPE, 0);
	}

	public void setFeatheringByBreed() {

		if (this.getBreed() == 0) {
			if (random.nextDouble() < 0.05) {
				this.setFeathering(2);
			} else if (random.nextDouble() < 0.50 && random.nextDouble() > 0.05) {
				this.setFeathering(1);
			} else if (random.nextDouble() > 0.50) {
				this.setFeathering(0);
			} else {
				this.setFeathering(0);
			}
		}

		if (this.getBreed() == 1) {
			if (random.nextDouble() < 0.05) {
				this.setFeathering(0);
			} else if (random.nextDouble() < 0.30 && random.nextDouble() > 0.05) {
				this.setFeathering(1);
			} else if (random.nextDouble() > 0.30) {
				this.setFeathering(2);
			} else {
				this.setFeathering(2);
			}
		}

		if (this.getBreed() == 2) {
			if (random.nextDouble() < 0.15) {
				this.setFeathering(0);
			} else if (random.nextDouble() < 0.50 && random.nextDouble() > 0.15) {
				this.setFeathering(2);
			} else if (random.nextDouble() > 0.50) {
				this.setFeathering(1);
			} else {
				this.setFeathering(1);
			}
		}

	}

	public void setEyeColorByChance() {

		//white, cream and mostly-white or bald mules have a better chance of gaining blue or green eyes
		if (this.getVariant() == 6 || this.getVariant() == 15 || this.getOverlayVariant() == 2 || this.getOverlayVariant() == 8
				|| this.getOverlayVariant() == 9 || this.getOverlayVariant() == 10 || this.getOverlayVariant() == 15
				|| this.getOverlayVariant() == 17 || this.getOverlayVariant() == 20 || this.getOverlayVariant() == 24
				|| this.getOverlayVariant() == 26 || this.getOverlayVariant() == 32 || this.getOverlayVariant() == 34
				|| this.getOverlayVariant() == 36 || this.getOverlayVariant() == 37 || this.getOverlayVariant() == 38
				|| this.getOverlayVariant() == 39) {
			if (random.nextDouble() < 0.005) {
				this.setEyeVariant(7 + this.getRandom().nextInt(9)); //heterochromic
			} else if (random.nextDouble() < 0.10 && random.nextDouble() > 0.005) {
				this.setEyeVariant(6); //green
			} else if (random.nextDouble() < 0.30 && random.nextDouble() > 0.10) {
				this.setEyeVariant(5); //blue
			} else if (random.nextDouble() > 0.30) {
				this.setEyeVariant(this.getRandom().nextInt(4)); //random (between dark brown and dark blue)
			} else {
				this.setEyeVariant(0);
			}
		} else {
			if (random.nextDouble() < 0.005) {
				this.setEyeVariant(7 + this.getRandom().nextInt(9));
			} else if (random.nextDouble() < 0.03 && random.nextDouble() > 0.005) {
				this.setEyeVariant(6);
			} else if (random.nextDouble() < 0.10 && random.nextDouble() > 0.03) {
				this.setEyeVariant(5);
			} else if (random.nextDouble() > 0.10) {
				this.setEyeVariant(this.getRandom().nextInt(4));
			} else {
				this.setEyeVariant(0);
			}
		}

	}

	public void setColor() {
		//mules tend to come in red/ bay, but can uncommonly come in other colors
		if (random.nextDouble() < 0.20) {
			this.setVariant(random.nextInt(OHorseModel.Variant.values().length));
		} else if (random.nextDouble() > 0.20) {
			this.setVariant(0);
		}
	}

	public void setMarking() {
		//mules dont usually come with markings but definitely can. They generally come with small ones
		if (random.nextDouble() < 0.20) {
			this.setOverlayVariant(random.nextInt(EquineMarkingOverlay.values().length));
		} else if (random.nextDouble() > 0.20) {
			int[] variants = {0,4,6,7,11,12,13,14,18,19,21,22,23,29,30,32,33,35,39,41,42,43};
			int randomIndex = new Random().nextInt(variants.length);
			this.setVariant(variants[randomIndex]);
		}
	}

	@Override
	public boolean canMate(Animal animal) {return false;}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {return null;}

	private boolean dynamicCoatRolled = false;
	@Override
	public void onAddedToWorld() {
		super.onAddedToWorld();
		if(!this.level().isClientSide() && !this.dynamicCoatRolled && LivestockOverhaulCommonConfig.DYNAMIC_RESOURCE_SPAWNS.get()) {
			dynamicCoatRolled = true;
			int id = this.getId();

			if (random.nextDouble() <= LivestockOverhaulCommonConfig.DYNAMIC_RESOURCE_SPAWN_PERCENT.get()) {
				if (!this.level().isClientSide()) {
					String coatDirectory = "base_colors/mule";
					if (this.getServer() instanceof DedicatedServer dedicatedServer) {
						MinecraftServer.ServerResourcePackInfo serverResourcePackInfo = dedicatedServer.getProperties().serverResourcePackInfo.orElse(null);
						if (serverResourcePackInfo != null)
							LONetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> this), new LONetwork.TextureRequest(id, coatDirectory, true));
					} else {
						this.setVariantTexture(LOUtils.getRandomClientCoat(coatDirectory).toString());
					}
				}
			}

			if (random.nextDouble() <= LivestockOverhaulCommonConfig.DYNAMIC_RESOURCE_PATTERN_SPAWN_PERCENT.get()) {
				if (!this.level().isClientSide()) {
					String patternDirectory = "pattern_overlays/mule";
					if (this.getServer() instanceof DedicatedServer dedicatedServer) {
						MinecraftServer.ServerResourcePackInfo serverResourcePackInfo = dedicatedServer.getProperties().serverResourcePackInfo.orElse(null);
						if (serverResourcePackInfo != null)
							LONetwork.INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> this), new LONetwork.TextureRequest(id, patternDirectory, true));
					} else {
						this.setOverlayVariantTexture(LOUtils.getRandomClientCoat(patternDirectory).toString());
					}
				}
			}

			if (this.getTextureResource().contains("missingno") || this.getTextureResource() == null)
				this.setVariantTexture(OHorseModel.Variant.variantFromOrdinal(this.getVariant()).resourceLocation.toString());
			if (this.getOverlayLocation().contains("missingno") || this.getOverlayLocation() == null)
				this.setOverlayVariantTexture(EquineMarkingOverlay.overlayFromOrdinal(this.getOverlayVariant()).resourceLocation.toString());
		}
	}
}
