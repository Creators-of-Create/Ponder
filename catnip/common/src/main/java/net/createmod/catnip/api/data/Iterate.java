package net.createmod.catnip.api.data;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

public class Iterate {

	public static final boolean[] trueAndFalse = {true, false};
	public static final boolean[] falseAndTrue = {false, true};
	public static final int[] zeroAndOne = {0, 1};
	public static final int[] positiveAndNegative = {1, -1};
	public static final Direction[] directions = Direction.values();
	public static final Direction[] horizontalDirections = getHorizontals();
	public static final Axis[] axes = Axis.values();
	public static final EnumSet<Axis> axisSet = EnumSet.allOf(Axis.class);

	private static Direction[] getHorizontals() {
		Direction[] directions = new Direction[4];
		for (int i = 0; i < 4; i++)
			directions[i] = Direction.from2DDataValue(i);
		return directions;
	}

	public static Direction[] directionsInAxis(Axis axis) {
		return switch (axis) {
			case X -> new Direction[]{Direction.EAST, Direction.WEST};
			case Y -> new Direction[]{Direction.UP, Direction.DOWN};
			case Z -> new Direction[]{Direction.SOUTH, Direction.NORTH};
		};
	}

	public static List<BlockPos> hereAndBelow(BlockPos pos) {
		return Arrays.asList(pos, pos.below());
	}

	public static List<BlockPos> hereBelowAndAbove(BlockPos pos) {
		return Arrays.asList(pos, pos.below(), pos.above());
	}

	public static <T> T cycleValue(List<T> list, T current) {
		int currentIndex = list.indexOf(current);
		if (currentIndex == -1) {
			throw new IllegalArgumentException("Current value not found in list");
		}
		int nextIndex = (currentIndex + 1) % list.size();
		return list.get(nextIndex);
	}

}
