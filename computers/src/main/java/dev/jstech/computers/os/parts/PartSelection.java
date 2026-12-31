/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * The boxes a setup shows ticked, as a player ticks and clears them: a part brings the one it stands under with it, and
 * takes the ones under it away; one the program cannot go without, or that cannot go on this machine, does not change.
 */
public final class PartSelection {

    private final String program;
    private final Set<String> blocked;
    private final Set<String> chosen;

    private static final int KB_PER_MB = 1_024;

    /**
     * The selection a setup begins with.
     *
     * @param begin   the parts ticked at first
     * @param blocked the parts that cannot go on this machine
     */
    public PartSelection(final String program, final Collection<String> begin, final Collection<String> blocked) {
        this.program = program;
        this.blocked = Set.copyOf(blocked);
        this.chosen = new LinkedHashSet<>(ProgramParts.settled(program, begin));
        this.chosen.removeIf(part -> this.blocked.contains(part) && !needed(part));
    }

    /** Whether that part is ticked. */
    public boolean has(final String part) {
        return this.chosen.contains(part);
    }

    /** Whether the player may change that part. */
    public boolean free(final String part) {
        return !needed(part) && !this.blocked.contains(part);
    }

    /** Ticks a part that is clear and clears one that is ticked; false for one that does not change. */
    public boolean toggle(final String part) {
        if (ProgramParts.part(this.program, part) == null || !free(part)) {
            return false;
        }
        if (this.chosen.contains(part)) {
            this.clear(part);
        } else {
            this.tick(part);
        }
        return true;
    }

    /** The parts ticked, in the order the setup lists them. */
    public List<String> parts() {
        return ProgramParts.of(this.program).stream().map(ProgramPart::id).filter(this.chosen::contains).toList();
    }

    /** What the parts ticked take, less the ones in {@code there} already, in whole megabytes. */
    public int sizeMb(final ToIntFunction<ProgramPart> sizeKb, final Collection<String> there) {
        return (this.sizeKb(sizeKb, there) + KB_PER_MB - 1) / KB_PER_MB;
    }

    /** The same in kilobytes. */
    public int sizeKb(final ToIntFunction<ProgramPart> sizeKb, final Collection<String> there) {
        final Set<String> skip = new HashSet<>(there);
        return ProgramParts.of(this.program).stream().filter(part -> has(part.id()) && !skip.contains(part.id()))
                .mapToInt(sizeKb).sum();
    }

    private boolean needed(final String part) {
        final ProgramPart known = ProgramParts.part(this.program, part);
        return known != null && known.required();
    }

    /* A part ticked stands on its parent, and one that only holds others is ticked with every one of them it can. */
    private void tick(final String part) {
        final ProgramPart known = ProgramParts.part(this.program, part);
        if (!known.parent().isEmpty() && !has(known.parent())) {
            this.chosen.add(known.parent());
        }
        this.chosen.add(part);
        if (known.sizeKb() == 0 && !known.bringsProgram()) {
            under(part).stream().filter(each -> free(each.id())).forEach(each -> this.chosen.add(each.id()));
        }
    }

    private void clear(final String part) {
        this.chosen.remove(part);
        under(part).forEach(each -> this.clear(each.id()));
        // One that only holds others goes with the last of them.
        final ProgramPart known = ProgramParts.part(this.program, part);
        final ProgramPart above = ProgramParts.part(this.program, known.parent());
        if (above != null && above.sizeKb() == 0 && !above.bringsProgram() && has(above.id())
                && under(above.id()).stream().noneMatch(each -> has(each.id()))) {
            this.chosen.remove(above.id());
        }
    }

    private List<ProgramPart> under(final String part) {
        return ProgramParts.of(this.program).stream().filter(each -> each.parent().equals(part)).toList();
    }
}
