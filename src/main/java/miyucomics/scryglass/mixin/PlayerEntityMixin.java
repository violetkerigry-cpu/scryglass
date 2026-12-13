package miyucomics.scryglass.mixin;

import miyucomics.scryglass.misc.PlayerEntityMinterface;
import miyucomics.scryglass.misc.ScryglassState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("AddedMixinMembersNamePattern")
@Mixin(Player.class)
public class PlayerEntityMixin implements PlayerEntityMinterface {
	@Unique
	private Vec3 windowSize = Vec3.ZERO;
	@Unique
	private @NotNull ScryglassState scryglassState = new ScryglassState();

	@Override
	public @NotNull Vec3 getWindowSize() {
		return windowSize;
	}

	@Override
	public void setWindowSize(@NotNull Vec3 size) {
		windowSize = size;
	}

	@Override
	public @NotNull ScryglassState getScryglassState() {
		return scryglassState;
	}

	@Inject(method = "tick", at = @At("RETURN"))
	public void updateClient(CallbackInfo ci) {
		if (!((Entity) (Object) this).level().isClientSide) {
			//noinspection DataFlowIssue
			scryglassState.push((ServerPlayer) (Object) this);
		}
	}

	@Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
	public void saveData(CompoundTag compound, CallbackInfo ci) {
		compound.put("visions", scryglassState.serialize());
	}

	@Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
	public void readData(CompoundTag compound, CallbackInfo ci) {
		scryglassState = ScryglassState.deserialize(compound.getList("visions", Tag.TAG_COMPOUND));
	}
}
