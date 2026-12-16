package com.billadom.maidpatina.operation;

import com.billadom.maidpatina.ModTags;
import com.billadom.maidpatina.compat.CreatePatinaCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.Optional;

public enum BlockOperation {
    RUST_REMOVAL {
        @Override
        public boolean isTool(ItemStack stack) {
            return stack.is(ModTags.RUST_REMOVAL_TOOLS) || stack.canPerformAction(ItemAbilities.AXE_SCRAPE);
        }

        @Override
        public Optional<BlockState> result(BlockState state) {
            // NeoForge 1.21.1 removed Create's vanilla-table injection: CopperRegistries is now a
            // private HashBiMap and Create 6.0.10 ships its copper as NeoForge data maps
            // (data/neoforge/data_maps/block/oxidizables.json), as does Create: Patina 1.1.2 for
            // its machine families. DataMapHooks#getPreviousOxidizedStage reads the inverse of that
            // data map and falls back to the vanilla WeatheringCopper table, so vanilla, Create and
            // Create: Patina blocks all resolve here.
            // verified: neoforge-21.1.228 DataMapHooks#getPreviousOxidizedStage, create-1.21.1-6.0.10
            // CopperRegistries/CreateDatamapProvider + oxidizables.json, create-patina-1.21.1-1.1.2
            // oxidizables.json, 2026-12-15
            return Optional.ofNullable(DataMapHooks.getPreviousOxidizedStage(state.getBlock()))
                    .map(block -> block.withPropertiesOf(state));
        }

        @Override
        protected void playEffect(Level level, BlockPos pos, EntityMaid maid) {
            level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.levelEvent(null, LevelEvent.PARTICLES_SCRAPE, pos, 0);
        }
    },
    WAXING {
        @Override
        public boolean isTool(ItemStack stack) {
            return stack.is(Items.HONEYCOMB) || stack.is(ModTags.WAXING_ITEMS);
        }

        @Override
        public Optional<BlockState> result(BlockState state) {
            // NeoForge 1.21.1: waxing targets come from the WAXABLES data map, and the
            // NeoForge-patched HoneycombItem#getWaxed resolves through exactly this hook, so the
            // maid and the player share the same target set. Create 6.0.10 and Create: Patina 1.1.2
            // both ship data/neoforge/data_maps/block/waxables.json covering their copper families.
            // verified: neoforge-21.1.228 DataMapHooks#getBlockWaxed + patched HoneycombItem,
            // create-1.21.1-6.0.10 + create-patina-1.21.1-1.1.2 waxables.json, 2026-12-15
            return Optional.ofNullable(DataMapHooks.getBlockWaxed(state.getBlock()))
                    .map(block -> block.withPropertiesOf(state));
        }

        @Override
        protected void playEffect(Level level, BlockPos pos, EntityMaid maid) {
            level.levelEvent(null, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, pos, 0);
        }
    };

    public abstract boolean isTool(ItemStack stack);

    public abstract Optional<BlockState> result(BlockState state);

    protected abstract void playEffect(Level level, BlockPos pos, EntityMaid maid);

    public boolean canApply(Level level, BlockPos pos) {
        return result(level.getBlockState(pos)).isPresent();
    }

    public ItemStack findTool(EntityMaid maid) {
        IItemHandler inventory = maid.getAvailableInv(false);
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (isTool(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public boolean apply(EntityMaid maid, BlockPos pos, ItemStack tool) {
        Level level = maid.level();
        BlockState oldState = level.getBlockState(pos);
        Optional<BlockState> newState = result(oldState);
        if (newState.isEmpty() || !maid.canDestroyBlock(pos)) {
            return false;
        }

        // Create: Patina converts the whole fluid tank when its tool-weathering config is enabled,
        // otherwise it still swaps the single tank block while preserving the block entity, matching
        // what its AxeItem/HoneycombItem/SandPaperItem mixins do for players.
        // verified: create-patina-1.21.1-1.1.2 OxidizeUtil#applyToolWeathering, PatinaConfig, 2026-12-15
        if (CreatePatinaCompat.isFluidTank(level.getBlockEntity(pos))
                && CreatePatinaCompat.applyToolWeathering(oldState, newState.get(), level, pos,
                CreatePatinaCompat.isWholeTankToolWeatheringEnabled())) {
            playEffect(level, pos, maid);
            maid.swing(InteractionHand.MAIN_HAND);
            consume(tool, maid);
            return true;
        }

        // Create: Patina reuses the original block entity class under a different registered type,
        // so swapping the state can rebuild an empty block entity. Save the data first and restore
        // it below, mirroring OxidizeUtil#restoreOriginalBlockEntity.
        // verified: create-patina-1.21.1-1.1.2 OxidizeUtil, 2026-12-15
        BlockEntity oldEntity = level.getBlockEntity(pos);
        CompoundTag savedEntity = oldEntity != null ? oldEntity.saveWithFullMetadata(level.registryAccess()) : null;

        if (!level.setBlock(pos, newState.get(), Block.UPDATE_ALL_IMMEDIATE)) {
            return false;
        }

        if (savedEntity != null) {
            BlockEntity newEntity = level.getBlockEntity(pos);
            // Vanilla keeps the same instance when the new state accepts the old type; only reload
            // when the state swap created a different block entity of the same class.
            if (newEntity != null && newEntity != oldEntity && newEntity.getClass() == oldEntity.getClass()) {
                newEntity.loadWithComponents(savedEntity, level.registryAccess());
                newEntity.setChanged();
            }
        }

        playEffect(level, pos, maid);
        maid.swing(InteractionHand.MAIN_HAND);
        consume(tool, maid);
        return true;
    }

    private static void consume(ItemStack stack, EntityMaid maid) {
        if (stack.isDamageableItem()) {
            // 1.21.1 dropped the Consumer<LivingEntity> overload; the EquipmentSlot overload
            // broadcasts the break event itself.
            stack.hurtAndBreak(1, maid, EquipmentSlot.MAINHAND);
        } else {
            stack.shrink(1);
        }
    }
}
