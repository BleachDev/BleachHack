package org.bleachhack.util.world;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventPacket;
import org.bleachhack.eventbus.BleachSubscribe;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

public class ChunkProcessor {

	private ExecutorService executor;

	private int threads;
	private BiConsumer<ChunkPos, LevelChunk> loadChunkConsumer;
	private BiConsumer<ChunkPos, LevelChunk> unloadChunkConsumer;
	private BiConsumer<BlockPos, BlockState> updateBlockConsumer;

	public ChunkProcessor(int threads,
			BiConsumer<ChunkPos, LevelChunk> loadChunkConsumer,
			BiConsumer<ChunkPos, LevelChunk> unloadChunkConsumer,
			BiConsumer<BlockPos, BlockState> updateBlockConsumer) {
		this.threads = threads;
		this.loadChunkConsumer = loadChunkConsumer;
		this.unloadChunkConsumer = unloadChunkConsumer;
		this.updateBlockConsumer = updateBlockConsumer;
	}

	public void start() {
		executor = Executors.newFixedThreadPool(threads);
		BleachHack.eventBus.subscribe(this);
	}

	public void stop() {
		BleachHack.eventBus.unsubscribe(this);
		executor.shutdownNow();
		executor = null;
	}

	public void restartExecutor() {
		executor.shutdownNow();
		executor = Executors.newFixedThreadPool(threads);
	}

	public void submitAllLoadedChunks() {
		if (loadChunkConsumer != null) {
			for (LevelChunk chunk: WorldUtils.getLoadedChunks()) {
				executor.execute(() -> loadChunkConsumer.accept(chunk.getPos(), chunk));
			}
		}
	}

	@BleachSubscribe
	public void onReadPacket(EventPacket.Read event) {
		if (Minecraft.getInstance().world == null)
			return;
		
		if (updateBlockConsumer != null && event.getPacket() instanceof BlockUpdateS2CPacket) {
			BlockUpdateS2CPacket packet = (BlockUpdateS2CPacket) event.getPacket();

			executor.execute(() -> updateBlockConsumer.accept(packet.getPos(), packet.getState()));
		} else if (updateBlockConsumer != null && event.getPacket() instanceof ClientboundExplodePacket) {
			ClientboundExplodePacket packet = (ClientboundExplodePacket) event.getPacket();

			for (BlockPos pos: packet.getAffectedBlocks()) {
				executor.execute(() -> updateBlockConsumer.accept(pos, Blocks.AIR.getDefaultState()));
			}
		} else if (updateBlockConsumer != null && event.getPacket() instanceof ChunkDeltaUpdateS2CPacket) {
			ChunkDeltaUpdateS2CPacket packet = (ChunkDeltaUpdateS2CPacket) event.getPacket();

			packet.visitUpdates((pos, state) -> {
				BlockPos impos/*ter*/ = pos.toImmutable();
				executor.execute(() -> updateBlockConsumer.accept(impos, state));
			});
		} else if (loadChunkConsumer != null && event.getPacket() instanceof ChunkDataS2CPacket) {
			ChunkDataS2CPacket packet = (ChunkDataS2CPacket) event.getPacket();

			ChunkPos cp = new ChunkPos(packet.getChunkX(), packet.getChunkZ());
			LevelChunk chunk = new LevelChunk(Minecraft.getInstance().world, cp);
			chunk.loadFromPacket(packet.getChunkData().getSectionsDataBuf(), new CompoundTag(), packet.getChunkData().getBlockEntities(packet.getChunkX(), packet.getChunkZ()));

			executor.execute(() -> loadChunkConsumer.accept(cp, chunk));
		} else if (unloadChunkConsumer != null && event.getPacket() instanceof UnloadChunkS2CPacket) {
			UnloadChunkS2CPacket packet = (UnloadChunkS2CPacket) event.getPacket();

			ChunkPos cp = new ChunkPos(packet.pos().x, packet.pos().z);
			LevelChunk chunk = Minecraft.getInstance().world.getChunk(cp.x, cp.z);

			executor.execute(() -> unloadChunkConsumer.accept(cp, chunk));
		}
	}
}
