package com.github.teamfossilsarcheology.fossil.client.gui.debug.instruction;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public abstract class Instruction {
    public final Type type;

    private Instruction(Type type) {
        this.type = type;
    }

    public static void encodeBuffer(List<Instruction> instructions, FriendlyByteBuf buf) {
        for (Instruction instruction : instructions) {
            buf.writeNbt(instruction.encodeTag());
        }
    }

    public CompoundTag encodeTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.name());
        return tag;
    }

    public static Instruction decodeFromTag(CompoundTag tag) {
        try {
            Type type = Type.valueOf(tag.getString("Type"));
            return switch (type) {
                case MOVE_TO -> WalkTo.decodeTag(tag);
                case FLY_TO -> FlyTo.decodeTag(tag);
                case FLY_LAND -> FlyLand.decodeTag(tag);
                case TELEPORT_TO -> TeleportTo.decodeTag(tag);
                case ATTACH_TO -> AttachTo.decodeTag(tag);
                case LEAP_ATTACK -> LeapAttack.decodeTag(tag);
                case LEAP_LAND -> LeapLand.decodeTag(tag);
                case PLAY_ANIM -> PlayAnim.decodeTag(tag);
                case IDLE -> Idle.decodeTag(tag);
                case SLEEP -> Sleep.decodeTag(tag);
                case SPRINT_TO -> SprintTo.decodeTag(tag);
            };
        } catch (RuntimeException e) {
            FossilMod.LOGGER.error("Could not read Instruction enum from tag: ", e);
            return new Idle(0);
        }
    }

    public static List<Instruction> decodeBuffer(FriendlyByteBuf buf) {
        List<Instruction> list = new ArrayList<>();
        while (buf.isReadable()) {
            try {
                CompoundTag tag = buf.readNbt();
                if (tag == null) {
                    continue;
                }
                list.add(decodeFromTag(tag));
            } catch (RuntimeException e) {
                FossilMod.LOGGER.error("Could not read Instruction enum from buffer: ", e);
                return List.of();
            }
        }
        return list;
    }

    public abstract static class MoveTo extends Instruction {
        public final BlockPos target;

        protected MoveTo(Instruction.Type type, BlockPos target) {
            super(type);
            this.target = target;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.put("Target", NbtUtils.writeBlockPos(target));
            return tag;
        }

        protected static BlockPos decode(CompoundTag tag) {
            return NbtUtils.readBlockPos(tag.getCompound("Target"));
        }

        @Override
        public String toString() {
            return type.name() + ": " + target.getX() + " " + target.getY() + " " + target.getZ();
        }
    }

    public static class TeleportTo extends MoveTo {
        public final int rotation;

        public TeleportTo(BlockPos target, int rotation) {
            super(Type.TELEPORT_TO, target);
            this.rotation = rotation;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putInt("Rotation", rotation);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new TeleportTo(decode(tag), tag.getInt("Rotation"));
        }
    }

    public static class AttachTo extends MoveTo {
        public final Direction direction;
        public final Vec3 location;

        public AttachTo(BlockPos target, Direction direction, Vec3 location) {
            super(Type.ATTACH_TO, target);
            this.direction = direction;
            this.location = location;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putInt("Direction", direction.ordinal());
            tag.putDouble("LocationX", location.x);
            tag.putDouble("LocationY", location.y);
            tag.putDouble("LocationZ", location.z);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new AttachTo(decode(tag), Direction.values()[tag.getInt("Direction")], new Vec3(tag.getDouble("LocationX"), tag.getDouble("LocationY"), tag.getDouble("LocationZ")));
        }

        @Override
        public String toString() {
            return super.toString() + " " + direction.name();
        }
    }

    public static class WalkTo extends MoveTo {

        public WalkTo(BlockPos target) {
            super(Type.MOVE_TO, target);
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new WalkTo(decode(tag));
        }
    }

    public static class SprintTo extends MoveTo {

        public SprintTo(BlockPos target) {
            super(Type.SPRINT_TO, target);
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new SprintTo(decode(tag));
        }
    }

    public static class FlyTo extends MoveTo {

        public FlyTo(BlockPos target) {
            super(Type.FLY_TO, target);
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new FlyTo(decode(tag));
        }
    }

    public static class FlyLand extends MoveTo {

        public FlyLand(BlockPos target) {
            super(Type.FLY_LAND, target);
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new FlyLand(decode(tag));
        }
    }

    public static class Sleep extends Instruction {
        public final int duration;

        public Sleep(int duration) {
            super(Type.SLEEP);
            this.duration = duration;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putInt("Duration", duration);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new Sleep(tag.getInt("Duration"));
        }

        @Override
        public String toString() {
            return type.name() + ": " + (duration / 20f);
        }
    }

    public static class LeapLand extends Instruction {
        public final Vec3 location;
        public final Vec3 locationAbove;

        public LeapLand(Vec3 location, Vec3 locationAbove) {
            super(Type.LEAP_LAND);
            this.location = location;
            this.locationAbove = locationAbove;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putDouble("LocationX", location.x);
            tag.putDouble("LocationY", location.y);
            tag.putDouble("LocationZ", location.z);
            tag.putDouble("LocationAboveX", locationAbove.x);
            tag.putDouble("LocationAboveY", locationAbove.y);
            tag.putDouble("LocationAboveZ", locationAbove.z);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new LeapLand(new Vec3(tag.getDouble("LocationX"), tag.getDouble("LocationY"), tag.getDouble("LocationZ")),
                    new Vec3(tag.getDouble("LocationAboveX"), tag.getDouble("LocationAboveY"), tag.getDouble("LocationAboveZ")));
        }

        @Override
        public String toString() {
            return type.name() + ": " + location;
        }
    }

    public static class LeapAttack extends Instruction {
        public final int targetId;

        public LeapAttack(int targetId) {
            super(Type.LEAP_ATTACK);
            this.targetId = targetId;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putInt("TargetId", targetId);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new LeapAttack(tag.getInt("TargetId"));
        }

        @Override
        public String toString() {
            return type.name() + ": " + targetId;
        }
    }

    public static class PlayAnim extends Instruction {
        public final String name;
        public final String controller;
        /**
         * Should it play for x ticks or loop x times
         */
        public final boolean timeBased;
        public final int count;
        private final String displayName;

        public PlayAnim(String name, String controller, boolean timeBased, int count) {
            super(Type.PLAY_ANIM);
            this.name = name;
            this.controller = controller;
            this.timeBased = timeBased;
            this.count = count;
            String[] split = name.split("\\.");
            this.displayName = split.length > 0 ? StringUtils.capitalize(split[split.length - 1]) : "";
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putString("Name", name);
            tag.putString("Controller", controller);
            tag.putBoolean("TimeBased", timeBased);
            tag.putInt("Count", count);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new PlayAnim(tag.getString("Name"), tag.getString("Controller"), tag.getBoolean("TimeBased"), tag.getInt("Count"));
        }

        @Override
        public String toString() {
            return type.name() + ": " + displayName + " " + timeBased + " " + count;
        }
    }

    public static class Idle extends Instruction {
        public final int duration;

        /**
         * @param duration in ticks
         */
        public Idle(int duration) {
            super(Type.IDLE);
            this.duration = duration;
        }

        @Override
        public CompoundTag encodeTag() {
            CompoundTag tag = super.encodeTag();
            tag.putInt("Duration", duration);
            return tag;
        }

        protected static Instruction decodeTag(CompoundTag tag) {
            return new Idle(tag.getInt("Duration"));
        }

        @Override
        public String toString() {
            return type.name() + ": " + (duration / 20f);
        }
    }

    public enum Type {
        MOVE_TO, FLY_TO, FLY_LAND, PLAY_ANIM, IDLE, TELEPORT_TO, LEAP_ATTACK, LEAP_LAND, ATTACH_TO, SLEEP, SPRINT_TO;
    }
}
