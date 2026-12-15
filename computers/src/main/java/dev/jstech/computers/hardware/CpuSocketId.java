/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.Locale;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * The socket a processor sits in, and the one a board offers it: a CPU fits a board when the two are the same.
 *
 * <p>An id rather than a closed set, so that a mod bringing processors of its own can bring the socket they sit
 * in as well, instead of having to pick the nearest of ours.
 *
 * <p>The id is text in the {@code namespace:path} shape rather than Minecraft's own ResourceLocation, because
 * what a socket is has nothing to do with the game: whether a CPU fits a board is worked out here, in hardware
 * that is tested without Minecraft loaded at all. The game's own form is made at the edges that need it.
 */
public record CpuSocketId(String id) {

    public static final CpuSocketId SOCKET_3 = own("socket_3");
    public static final CpuSocketId SOCKET_7 = own("socket_7");
    public static final CpuSocketId SOCKET_8 = own("socket_8");
    public static final CpuSocketId SLOT_1 = own("slot_1");
    public static final CpuSocketId SOCKET_A = own("socket_a");
    public static final CpuSocketId SOCKET_370 = own("socket_370");
    public static final CpuSocketId SOCKET_478 = own("socket_478");
    public static final CpuSocketId SOCKET_604 = own("socket_604");
    public static final CpuSocketId SOCKET_754 = own("socket_754");
    public static final CpuSocketId SOCKET_939 = own("socket_939");
    public static final CpuSocketId LGA_771 = own("lga_771");
    public static final CpuSocketId LGA_775 = own("lga_775");
    public static final CpuSocketId SOCKET_940 = own("socket_940");
    public static final CpuSocketId AM2 = own("am2");
    public static final CpuSocketId AM3 = own("am3");
    public static final CpuSocketId LGA_1156 = own("lga_1156");
    public static final CpuSocketId LGA_1366 = own("lga_1366");
    public static final CpuSocketId SOCKET_F = own("socket_f");
    public static final CpuSocketId LGA_1155 = own("lga_1155");
    public static final CpuSocketId AM3_PLUS = own("am3_plus");
    public static final CpuSocketId FM2_PLUS = own("fm2_plus");
    public static final CpuSocketId G34 = own("g34");
    public static final CpuSocketId LGA_1150 = own("lga_1150");
    public static final CpuSocketId LGA_2011 = own("lga_2011");
    public static final CpuSocketId AM4 = own("am4");
    public static final CpuSocketId AM5 = own("am5");
    public static final CpuSocketId LGA_1151 = own("lga_1151");
    public static final CpuSocketId LGA_1200 = own("lga_1200");
    public static final CpuSocketId LGA_1700 = own("lga_1700");
    public static final CpuSocketId LGA_1851 = own("lga_1851");
    public static final CpuSocketId LGA_2066 = own("lga_2066");
    public static final CpuSocketId STR4 = own("str4");
    public static final CpuSocketId STR5 = own("str5");
    public static final CpuSocketId SP3 = own("sp3");
    public static final CpuSocketId SP5 = own("sp5");
    public static final CpuSocketId LGA_3647 = own("lga_3647");
    public static final CpuSocketId LGA_4189 = own("lga_4189");
    public static final CpuSocketId LGA_4677 = own("lga_4677");
    public static final CpuSocketId SOCKET_Q = own("socket_q");
    public static final CpuSocketId SOCKET_EM = own("socket_em");
    /*
     * The Exa's, by its makers' habits (computers/docs/design/catalogue.md): AMD's AM and sTR and SP lines carried on,
     * Intel's LGAs by their pin counts; the ones past the real roadmaps are invented.
     */
    @ApiStatus.Experimental
    public static final CpuSocketId AM6 = own("am6");
    @ApiStatus.Experimental
    public static final CpuSocketId AM7 = own("am7");
    @ApiStatus.Experimental
    public static final CpuSocketId AM8 = own("am8");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_1954 = own("lga_1954");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_2178 = own("lga_2178");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_2400 = own("lga_2400");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_2650 = own("lga_2650");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_2900 = own("lga_2900");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_7529 = own("lga_7529");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_9324 = own("lga_9324");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_10200 = own("lga_10200");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_10500 = own("lga_10500");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_11000 = own("lga_11000");
    @ApiStatus.Experimental
    public static final CpuSocketId STR6 = own("str6");
    @ApiStatus.Experimental
    public static final CpuSocketId STR7 = own("str7");
    @ApiStatus.Experimental
    public static final CpuSocketId SP7 = own("sp7");
    @ApiStatus.Experimental
    public static final CpuSocketId SP8 = own("sp8");
    @ApiStatus.Experimental
    public static final CpuSocketId SP9 = own("sp9");
    /*
     * Sun's and Pakard's own (computers/docs/design/new-parts.md): the connectors Sun's processor modules stood in,
     * MBus, UPA and Fireplane, the UltraSPARK IIIi's mPGA, the T and M sockets, and the Itanic's packages.
     */
    @ApiStatus.Experimental
    public static final CpuSocketId MBUS = own("mbus");
    @ApiStatus.Experimental
    public static final CpuSocketId UPA = own("upa");
    @ApiStatus.Experimental
    public static final CpuSocketId FIREPLANE = own("fireplane");
    @ApiStatus.Experimental
    public static final CpuSocketId MPGA_959 = own("mpga_959");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_1933 = own("lga_1933");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_1831 = own("lga_1831");
    @ApiStatus.Experimental
    public static final CpuSocketId SPARC_T = own("sparc_t");
    @ApiStatus.Experimental
    public static final CpuSocketId SPARC_M = own("sparc_m");
    @ApiStatus.Experimental
    public static final CpuSocketId PAC418 = own("pac418");
    @ApiStatus.Experimental
    public static final CpuSocketId PAC611 = own("pac611");
    @ApiStatus.Experimental
    public static final CpuSocketId LGA_1248 = own("lga_1248");
    /**
     * No socket at all: the processor soldered on its board, as the SPARKstations 1 and 5 had theirs. A board of it
     * carries its processor ({@link MotherboardSpec#soldered()}), and its seat takes no other.
     */
    @ApiStatus.Experimental
    public static final CpuSocketId SOLDERED = own("soldered");
    /* Quince's own, which only Quince's logic boards offer (computers/docs/design/quince.md). */
    /** The Motoroller 68000's long package of 64 pins, on the Russet 128K's board. */
    public static final CpuSocketId DIP_64 = own("dip_64");
    /** The PowerQ G3's ceramic package, on the qRusset G3's board. */
    public static final CpuSocketId POWERQ_G3 = own("powerq_g3");
    /** The PowerQ G4's processor module, the little board under its heat sink. */
    public static final CpuSocketId POWERQ_G4 = own("powerq_g4");
    /** Quince's own chips, the Q1 to Q3, with their memory in the package. */
    public static final CpuSocketId QUINCE_Q = own("quince_q");

    public CpuSocketId {
        Objects.requireNonNull(id, "a socket must have an id");
        HardwareIds.requireNamespaced(id, "a socket");
    }

    /* One of this mod's own sockets. */
    private static CpuSocketId own(final String path) {
        return new CpuSocketId(HardwareIds.own(path));
    }

    /**
     * The socket as a tooltip says it: LGA_1700, the way it is written on a board. An id cannot hold a plus sign, so
     * a socket named for the one before it plus a little spells it out ({@code am3_plus}) and reads AM3+ here.
     */
    public String display() {
        return this.id.substring(this.id.indexOf(':') + 1).toUpperCase(Locale.ROOT).replace("_PLUS", "+");
    }
}
