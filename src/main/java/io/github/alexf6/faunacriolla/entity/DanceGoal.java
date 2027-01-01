package io.github.alexf6.faunacriolla.entity;

import io.github.alexf6.faunacriolla.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.EnumSet;

/**
 * El chigüiro oye música, se acerca y baila en dos patas mientras suene. Sirve cualquier bloque de la etiqueta
 * {@code faunacriolla:music_players}: un tocadiscos con una canción en marcha o un bloque, como el picó, cuyo estado
 * {@code playing} sea verdadero.
 */
class DanceGoal extends Goal {

    private static final int RANGE = 8;
    private static final int HEIGHT = 3;
    private static final int LISTEN_TICKS = 50;
    /** Bloques a los que se queda de la música. */
    private static final double CLOSE = 3.5;
    private static final int WALK_TICKS = 160;
    private static final String PLAYING = "playing";

    private final ChiguiroEntity capybara;
    private BlockPos music;
    private int wait;
    private int walked;

    DanceGoal(ChiguiroEntity capybara) {
        this.capybara = capybara;
        wait = capybara.getRandom().nextInt(LISTEN_TICKS);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    /** O({@value #RANGE}²·{@value #HEIGHT}) cada {@value #LISTEN_TICKS} ticks; cada chigüiro en un tick distinto. */
    @Override
    public boolean canUse() {
        if (--wait > 0 || capybara.isInWater() || !capybara.onGround()) {
            return false;
        }
        wait = reducedTickDelay(LISTEN_TICKS);
        music = null;
        for (BlockPos pos : BlockPos.withinBoxByManhattanDistance(capybara.blockPosition(), RANGE, HEIGHT, RANGE)) {
            if (isPlaying(capybara.level(), pos)) {
                music = pos.immutable();
                return true;
            }
        }
        return false;
    }

    static boolean isPlaying(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModTags.MUSIC_PLAYERS)) {
            return false;
        }
        if (level.getBlockEntity(pos) instanceof JukeboxBlockEntity jukebox) {
            return jukebox.getSongPlayer().isPlaying();
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof BooleanProperty flag && PLAYING.equals(flag.getName())) {
                return state.getValue(flag);
            }
        }
        return false;
    }

    @Override
    public void start() {
        walked = 0;
        capybara.getNavigation().moveTo(music.getX() + 0.5, music.getY(), music.getZ() + 0.5, 1.15);
    }

    @Override
    public boolean canContinueToUse() {
        return capybara.hurtTime == 0 && !capybara.isInWater() && !capybara.isOrderedToSit()
                && music.closerToCenterThan(capybara.position(), RANGE + 2.0) && isPlaying(capybara.level(), music);
    }

    @Override
    public void stop() {
        capybara.setDancing(false);
        capybara.getNavigation().stop();
    }

    @Override
    public void tick() {
        capybara.getLookControl().setLookAt(music.getX() + 0.5, music.getY() + 0.8, music.getZ() + 0.5);
        if (!capybara.isDancing() && (music.closerToCenterThan(capybara.position(), CLOSE)
                || ++walked > reducedTickDelay(WALK_TICKS) || capybara.getNavigation().isDone())) {
            capybara.getNavigation().stop();
            capybara.setDancing(true);
        }
    }
}
