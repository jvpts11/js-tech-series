/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jstech.core.api.client.GuideBlockRenderers;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The screens J's Computers draws on the manuals' pages, each kind for a few systems: built offscreen for an example
 * machine and drawn where a page keeps room for them, six to a picture, so a look at the pictures says whether each
 * screen is the one a computer shows.
 */
public final class ScreenPicturesClientTests {

    private static final int OPEN = 20;
    private static final int SETTLE = 10;
    /* Where a board's pictures stand: three across, two down, each in a cell of this size. */
    private static final int ACROSS = 3;
    private static final int CELL_WIDTH = 150;
    private static final int CELL_HEIGHT = 100;
    private static final int GAP = 8;
    /* The Wi-Fi in reach of the desktops whose picker is pictured: one to join, the one it is on, an open one. */
    private static final String NETWORKS = "[{name:\"Workshop\",signal:82,secured:1b},{name:\"Lab\",signal:64,"
            + "secured:1b,known:1b,connected:1b},{name:\"Garden\",signal:35}]";
    private static final List<List<Picture>> BOARDS = List.of(
            List.of(new Picture("post", "{era:\"vintage\",at:70}"), new Picture("post", "{era:\"standard\",at:90}"),
                    new Picture("boot_loader", "{system:\"jsc:freebsd\"}"),
                    new Picture("boot_loader", "{system:\"jsc:openbsd\"}"),
                    new Picture("boot_loader", "{system:\"jsc:debian\",beside:[\"jsc:frames_xp\"]}"),
                    new Picture("console", "{system:\"jsc:openbsd\",lines:[\"puffy# rcctl ls on\",\"cron\","
                            + "\"pf\",\"pflogd\",\"sshd\",\"syslogd\"],prompt:\"puffy# \"}")),
            List.of(new Picture("boot", "{system:\"jsc:openbsd\",name:\"puffy\"}"),
                    new Picture("boot", "{system:\"jsc:freebsd\"}"), new Picture("boot", "{system:\"jsc:gentoo\"}"),
                    new Picture("crash", "{system:\"jsc:openbsd\",cause:\"memory\"}"),
                    new Picture("crash", "{system:\"jsc:frames_xp\",cause:\"hardware\"}"),
                    new Picture("crash", "{system:\"jsc:debian\",cause:\"memory\"}")),
            List.of(new Picture("installer", "{system:\"jsc:openbsd\",page:\"welcome\"}"),
                    new Picture("installer", "{system:\"jsc:openbsd\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:openbsd\",page:\"copy\",at:40}"),
                    new Picture("installer", "{system:\"jsc:frames_xp\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:linux_mint\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:freebsd\",page:\"components\"}")),
            List.of(new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"name\"}"),
                    new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"copy\",at:52}"),
                    new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"done\"}"),
                    new Picture("boot", "{system:\"jsc:frames_server_2003\",at:40}"),
                    new Picture("boot", "{system:\"jsc:frames_server_2003\",at:90}")),
            List.of(new Picture("desktop", "{system:\"jsc:frames_xp\",windows:[{program:\"jsc:solitaire\",x:60,"
                            + "y:20,w:240,h:170}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:kubiki\",x:80,y:10,"
                            + "w:200,h:220}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_7\"}"),
                    new Picture("desktop", "{system:\"jsc:debian\",desktop:\"jsc:gnome\",windows:[{program:"
                            + "\"jsc:minesweeper\",x:60,y:30,w:190,h:232}]}"),
                    new Picture("desktop", "{system:\"jsc:openbsd\",desktop:\"jsc:kde_plasma\"}"),
                    new Picture("desktop", "{system:\"jsc:frames_95\",windows:[{program:\"jsc:snake\",x:60,y:20,"
                            + "w:220,h:170}]}")),
            List.of(new Picture("desktop", "{system:\"jsc:frames_xp\",windows:[{program:\"jsc:borderlink\",x:20,"
                            + "y:10,w:330,h:200,example:\"ports\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:network_manager\","
                            + "x:20,y:10,w:340,h:210,example:\"wireless\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_7\",windows:[{program:\"jsc:files\",x:30,y:20,"
                            + "w:300,h:180}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_xp\",windows:[{program:\"jsc:command_prompt\","
                            + "x:30,y:20,w:300,h:180}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:isms\",x:20,y:10,"
                            + "w:340,h:210}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:interactor\",x:20,"
                            + "y:10,w:340,h:210}]}")),
            List.of(wifi("jsc:frames_xp", "", "list"), wifi("jsc:frames_7", "", "key"),
                    wifi("jsc:frames_10", "", "key"), wifi("jsc:frames_11", "", "list"),
                    wifi("jsc:ubuntu", "desktop:\"jsc:gnome\",", "list"),
                    wifi("jsc:ubuntu", "desktop:\"jsc:kde_plasma\",", "key")),
            List.of(wifi("jsc:linux_mint", "desktop:\"jsc:cinnamon\",", "list"),
                    wifi("jsc:ubuntu", "desktop:\"jsc:gnome\",era:\"transition\",", "list"),
                    wifi("jsc:ubuntu", "desktop:\"jsc:kde_plasma\",era:\"transition\",", "list"),
                    wifi("jsc:quince_os_9", "", "list"), wifi("jsc:quince_os_x", "", "list"),
                    wifi("jsc:quinceos", "", "list")),
            List.of(new Picture("desktop", "{system:\"jsc:freebsd\",desktop:\"jsc:gnome\"}"),
                    new Picture("installer", "{system:\"jsc:unix\",page:\"welcome\"}"),
                    new Picture("desktop", "{system:\"jsc:unix\",desktop:\"jsc:cde\",era:\"legacy\"}"),
                    new Picture("installer", "{system:\"jsc:quince_os_x\",page:\"welcome\"}"),
                    new Picture("desktop", "{system:\"jsc:quinceos\"}"),
                    new Picture("crash", "{system:\"jsc:quince_os_9\",cause:\"memory\"}")),
            List.of(new Picture("crash", "{system:\"jsc:quince_os_x\",cause:\"memory\"}"),
                    new Picture("crash", "{system:\"jsc:unix\",cause:\"memory\"}"),
                    new Picture("installer", "{system:\"jsc:quince_os_9\",page:\"welcome\"}")),
            List.of(new Picture("desktop", "{system:\"jsc:frames_95\",windows:[{program:\"jsc:files\",x:40,y:20,"
                            + "w:260,h:170}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_11\",windows:[{program:\"jsc:settings\",x:30,"
                            + "y:10,w:320,h:200}]}"),
                    new Picture("installer", "{system:\"jsc:frames_10\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:frames_11\",page:\"copy\",at:50}"),
                    new Picture("boot_loader", "{system:\"jsc:frames_7\",beside:[\"jsc:frames_xp\"]}"),
                    new Picture("crash", "{system:\"jsc:frames_xp\",cause:\"memory\"}")),
            List.of(new Picture("console", "{system:\"jsc:mc_dos\",lines:[\"C:\\\\>VER\",\"\",\"MC-DOS Version 6.22\"],"
                            + "prompt:\"C:\\\\>\"}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:command_prompt\","
                            + "x:30,y:20,w:300,h:180}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_xp\",windows:[{program:\"jsc:settings\",x:30,"
                            + "y:10,w:320,h:200}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_7\",windows:[{program:\"jsc:task_manager\","
                            + "x:40,y:10,w:280,h:210}]}")),
            List.of(new Picture("installer", "{system:\"jsc:ubuntu\",page:\"welcome\"}"),
                    new Picture("installer", "{system:\"jsc:debian\",page:\"disk\"}"),
                    new Picture("installer", "{system:\"jsc:fedora\",page:\"disk\"}"),
                    new Picture("boot_loader", "{system:\"jsc:arch\"}"),
                    new Picture("crash", "{system:\"jsc:arch\",cause:\"init_killed\"}"),
                    new Picture("desktop", "{system:\"jsc:linux_mint\",desktop:\"jsc:cinnamon\"}")),
            List.of(new Picture("boot_loader", "{system:\"jsc:gentoo\"}"),
                    new Picture("desktop", "{system:\"jsc:debian\",desktop:\"jsc:cde\",era:\"legacy\"}"),
                    new Picture("desktop", "{system:\"jsc:ubuntu\",desktop:\"jsc:kde_plasma\"}"),
                    new Picture("installer", "{system:\"jsc:ubuntu\",page:\"copy\",at:60}"),
                    new Picture("boot", "{system:\"jsc:ubuntu\"}"),
                    new Picture("desktop", "{system:\"jsc:fedora\",desktop:\"jsc:gnome\"}")),
            List.of(new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:isms\",x:10,y:6,"
                            + "w:360,h:226}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:iqlengine\",x:10,y:6,"
                            + "w:360,h:226}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:virtual_studio\",x:10,y:6,"
                            + "w:360,h:226}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:crypto_wallet\",x:10,y:6,"
                            + "w:360,h:226}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:mining_panel\",x:10,y:6,"
                            + "w:360,h:226}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:knot\",x:10,y:6,"
                            + "w:360,h:226}]}")),
            List.of(new Picture("firmware", "{look:\"cli_bios\"}"), new Picture("firmware", "{look:\"blue_bios\"}"),
                    new Picture("firmware", "{look:\"uefi\"}")),
            // The windows that wait on their machine, filled from the example machine; the Frames 7 boot manager.
            List.of(new Picture("desktop", "{system:\"jsc:frames_11\",windows:[{program:\"jsc:settings\",x:30,"
                            + "y:10,w:320,h:200,example:\"machine\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_7\",windows:[{program:\"jsc:settings\",x:30,"
                            + "y:10,w:320,h:200,example:\"machine\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_7\",windows:[{program:\"jsc:task_manager\","
                            + "x:40,y:10,w:280,h:210,example:\"machine\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:task_manager\","
                            + "x:20,y:10,w:340,h:210,example:\"machine\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:network\",x:20,"
                            + "y:10,w:340,h:210,example:\"storage\"}]}"),
                    new Picture("desktop", "{system:\"jsc:frames_10\",windows:[{program:\"jsc:network_manager\","
                            + "x:20,y:10,w:340,h:210,example:\"services\"}]}")),
            List.of(new Picture("boot_loader", "{system:\"jsc:frames_7\",beside:[\"jsc:frames_xp\"]}"),
                    new Picture("boot_loader", "{system:\"jsc:frames_10\",beside:[\"jsc:frames_7\"]}")));

    private static final List<Picture> CLOSELY = List.of(
            new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"disk\"}"),
            new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"name\"}"),
            new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"copy\",at:52}"),
            new Picture("installer", "{system:\"jsc:nonstop_os\",page:\"done\"}"),
            new Picture("installer", "{system:\"jsc:frames_12\",page:\"disk\"}"),
            new Picture("boot", "{system:\"jsc:frames_server_2003\",at:40}"));

    private ScreenPicturesClientTests() {
    }

    @ClientTest(timeoutTicks = 400)
    public static void everyKind_drawsTheScreenOfItsSystem(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (int board = 0; board < BOARDS.size(); board++) {
            final List<Picture> pictures = BOARDS.get(board);
            chain = chain.then(0, () -> Minecraft.getInstance().setScreen(new Board(pictures)))
                    .thenAwaitScreen(Board.class, OPEN)
                    .thenScreenshot(SETTLE, "screen-pictures-" + board);
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    /** The screens written small enough to need the whole window, one at a time. */
    @ClientTest(timeoutTicks = 400)
    public static void closely_drawsWhatIsWrittenSmall(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (int at = 0; at < CLOSELY.size(); at++) {
            final Picture picture = CLOSELY.get(at);
            chain = chain.then(0, () -> Minecraft.getInstance().setScreen(new Closely(picture)))
                    .thenAwaitScreen(Closely.class, OPEN)
                    .thenScreenshot(SETTLE, "closely-" + at);
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    /*
     * A desktop of {@code system} with its Wi-Fi picker open on the networks in reach, at {@code stage}, the first of
     * them opened and part of its password typed; {@code more} adds to the data, such as the desktop and the era.
     */
    private static Picture wifi(final String system, final String more, final String stage) {
        return new Picture("desktop", "{system:\"" + system + "\"," + more + "wifi:{networks:" + NETWORKS
                + ",picked:\"Workshop\",stage:\"" + stage + "\",typed:\"tin-roof\"}}");
    }

    /** A picture a page asks for: the kind of drawing and its data, as a manual's file writes it. */
    private record Picture(String kind, String data) {

        CompoundTag tag() {
            try {
                return TagParser.parseTag(this.data);
            } catch (final CommandSyntaxException e) {
                throw new IllegalStateException("not a tag: " + this.data, e);
            }
        }
    }

    /** One picture over the whole window, at the shape of a glass. */
    private static final class Closely extends Screen {

        private final Picture picture;

        Closely(final Picture picture) {
            super(Component.empty());
            this.picture = picture;
        }

        @Override
        public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTick) {
            graphics.fill(0, 0, this.width, this.height, 0xFF202428);
            final int wide = this.height * CELL_WIDTH / CELL_HEIGHT;
            GuideBlockRenderers.get(ResourceLocation.fromNamespaceAndPath("jsc", this.picture.kind())).draw(graphics,
                    this.font, (this.width - wide) / 2, 0, wide, this.height, this.picture.tag(), mouseX, mouseY);
        }
    }

    /** A plain screen standing pictures in a grid, each drawn by its kind's renderer into the room a page would keep. */
    private static final class Board extends Screen {

        private final List<Picture> pictures;

        Board(final List<Picture> pictures) {
            super(Component.empty());
            this.pictures = pictures;
        }

        @Override
        public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTick) {
            graphics.fill(0, 0, this.width, this.height, 0xFF202428);
            final int left = (this.width - ACROSS * CELL_WIDTH - (ACROSS - 1) * GAP) / 2;
            for (int at = 0; at < this.pictures.size(); at++) {
                final Picture picture = this.pictures.get(at);
                final int x = left + at % ACROSS * (CELL_WIDTH + GAP);
                final int y = GAP + at / ACROSS * (CELL_HEIGHT + GAP + 10);
                graphics.drawString(this.font, picture.kind(), x, y, 0xFFE0E0E0, false);
                GuideBlockRenderers.get(ResourceLocation.fromNamespaceAndPath("jsc", picture.kind())).draw(graphics,
                        this.font, x, y + 10, CELL_WIDTH, CELL_HEIGHT, picture.tag(), mouseX, mouseY);
            }
        }
    }
}
