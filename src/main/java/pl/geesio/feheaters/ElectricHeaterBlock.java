package pl.geesio.feheaters;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.tconstruct.smeltery.block.component.OrientableSmelteryBlock;

import java.util.List;

public class ElectricHeaterBlock extends OrientableSmelteryBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public ElectricHeaterBlock(Properties properties) {
        super(properties, true, ElectricHeaterBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != FeHeaters.HEATER_ENTITY.get()) {
            return null;
        }
        return (world, pos, blockState, entity) -> ElectricHeaterBlockEntity.serverTick(world, pos, blockState, (ElectricHeaterBlockEntity) entity);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ElectricHeaterBlockEntity heater)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            HeaterEnergy energy = heater.getEnergy();
            player.displayClientMessage(Component.translatable("message.tconstructfeheaters.energy",
                String.format("%,d", energy.getEnergyStored()), String.format("%,d", energy.getMaxEnergyStored())), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
