package com.github.cerealklla.nuclyus.portal.client;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lets any mod in the suite reuse {@link PortalPromptOverlay}'s "look at a block, see what a right
 * click does" hint for its own blocks -- added 2026-11-30, explicit user request: TinyWyrlds'
 * Dungeon Entrance door should show "Right Click to go deeper into the Dungeon" exactly the way an
 * exit portal shows "Right Click to use Portal". Client-only (lives under {@code .client}); register
 * from a mod's own {@code Dist.CLIENT} class. First match wins, checked before the built-in portal
 * hint, so a more specific block's own text takes priority.
 */
public final class BlockPromptRegistry {

    private record Entry(Predicate<BlockState> matches, Component text) {
    }

    private static final List<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private BlockPromptRegistry() {
    }

    public static void register(Predicate<BlockState> matches, Component text) {
        ENTRIES.add(new Entry(matches, text));
    }

    static Optional<Component> promptFor(BlockState state) {
        for (Entry entry : ENTRIES) {
            if (entry.matches().test(state)) {
                return Optional.of(entry.text());
            }
        }
        return Optional.empty();
    }
}
