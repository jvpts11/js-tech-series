/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.api.ComputersRegisterEvent;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextKey;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The single descriptor for a program known to the mod: its identity and CLI metadata, the OS platforms
 * and version it needs, the raw hardware minimums, how it runs, and where it may live. This merges what
 * used to be two parallel records ({@code program.Program} for CLI metadata and {@code os.ProgramDef}
 * for gating), so a program is described in one place and adding one no longer means editing many.
 *
 * <p>A program is gated on three independent things: the OS <em>platform</em> (and, within the Frames
 * family, its version rank), the raw hardware (CPU/VRAM/disk), and the {@link HostScope host} it may
 * live on. See {@link OsGating} and {@link OsRegistry}. Requirements do not depend on the hardware era.
 *
 * <p>The {@link #CODEC} keeps this JSON-serialisable so the built-in registrations can later move to a
 * datapack; today the source of truth is the Java registration through {@link ComputersRegisterEvent}.
 *
 * @param id           unique registry key (e.g. {@code jsc:nms})
 * @param commandName  the short word the Command Prompt's {@code run}/{@code programs} verbs use
 * @param displayName  the human name (English), the value datagen writes to {@link #titleKey()}
 * @param description  what it does, in one line of English, the value datagen writes to {@link #descriptionKey()}:
 *                     shown on its install disc, in the package manager and in the installed-programs list
 * @param preinstalled whether every compatible computer ships with it (no install step)
 * @param platforms    the OS platforms it supports (runs on any one of them)
 * @param minCpuMhz    minimum CPU clock in MHz (checked against the best installed CPU)
 * @param minVramMb    minimum VRAM in MB (checked against the total installed VRAM)
 * @param minDiskMb    disk footprint in MB the program needs free to install
 * @param kind         how it runs (foreground app or headless service)
 * @param minOsRank    the oldest place in a family's order this will run on, counting from one; zero for a
 *                     program that runs on any system of the platforms it names. Each system says where it
 *                     sits ({@link OsDef#familyRank()}), so this is a number against those, not a name
 * @param hostScope    which computer it may live on (any, a Crafting Computer, or the Mainframe)
 * @param iconId       base id for its per-OS icon sprites ({@code textures/gui/program/<path>/<os>.png})
 * @param minEra       the oldest hardware generation that may install it (a gate)
 * @param era          the generation the software was written in, never before {@code minEra}: what it ships on
 *                     and the year on its banner, never a gate; a 2010s tool can still run on 2000s hardware if
 *                     minEra allows
 * @param house        who wrote it, or {@link SoftwareHouse#BUNDLED} for a program credited to whichever
 *                     system or desktop ships it
 * @param ramMb        megabytes the program holds while it runs on a Legacy machine, grown on later eras
 *                     ({@link EraMemory}); 0 means what a program of its kind holds ({@link #legacyMb()})
 * @param requires     what it needs of the network's engine, checked when it is opened
 */
public record ProgramSpec(
        ResourceLocation id,
        String commandName,
        String displayName,
        String description,
        boolean preinstalled,
        Set<Platform> platforms,
        int minCpuMhz,
        int minVramMb,
        int minDiskMb,
        ProgramKind kind,
        int minOsRank,
        HostScope hostScope,
        ResourceLocation iconId,
        Era minEra,
        Era era,
        SoftwareHouse house,
        int ramMb,
        ProgramRequirement requires
) {

    /* A machine by its id; a bare name is one of this mod's own, as the data files write it. */
    private static final Codec<HostScope> HOST_SCOPE = Codec.STRING.comapFlatMap(id -> {
        final HostScope scope = HostScope.byId(id);
        return scope != null ? DataResult.success(scope) : DataResult.error(() -> "no machine is declared as " + id);
    }, HostScope::id);
    /*
     * A codec takes sixteen fields at most, so the name and the description travel as one pair of fields, and the
     * memory and what the program requires as another, written side by side in the same object as the rest.
     */
    public static final Codec<ProgramSpec> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(ProgramSpec::id),
            Codec.STRING.optionalFieldOf("command_name", "").forGetter(ProgramSpec::commandName),
            Codec.mapPair(Codec.STRING.optionalFieldOf("display_name", ""),
                            Codec.STRING.optionalFieldOf("description", ""))
                    .forGetter(spec -> Pair.of(spec.displayName(), spec.description())),
            Codec.BOOL.optionalFieldOf("preinstalled", false).forGetter(ProgramSpec::preinstalled),
            StableCodecs.byName(Platform.class).listOf().xmap(Set::copyOf, List::copyOf)
                    .fieldOf("platforms").forGetter(ProgramSpec::platforms),
            Codec.INT.optionalFieldOf("min_cpu_mhz", 0).forGetter(ProgramSpec::minCpuMhz),
            Codec.INT.optionalFieldOf("min_vram_mb", 0).forGetter(ProgramSpec::minVramMb),
            Codec.INT.optionalFieldOf("min_disk_mb", 0).forGetter(ProgramSpec::minDiskMb),
            StableCodecs.byName(ProgramKind.class).optionalFieldOf("kind", ProgramKind.APP).forGetter(ProgramSpec::kind),
            Codec.INT.optionalFieldOf("min_os_rank", 0).forGetter(ProgramSpec::minOsRank),
            HOST_SCOPE.optionalFieldOf("host_scope", HostScope.ANY).forGetter(ProgramSpec::hostScope),
            ResourceLocation.CODEC.optionalFieldOf("icon_id", ResourceLocation.fromNamespaceAndPath("jsc", "generic"))
                    .forGetter(ProgramSpec::iconId),
            EraCodecs.CODEC
                    .optionalFieldOf("min_era", HardwareEra.VINTAGE)
                    .forGetter(ProgramSpec::minEra),
            // Absent means "derive it from the OS rank", which the compact constructor does.
            EraCodecs.CODEC
                    .optionalFieldOf("era", null)
                    .forGetter(ProgramSpec::era),
            SoftwareHouse.CODEC.optionalFieldOf("house", SoftwareHouse.BUNDLED).forGetter(ProgramSpec::house),
            Codec.mapPair(Codec.INT.optionalFieldOf("ram_mb", 0),
                            ProgramRequirement.CODEC.optionalFieldOf("requires", ProgramRequirement.NONE))
                    .forGetter(spec -> Pair.of(spec.ramMb(), spec.requires()))
    ).apply(inst, (id, commandName, names, preinstalled, platforms, minCpuMhz, minVramMb, minDiskMb, kind,
                   minOsRank, hostScope, iconId, minEra, era, house, needs) -> new ProgramSpec(id, commandName,
            names.getFirst(), names.getSecond(), preinstalled, platforms, minCpuMhz, minVramMb, minDiskMb, kind,
            minOsRank, hostScope, iconId, minEra, era, house, needs.getFirst(), needs.getSecond())));

    /*
     * What a program that declares no memory holds on a Legacy machine, by what it is: a program installed on top is
     * the average one (about eight of them and the system fill a typical machine), a tool that ships with the system a
     * third of that, a service half, and a whole desktop a little more than one program.
     */
    private static final int UNDECLARED_APP_MB = 48;
    private static final int UNDECLARED_BUNDLED_MB = 16;
    private static final int UNDECLARED_SERVICE_MB = 24;
    private static final int UNDECLARED_DESKTOP_MB = 64;

    /**
     * Compact constructor: fills sensible defaults from the id (command name and display name from the
     * path, icon from the id) and takes an unmodifiable copy of the platform set.
     */
    public ProgramSpec {
        if (id == null) {
            throw new IllegalArgumentException("program id must not be null");
        }
        if (commandName == null || commandName.isBlank()) {
            commandName = id.getPath();
        }
        if (displayName == null || displayName.isBlank()) {
            displayName = titleCase(id.getPath());
        }
        if (description == null) {
            description = "";
        }
        if (kind == null) {
            kind = ProgramKind.APP;
        }
        if (hostScope == null) {
            hostScope = HostScope.ANY;
        }
        if (iconId == null) {
            iconId = id;
        }
        if (minEra == null) {
            minEra = HardwareEra.VINTAGE;
        }
        if (era == null) {
            era = eraFromRank(minOsRank);
        }
        // Nothing was written for machines older than any it runs on, whatever it left unsaid.
        if (!era.isAtLeast(minEra)) {
            era = minEra;
        }
        if (house == null) {
            house = SoftwareHouse.BUNDLED;
        }
        if (ramMb < 0) {
            ramMb = 0;
        }
        if (requires == null) {
            requires = ProgramRequirement.NONE;
        }
        platforms = Set.copyOf(platforms);
    }

    /**
     * The generation a program belongs to when nothing says otherwise, read off the Frames version it
     * needs: only-on-11 is Advanced, 10-or-later Standard, 7-or-later Transition, XP-or-later Legacy, anything
     * else Vintage. The built-in registrations override this per program; the rule is only the default for a
     * program that never said.
     */
    private static Era eraFromRank(final int minOsRank) {
        if (minOsRank >= 5) {
            return HardwareEra.ADVANCED;
        }
        if (minOsRank >= 4) {
            return HardwareEra.STANDARD;
        }
        if (minOsRank >= 3) {
            return HardwareEra.TRANSITION;
        }
        if (minOsRank >= 2) {
            return HardwareEra.LEGACY;
        }
        return HardwareEra.VINTAGE;
    }

    /**
     * Convenience factory for the common case: no CPU/VRAM minimum and the icon derived from the id. Keeps
     * the built-in registrations readable while the canonical constructor stays available for the rest. The name
     * and what the program does are said with {@link #named} and {@link #described}.
     */
    public static ProgramSpec of(final ResourceLocation id, final String commandName, final boolean preinstalled,
                                 final Set<Platform> platforms, final int minDiskMb, final ProgramKind kind,
                                 final int minOsRank, final HostScope hostScope) {
        return new ProgramSpec(id, commandName, "", "", preinstalled, platforms, 0, 0, minDiskMb,
                kind, minOsRank, hostScope, id, HardwareEra.VINTAGE, null,
                SoftwareHouse.BUNDLED, 0, ProgramRequirement.NONE);
    }

    /** The same program, called this in English. */
    public ProgramSpec named(final String english) {
        return new ProgramSpec(id, commandName, english, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, era, house, ramMb, requires);
    }

    /** The same program, saying what it does in one line of English. */
    public ProgramSpec described(final String english) {
        return new ProgramSpec(id, commandName, displayName, english, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, era, house, ramMb, requires);
    }

    /**
     * The same program, but only available from {@code era} onwards. Software cannot predate the
     * hardware generation it was written for: a desktop environment of the 2010s has no business
     * running on a machine of the 1990s.
     */
    public ProgramSpec withMinEra(final Era oldest) {
        return new ProgramSpec(id, commandName, displayName, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, oldest, era, house, ramMb, requires);
    }

    /**
     * The same program, stamped as written in {@code generation}. This decides the medium it ships on and
     * the year on its banner; it never gates where it installs, which stays {@link #minEra()}'s job.
     */
    public ProgramSpec withEra(final Era generation) {
        return new ProgramSpec(id, commandName, displayName, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, generation, house, ramMb,
                requires);
    }

    /** The same program, credited to {@code maker}: the name on its disc, its banner and its about line. */
    public ProgramSpec withHouse(final SoftwareHouse maker) {
        return new ProgramSpec(id, commandName, displayName, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, era, maker, ramMb, requires);
    }

    /**
     * The same program, holding {@code megabytes} of RAM while it runs on a machine of the Legacy era; on the other
     * eras it holds that much more or less, as {@link EraMemory} says.
     */
    public ProgramSpec withRam(final int megabytes) {
        return new ProgramSpec(id, commandName, displayName, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, era, house, megabytes, requires);
    }

    /**
     * The same program, needing {@code requirement} of the network's engine: a house's tool names the engine it is
     * written for, a portable one the capabilities it uses. It installs anywhere, and says what it did not find when
     * it is opened on a network that cannot give it that.
     */
    public ProgramSpec requiring(final ProgramRequirement requirement) {
        return new ProgramSpec(id, commandName, displayName, description, preinstalled, platforms, minCpuMhz,
                minVramMb, minDiskMb, kind, minOsRank, hostScope, iconId, minEra, era, house, ramMb, requirement);
    }

    /**
     * The megabytes this program holds on a machine of the Legacy era: what it declared, or for one that declared
     * nothing what a program of its kind holds, a tool that ships with the system less than one installed on top.
     */
    public int legacyMb() {
        if (ramMb > 0) {
            return ramMb;
        }
        return switch (kind) {
            case SERVICE, NETWORK_ENGINE -> UNDECLARED_SERVICE_MB;
            case DESKTOP_ENVIRONMENT -> UNDECLARED_DESKTOP_MB;
            default -> preinstalled ? UNDECLARED_BUNDLED_MB : UNDECLARED_APP_MB;
        };
    }

    /**
     * The megabytes this program holds while it runs on a machine of {@code era}: what it holds on a Legacy machine,
     * grown or shrunk by how much more memory that era's machines have. The same Files is a few megabytes on a
     * Vintage machine and gigabytes on an Advanced one, whichever system it ships with.
     */
    public int ramMbOn(@Nullable final Era era) {
        return EraMemory.scaled(legacyMb(), era);
    }

    /** The same, for a copy the machine may have built from source, which holds a little less (SourceAdvantage). */
    public int ramMbOn(@Nullable final Era era, final boolean builtHere) {
        return SourceAdvantage.of(this.ramMbOn(era), builtHere);
    }

    /** Who to credit where the program is shown: its own house, or {@code shipper} when it is bundled. */
    public SoftwareHouse houseOr(final SoftwareHouse shipper) {
        return house.or(shipper);
    }

    /**
     * The program's name as a sentence to translate, under {@link #titleKey()}: what a launcher, a title bar or a
     * list shows in the player's language, with the English it is declared with.
     */
    public TextKey name() {
        return TextKey.of(titleKey(), displayName);
    }

    /** The translation key for this program's display name, in vanilla {@code program.<ns>.<path>} form. */
    public String titleKey() {
        return "program." + id.getNamespace() + "." + id.getPath();
    }

    /** The translation key for what this program does, beside its name's: {@code program.<ns>.<path>.desc}. */
    public String descriptionKey() {
        return titleKey() + ".desc";
    }

    /** Whether a player installs this program (true) or it ships with the computer (false). */
    public boolean installable() {
        return !preinstalled;
    }

    /** A readable name from a path segment: {@code storage_insights} to {@code Storage Insights}. */
    private static String titleCase(final String path) {
        final String[] parts = path.split("_");
        final StringBuilder sb = new StringBuilder();
        for (final String p : parts) {
            if (p.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.toString();
    }
}
