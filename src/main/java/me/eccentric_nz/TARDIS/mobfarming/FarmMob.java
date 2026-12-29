package me.eccentric_nz.TARDIS.mobfarming;

import org.bukkit.entity.EntityType;

/**
 * Which room each mob goes to, and where in that room.
 */
public enum FarmMob {

    ALLAY(FarmRoom.ALLAY), AXOLOTL(FarmRoom.GEODE), BEE(FarmRoom.APIARY), CAMEL(FarmRoom.IISTUBIL),
    CHICKEN(FarmRoom.FARM, 3, -3), COW(FarmRoom.FARM, 3, 3), MOOSHROOM(FarmRoom.FARM, 3, 3),
    PIG(FarmRoom.FARM, -3, -3), SHEEP(FarmRoom.FARM, -3, 3),
    DONKEY(FarmRoom.STABLE), HORSE(FarmRoom.STABLE), MULE(FarmRoom.STABLE), SKELETON_HORSE(FarmRoom.STABLE), ZOMBIE_HORSE(FarmRoom.STABLE),
    FROG(FarmRoom.MANGROVE), HAPPY_GHAST(FarmRoom.HAPPY), LLAMA(FarmRoom.STALL), NAUTILUS(FarmRoom.NAUTILUS), PANDA(FarmRoom.BAMBOO),
    PARROT(FarmRoom.BIRDCAGE), POLAR_BEAR(FarmRoom.IGLOO), RABBIT(FarmRoom.HUTCH), SNIFFER(FarmRoom.PEN), STRIDER(FarmRoom.LAVA),
    SULFUR_CUBE(FarmRoom.SULPHUR), VILLAGER(FarmRoom.VILLAGE);

    public final FarmRoom farmRoom;
    public final int x;
    public final int z;

    FarmMob(FarmRoom farmRoom) {
        this(farmRoom, 0, 0);
    }

    FarmMob(FarmRoom farmRoom, int x, int z) {
        this.farmRoom = farmRoom;
        this.x = x;
        this.z = z;
    }

    static FarmMob of(EntityType type) {
        for (FarmMob mob : values()) {
            if (mob.name().equals(type.name())) {
                return mob;
            }
        }
        return null;
    }

    String achievement() {
        return switch (this) {
            case DONKEY, MULE, SKELETON_HORSE, ZOMBIE_HORSE -> "HORSE";
            case MOOSHROOM -> "MUSHROOM_COW";
            case VILLAGER -> null;
            default -> name();
        };
    }
}
