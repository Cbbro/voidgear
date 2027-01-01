package com.example.voidgear;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/** An endless grid of hollow 33 block spheres, 3 blocks apart, about one in five of them white. */
public class SphereGenerator extends ChunkGenerator {
	public static final MapCodec<SphereGenerator> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
			.group(RegistryOps.retrieveElement(Biomes.THE_VOID))
			.apply(instance, instance.stable(SphereGenerator::new)));

	public static final int RADIUS = 16; // 33 blocks across
	public static final int SPACING = 2 * RADIUS + 1 + 3; // centre to centre: exactly 3 blocks of air between spheres
	public static final int CENTER_Y = 64; // of the sphere you arrive in
	public static final int FLOOR = -10; // relative to a sphere's centre
	private static final double INNER = 15.0;
	private static final double OUTER = 16.5;
	private static final int MIN_Y = -640;
	private static final int DEPTH = 1280;
	private static final int LOWEST_LAYER = -19;
	private static final int HIGHEST_LAYER = 15;

	public SphereGenerator(Holder.Reference<Biome> biome) {
		super(new FixedBiomeSource(biome));
	}

	public static boolean isWhite(int i, int j, int k) {
		if (i == 0 && j == 0 && k == 0) {
			return false;
		}

		long h = i * 341873128712L + j * 132897987541L + k * 42317861L;
		h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
		h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
		return Math.floorMod(h ^ (h >>> 31), 5L) == 0;
	}

	/** The block of the sphere grid at a position, or null for empty space. */
	private static BlockState blockAt(int i, int j, int k, int dx, int dy, int dz) {
		double distance = dx * dx + dy * dy + dz * dz;

		if (distance > OUTER * OUTER) {
			return null;
		}

		boolean white = isWhite(i, j, k);

		if (distance <= INNER * INNER) {
			return dy == FLOOR ? shell(white) : null;
		}

		// a breakable patch in the wall at floor level; the first sphere only has one
		boolean start = i == 0 && j == 0 && k == 0;

		if (Math.abs(dz) <= 1 && dy > FLOOR && dy <= FLOOR + 3 && (dx > 0 || !start)) {
			return (white ? Blocks.CONCRETE.lightGray() : Blocks.CONCRETE.gray()).defaultBlockState();
		}

		return shell(white);
	}

	private static BlockState shell(boolean white) {
		return (white ? VoidBlocks.WHITE_SHELL : VoidBlocks.BLACK_SHELL).defaultBlockState();
	}

	@Override
	public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState,
			StructureManager structureManager, BiomeManager biomeManager, WorldGenRegion region, Set<Holder<Biome>> biomes) {
		ChunkPos chunkPos = chunk.getPos();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		for (int x = chunkPos.getMinBlockX(); x <= chunkPos.getMaxBlockX(); x++) {
			for (int z = chunkPos.getMinBlockZ(); z <= chunkPos.getMaxBlockZ(); z++) {
				int i = Math.floorDiv(x + SPACING / 2, SPACING);
				int k = Math.floorDiv(z + SPACING / 2, SPACING);
				int dx = x - i * SPACING;
				int dz = z - k * SPACING;

				if (dx * dx + dz * dz > OUTER * OUTER) {
					continue;
				}

				for (int j = LOWEST_LAYER; j <= HIGHEST_LAYER; j++) {
					for (int dy = -RADIUS; dy <= RADIUS; dy++) {
						BlockState state = blockAt(i, j, k, dx, dy, dz);
						int y = CENTER_Y + j * SPACING + dy;

						if (state != null && y >= MIN_Y && y < MIN_Y + DEPTH) {
							chunk.setBlockState(pos.set(x, y, z), state);
						}
					}
				}
			}
		}

		return CompletableFuture.completedFuture(chunk);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
	}

	@Override
	public int getGenDepth() {
		return DEPTH;
	}

	@Override
	public int getSeaLevel() {
		return MIN_Y;
	}

	@Override
	public int getMinY() {
		return MIN_Y;
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState randomState) {
		return MIN_Y;
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level, RandomState randomState) {
		return new NoiseColumn(MIN_Y, new BlockState[0]);
	}

	@Override
	public void addDebugScreenInfo(List<String> info, RandomState randomState, BlockPos pos, SamplerContext context) {
	}
}
