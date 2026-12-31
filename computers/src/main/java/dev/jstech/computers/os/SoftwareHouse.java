/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.ApiStatus;

/**
 * Who wrote a piece of software: the name a banner, a tooltip or a disc's README prints, and the legal form
 * a copyright line uses. The machines already come from named makers; the systems, desktops and programs
 * name theirs the same way, so a Linux distribution is not credited to the house that writes Frames.
 *
 * <p>A record rather than an enum so an add-on can bring its own house. {@link #BUNDLED} is the one that
 * is not a house: a program that ships with a system or a desktop is credited to whoever ships it, which
 * only the place showing it knows (see {@link DesktopEnvironmentDef#houseOf}).
 *
 * @param name      the short name, as printed beside a system or a program
 * @param legalName the form a copyright line prints, with the company suffix where the house has one
 */
@ApiStatus.Experimental
public record SoftwareHouse(String name, String legalName) {

    public static final Codec<SoftwareHouse> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("name").forGetter(SoftwareHouse::name),
            Codec.STRING.optionalFieldOf("legal_name", "").forGetter(SoftwareHouse::legalName)
    ).apply(inst, SoftwareHouse::new));

    /** The systems' house: MC-DOS, the Frames editions and their own tools. */
    public static final SoftwareHouse MIDSOFT = new SoftwareHouse("Midsoft", "Midsoft Corp.");
    /** The network operating system of the Vintage era. */
    public static final SoftwareHouse NOUVELL = new SoftwareHouse("Nouvell Networks", "Nouvell Networks Inc.");
    /** Ubuntu's house. */
    public static final SoftwareHouse AXIOMATIC = new SoftwareHouse("Axiomatic Ltd.", "Axiomatic Ltd.");
    /** Fedora's house, and the automation stack's. */
    public static final SoftwareHouse RED_CAP = new SoftwareHouse("Red Cap", "Red Cap Inc.");
    public static final SoftwareHouse DEBIAN_CIRCLE = new SoftwareHouse("Debian Circle", "the Debian Circle");
    public static final SoftwareHouse ARCH_COLLECTIVE = new SoftwareHouse("Arch Collective", "the Arch Collective");
    public static final SoftwareHouse GENTOO_FOUNDRY = new SoftwareHouse("Gentoo Foundry", "the Gentoo Foundry");
    public static final SoftwareHouse DAEMON_FOUNDATION =
            new SoftwareHouse("Daemon Foundation", "the Daemon Foundation");
    /** OpenBSD's house, named after the cipher the real project made. */
    public static final SoftwareHouse BLOWFISH_PROJECT =
            new SoftwareHouse("Blowfish Project", "the Blowfish Project");
    public static final SoftwareHouse BELLWETHER_LABS = new SoftwareHouse("Bellwether Labs", "Bellwether Labs");
    public static final SoftwareHouse OPEN_DESK_CONSORTIUM =
            new SoftwareHouse("Open Desk Consortium", "the Open Desk Consortium");
    public static final SoftwareHouse KDE_GUILD = new SoftwareHouse("KDE Guild", "the KDE Guild");
    public static final SoftwareHouse GNOME_TRUST = new SoftwareHouse("GNOME Trust", "the GNOME Trust");
    /** Cinnamon's house. */
    public static final SoftwareHouse SPEARMINT = new SoftwareHouse("Spearmint Linux", "Spearmint Linux");
    /** The crafting design tools: Crafting Manager, Craft Planner and the Pattern Studio. */
    public static final SoftwareHouse AUTODECK = new SoftwareHouse("Autodeck", "Autodeck Inc.");
    /** The drive maker's software: Storage Insights and the server storage services. */
    public static final SoftwareHouse VAULTIS = new SoftwareHouse("Vaultis", "Vaultis Storage Inc.");
    /** The hardware house's own network tools. */
    public static final SoftwareHouse JSC = new SoftwareHouse(Branding.HARDWARE_HOUSE, Branding.HARDWARE_HOUSE);
    /** The open house behind the Σ# compiler and its runtime, owned by nobody who sells hardware. */
    public static final SoftwareHouse SIGMA_FOUNDATION =
            new SoftwareHouse("Sigma Foundation", "the Sigma Foundation");
    /** The house behind Exposure, the editor that shows you every complaint at once. */
    public static final SoftwareHouse DAYLIGHT_FOUNDATION =
            new SoftwareHouse("Daylight Foundation", "the Daylight Foundation");
    /** The music player's house, which casts sound the way a foundry casts metal. */
    public static final SoftwareHouse VOIDSOFT = new SoftwareHouse("Voidsoft", "Voidsoft Inc.");
    /** NextgreIQL's house: an open group that writes the engine in the open, the next thing after the last. */
    public static final SoftwareHouse NEXTGRE =
            new SoftwareHouse("Nextgre", "the Nextgre Global Development Group");
    /** The house that makes its machines and its systems both, from the Quince System on. */
    public static final SoftwareHouse QUINCE = new SoftwareHouse("Quince", "Quince Inc.");
    /** The Prophet Database's house, which sees what a network will need before it needs it; YourIQL's from 2010. */
    public static final SoftwareHouse PROPHET = new SoftwareHouse("Prophet", "Prophet Corporation");
    /** YourIQL's own house, until Sun Mesosystems buys it in 2008. */
    public static final SoftwareHouse YOURIQL_AB = new SoftwareHouse("YourIQL AB", "YourIQL AB");
    /** Easy Disc Creator's house, which copies discs onto blanks. */
    public static final SoftwareHouse ROXA = new SoftwareHouse("Roxa", "Roxa Inc.");
    /** Teracoin's house, whose mark is a block being cut true: the wallet, the miner, the pool and the ASICs. */
    public static final SoftwareHouse BLOCKWRIGHT = new SoftwareHouse("Blockwright", "Blockwright Inc.");
    /** Solarix's house, and its SPARC machines', until Prophet buys it in 2010. */
    public static final SoftwareHouse SUN_MESOSYSTEMS = new SoftwareHouse("Sun Mesosystems", "Sun Mesosystems, Inc.");
    /** PK-UX's house, the UNIX of its Itanic machines. */
    public static final SoftwareHouse PAKARD = new SoftwareHouse("Pakard", "Pakard Development Company, L.P.");
    /** Droidix's house, and the Chromo browser's, TensorStream's and TensorServe's. */
    public static final SoftwareHouse DOODLE = new SoftwareHouse("Doodle", "Doodle LLC");
    /** Mosaik's house, a university's centre for supercomputing, where the first graphical browser was written. */
    public static final SoftwareHouse SUPERCRAFTING_CENTER = new SoftwareHouse("Supercrafting Center",
            "National Center for Supercrafting Applications");
    /** Netscope Navigator's house, the browser of the Legacy's first years. */
    public static final SoftwareHouse NETSCOPE = new SoftwareHouse("Netscope", "Netscope Communications Corp.");
    /** The ready-made websites' house, which sold sites on a disc to whoever had a server to put one on. */
    public static final SoftwareHouse NETSMITH = new SoftwareHouse("Netsmith", "Netsmith Web Works");
    /** Postie's house, the makers of the API explorer every web team keeps open. */
    public static final SoftwareHouse POSTIE_LABS = new SoftwareHouse("Postie Labs", "Postie Labs, Inc.");
    /** PC Elsewhere's, the remote-control program of the Frames 95 days. */
    public static final SoftwareHouse SEMANTIC = new SoftwareHouse("Semantic", "Semantic Corp.");
    /** TeamPeeker's, the remote control anyone can use. */
    public static final SoftwareHouse TEAMPEEKER = new SoftwareHouse("TeamPeeker", "TeamPeeker GmbH");
    /** The VNC viewer's, the research lab that gave VNC away. */
    public static final SoftwareHouse OLIVINE_LAB = new SoftwareHouse("Olivine Research Lab",
            "the Olivine Research Lab");
    /** Fireferret's house, the foundation that carried Navigator's code on. */
    public static final SoftwareHouse FIREFERRET_FOUNDATION = new SoftwareHouse("Fireferret Foundation",
            "Fireferret Foundation");
    /** Nerdbench's house, and those of 3DMarc and Morton SysInfo before it. */
    public static final SoftwareHouse GIBBON_LABS = new SoftwareHouse("Gibbon Labs", "Gibbon Labs");
    public static final SoftwareHouse FUTUREMARC = new SoftwareHouse("Futuremarc", "Futuremarc Corporation");
    public static final SoftwareHouse MORTON = new SoftwareHouse("Pete Morton Computing", "Pete Morton Computing");
    /** PyLantern's house. */
    public static final SoftwareHouse METTA = new SoftwareHouse("Metta", "");
    /** A university lab, the house of the AI frameworks of the Vintage to the Standard: NeuroSim to Espresso. */
    public static final SoftwareHouse STUTTGARD_LAB = new SoftwareHouse("Stuttgard Lab", "");
    /** OpenCompute's house, the compute toolkit for every maker's cards. */
    public static final SoftwareHouse CHRONOS_GROUP = new SoftwareHouse("Chronos Group", "the Chronos Group");
    /** vServe's: an open project, its inference service kept by whoever works on it. */
    public static final SoftwareHouse VSERVE_PROJECT = new SoftwareHouse("vServe Project", "the vServe Project");
    /** NetBSD's house. */
    public static final SoftwareHouse FLAGSTAFF_FOUNDATION =
            new SoftwareHouse("Flagstaff Foundation", "the Flagstaff Foundation");
    /** NixOS's house, the community that keeps Nix and its packages. */
    public static final SoftwareHouse NIX_COMMONS = new SoftwareHouse("Nix Commons", "the Nix Commons");
    /** CachyOS's house, the team that builds Arch's packages again for the newer processors. */
    public static final SoftwareHouse CACHY_WORKS = new SoftwareHouse("Cachy Works", "the Cachy Works team");
    /** Quizkit's house, the maker of the quantum computers it drives. */
    public static final SoftwareHouse IMB = new SoftwareHouse("IMB", "Intelligent Machine Business");
    /** The house of the Brent models. */
    public static final SoftwareHouse NEUROTIC = new SoftwareHouse("Neurotic", "");
    /** The house of the GFT models. */
    public static final SoftwareHouse CLOSEDAI = new SoftwareHouse("ClosedAI", "");
    /** Vim's: nobody's company, the people who keep it. */
    public static final SoftwareHouse VIM_VOLUNTEERS = new SoftwareHouse("Vim Volunteers", "the Vim Volunteers");
    /** Emacs's, kept in common by whoever writes for it. */
    public static final SoftwareHouse EMACS_COMMONS = new SoftwareHouse("Emacs Commons", "the Emacs Commons");

    /** Not a house: the program is credited to the system or desktop that ships it. */
    public static final SoftwareHouse BUNDLED = new SoftwareHouse("", "");

    public SoftwareHouse {
        if (name == null) {
            name = "";
        }
        if (legalName == null || legalName.isBlank()) {
            legalName = name;
        }
    }

    /** Whether this stands for "whoever ships it" rather than a house of its own. */
    public boolean bundled() {
        return name.isEmpty();
    }

    /** This house, or {@code fallback} when this is {@link #BUNDLED}. */
    public SoftwareHouse or(final SoftwareHouse fallback) {
        return bundled() ? fallback : this;
    }
}
