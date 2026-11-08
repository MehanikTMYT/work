package net.swedz.mi_tweaks.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelIdentifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
 // port-26.1.2: ModelData импорт

import java.util.Optional;
import java.util.function.Function;

public final class BlockOverlayingItemRenderer extends BlockEntityWithoutLevelRenderer
{
	private final ModelIdentifier                itemModelLocation;
	private final Function<ItemStack, Optional<Block>> blockFromItemStackGetter;
	
	public BlockOverlayingItemRenderer(ModelIdentifier itemModelLocation, Function<ItemStack, Optional<Block>> blockFromItemStackGetter)
	{
		super(null, null);
		
		this.itemModelLocation = itemModelLocation;
		this.blockFromItemStackGetter = blockFromItemStackGetter;
	}
	
	@Override
	public void renderByItem(
			ItemStack stack, ItemDisplayContext displayContext,
			PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay
	)
	{
		ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
		
		poseStack.pushPose();
		
		poseStack.translate(0.5, 0.5, 0.5);
		BakedModel model = renderer.getItemModelShaper().getModelManager().getModel(itemModelLocation);
		renderer.render(stack, displayContext, isLeftHand(displayContext), poseStack, buffer, packedLight, packedOverlay, model);
		
		if(displayContext == ItemDisplayContext.GUI)
		{
			Optional<Block> blockOptional = blockFromItemStackGetter.apply(stack);
			if(blockOptional.isPresent())
			{
				poseStack.pushPose();
				poseStack.popPose();
				
				poseStack.translate(0, -0.37, 0);
				poseStack.scale(0.4f, 0.4f, 0.4f);
				poseStack.rotateAround(Axis.XP.rotationDegrees(30), 0.5f, 0.5f, 0.5f);
				poseStack.rotateAround(Axis.YP.rotationDegrees(225), 0.5f, 0.5f, 0.5f);
				BlockState blockState = blockOptional.get().defaultBlockState();
				// port-26.1.2: BlockRenderDispatcher перестроен в 26.x — требуется ручной рефакторинг рендера
				 // blockRenderer.renderSingleBlock(blockState, poseStack, buffer, packedLight, packedOverlay, ModelData.EMPTY, null);
			}
		}
		
		poseStack.popPose();
	}
	
	private static boolean isLeftHand(ItemDisplayContext context)
	{
		return context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ||
			   context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
	}
}
