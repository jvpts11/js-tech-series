/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.gui.layout.StudioPropertiesLayout;
import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Virtual Studio's Properties window for one project: its pages down the left, as the studio it imitates has them.
 * Application says the kind of program the project makes, what Build writes and to which folder, the memory the
 * program asks for and its icon; Build, the platform it is built for and the version of the language it is held to;
 * Memory, the memory again; Debug, what the Debug build adds; References, the project's own lines. Each choice is
 * written into the project file as it is made, the icon when the window closes.
 */
@TextHolder
@PaletteHolder
final class VirtualStudioProperties {

    private final IHostAddress host;
    private final VirtualStudioLoader loader;
    /** Whether the configuration chosen beside Start is Release, which names the folder a build writes to. */
    private final BooleanSupplier release;
    private final Popup popup = new Popup(GameText.resolve(VirtualStudioTexts.PROPERTIES_TITLE),
            StudioPropertiesLayout.WIDTH, StudioPropertiesLayout.HEIGHT).setLayouter(this::layout);
    private final ListView<TextKey> pages;
    private final List<UiComponent> application = new ArrayList<>();
    private final List<UiComponent> memory = new ArrayList<>();
    private final List<UiComponent> build = new ArrayList<>();
    private final List<Label> lines = new ArrayList<>();
    private final Label kindLabel;
    private final Button kindButton;
    private final Label outputLabel;
    private final ValueBox outputValue;
    private final Label outputNote;
    private final Label folderLabel;
    private final ValueBox folderValue;
    private final Label heapLabel;
    private final Button heapButton;
    private final Label heapNote;
    private final Label iconLabel;
    private final TextField iconField = new TextField(64);
    private final Label platformLabel;
    /** One button per instruction set there is, in the order the series was built. */
    private final List<Button> platformButtons = new ArrayList<>();
    private final Label platformHint;
    private final Label versionLabel;
    /** Default, which follows the installed compiler, then one button for each version of the language. */
    private final List<Button> versionButtons = new ArrayList<>();
    /** What Default follows, what a lower version refuses, an example of it, and the line a choice writes. */
    private final List<Label> versionHints = new ArrayList<>();
    private final Button close;
    private String projectName = "";
    private int page;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID,
            "editor/virtual_studio_properties", new Colours(0xFF2E7D32, 0xFFB35C00));
    private static final TextKey APPLICATION_PAGE = TextKey.of("jsc.virtual_studio.properties.application",
            "Application");
    private static final TextKey BUILD_PAGE = TextKey.of("jsc.virtual_studio.properties.build", "Build");
    private static final TextKey MEMORY_PAGE = TextKey.of("jsc.virtual_studio.properties.memory", "Memory");
    private static final TextKey DEBUG_PAGE = TextKey.of("jsc.virtual_studio.properties.debug", "Debug");
    private static final TextKey REFERENCES_PAGE = TextKey.of("jsc.virtual_studio.properties.references",
            "References");
    private static final List<TextKey> PAGE_NAMES = List.of(APPLICATION_PAGE, BUILD_PAGE, MEMORY_PAGE, DEBUG_PAGE,
            REFERENCES_PAGE);
    private static final int APPLICATION = 0;
    private static final int BUILD = 1;
    private static final int MEMORY = 2;
    private static final int DEBUG = 3;
    /** The memory a program may ask for, in megabytes, 0 for the machine's default; the last is the most it gets. */
    private static final List<Integer> HEAPS = List.of(0, 16, 32, MachinePrograms.MAX_HEAP_MB);
    /** Where the example error under the version buttons points, in the project's own source. */
    private static final int EXAMPLE_LINE = 4;
    private static final int EXAMPLE_COLUMN = 5;
    private static final TextKey KIND_FIELD = TextKey.of("jsc.virtual_studio.properties.kind", "Kind");
    private static final TextKey OUTPUT_FIELD = TextKey.of("jsc.virtual_studio.properties.output", "Output");
    private static final TextKey OUTPUT_NOTE = TextKey.of("jsc.virtual_studio.properties.output.note",
            "What Build makes, in the output folder.");
    private static final TextKey FOLDER_FIELD = TextKey.of("jsc.virtual_studio.properties.folder", "Output folder");
    private static final TextKey HEAP_FIELD = TextKey.of("jsc.virtual_studio.properties.heap",
            "Memory for the program (heap)");
    private static final TextKey HEAP_NOTE = TextKey.of("jsc.virtual_studio.properties.heap.note",
            "The most it may take of the free memory.");
    private static final TextKey ICON_FIELD = TextKey.of("jsc.virtual_studio.properties.icon", "Icon");
    private static final TextKey HEAP_DEFAULT = TextKey.of("jsc.virtual_studio.properties.heap.default",
            "Default (%s MB)");
    private static final TextKey HEAP_MB = TextKey.of("jsc.virtual_studio.properties.heap.mb", "%s MB");
    private static final TextKey OUTPUT_EXECUTABLE = TextKey.of("jsc.virtual_studio.properties.output.executable",
            "Executable  (%s)");
    private static final TextKey OUTPUT_APPLICATION = TextKey.of("jsc.virtual_studio.properties.output.application",
            "Application  (%s)");
    private static final TextKey OUTPUT_PROGRAM = TextKey.of("jsc.virtual_studio.properties.output.program",
            "Program  (%s)");
    private static final TextKey OUTPUT_LIBRARY = TextKey.of("jsc.virtual_studio.properties.output.library",
            "Nothing of its own: it compiles into the projects that use it");
    /* The project's name, as each family's package is called. */
    private static final TextKey OUTPUT_PHONE_APP = TextKey.of("jsc.virtual_studio.properties.output.phone_app",
            "App package (%s.apk, .qpa or .cab)");
    private static final TextKey OUTPUT_SITE = TextKey.of("jsc.virtual_studio.properties.output.site",
            "A site, %s, which a server runs as a service");
    private static final TextKey OUTPUT_PACKAGE = TextKey.of("jsc.virtual_studio.properties.output.package",
            "A package of each project it wraps");
    private static final TextKey OUTPUT_SYSTEM = TextKey.of("jsc.virtual_studio.properties.output.system",
            "A system image and the files that install it");
    private static final TextKey OUTPUT_NONE = TextKey.of("jsc.virtual_studio.properties.output.none",
            "Nothing: an Empty Project builds a library of its sources");
    private static final TextKey DEBUG_DEFINES = TextKey.of("jsc.virtual_studio.properties.debug.defines",
            "The Debug build defines DEBUG and carries the lines the debugger reads.");
    private static final TextKey DEBUG_CHOOSE = TextKey.of("jsc.virtual_studio.properties.debug.choose",
            "Debug or Release is chosen in the box beside Start.");
    private static final TextKey DEBUG_SYMBOLS = TextKey.of("jsc.virtual_studio.properties.debug.symbols",
            "Symbols of its own: %s");
    private static final TextKey NO_SYMBOLS = TextKey.of("jsc.virtual_studio.properties.debug.no_symbols", "none");

    VirtualStudioProperties(final IHostAddress host, final VirtualStudioLoader loader,
                            final BooleanSupplier release) {
        this.host = host;
        this.loader = loader;
        this.release = release;
        this.pages = this.popup.add(new ListView<>(() -> PAGE_NAMES, StudioPropertiesLayout.PAGE_H + 1,
                VirtualStudioProperties::drawPage).setSelectable(true).setSelected(APPLICATION)
                .setOnClick((index, button, mx, my) -> choosePage(index)));
        this.kindLabel = this.popup.add(new Label(GameText.resolve(KIND_FIELD), Label.Tone.DIM));
        this.kindButton = this.popup.add(new Button(this::kindName, this::nextKind));
        this.outputLabel = this.popup.add(new Label(GameText.resolve(OUTPUT_FIELD), Label.Tone.DIM));
        this.outputValue = this.popup.add(new ValueBox(() -> GameText.resolve(outputText())));
        this.outputNote = this.popup.add(new Label(GameText.resolve(OUTPUT_NOTE), Label.Tone.DIM)
                .setScale(StudioPropertiesLayout.SMALL));
        this.folderLabel = this.popup.add(new Label(GameText.resolve(FOLDER_FIELD), Label.Tone.DIM));
        this.folderValue = this.popup.add(new ValueBox(this::folderText));
        this.heapLabel = this.popup.add(new Label(GameText.resolve(HEAP_FIELD), Label.Tone.DIM));
        this.heapButton = this.popup.add(new Button(this::heapText, this::nextHeap));
        this.heapNote = this.popup.add(new Label(GameText.resolve(HEAP_NOTE), Label.Tone.DIM)
                .setScale(StudioPropertiesLayout.SMALL));
        this.iconLabel = this.popup.add(new Label(GameText.resolve(ICON_FIELD), Label.Tone.DIM));
        this.popup.add(this.iconField);
        this.application.addAll(List.of(this.kindLabel, this.kindButton, this.outputLabel, this.outputValue,
                this.outputNote, this.folderLabel, this.folderValue, this.heapLabel, this.heapButton, this.heapNote,
                this.iconLabel, this.iconField));
        this.memory.addAll(List.of(this.heapLabel, this.heapButton, this.heapNote));
        this.platformLabel = this.popup.add(new Label(GameText.resolve(VirtualStudioTexts.PLATFORM_TARGET),
                Label.Tone.DIM));
        for (final IsaSpec isa : Isas.all()) {
            this.platformButtons.add(this.popup.add(new Button(isa.name(),
                    () -> setPlatform(isa.id())).setLabelScale(StudioPropertiesLayout.SMALL)));
        }
        this.platformHint = this.popup.add(new Label(() -> GameText.resolve(platformHintText()))
                .setColor(this::platformHintColor));
        this.versionLabel = this.popup.add(new Label(GameText.resolve(VirtualStudioTexts.LANGUAGE_VERSION),
                Label.Tone.DIM));
        for (int version = 0; version <= SigmaVersions.NEWEST; version++) {
            final int chosen = version;
            this.versionButtons.add(this.popup.add(new Button(() -> versionButtonText(chosen),
                    () -> setLanguageVersion(chosen)).setLabelScale(StudioPropertiesLayout.SMALL)));
        }
        for (int line = 0; line < StudioPropertiesLayout.VERSION_HINTS; line++) {
            final int shown = line;
            final Label hint = this.popup.add(new Label(() -> GameText.resolve(versionHintText(shown)))
                    .setScale(StudioPropertiesLayout.SMALL));
            // The example of what a lower version refuses is an error, in the colour of a decision that costs.
            this.versionHints.add(shown == 2 ? hint.setColor(() -> PALETTE.get().platformOff())
                    : hint.setTone(Label.Tone.DIM));
        }
        this.build.add(this.platformLabel);
        this.build.addAll(this.platformButtons);
        this.build.add(this.platformHint);
        this.build.add(this.versionLabel);
        this.build.addAll(this.versionButtons);
        this.build.addAll(this.versionHints);
        for (int i = 0; i < StudioPropertiesLayout.LINES; i++) {
            final int line = i;
            this.lines.add(this.popup.add(new Label(() -> GameText.resolve(lineText(line)))));
        }
        this.close = this.popup.add(new Button(GameText.resolve(StudioTexts.CLOSE), this::closeAndKeep)
                .setPrimary(true));
    }

    /** The window, for the studio to draw and hand clicks to with its other popups. */
    Popup popup() {
        return this.popup;
    }

    boolean isOpen() {
        return this.popup.isOpen();
    }

    /** Opens the window on the project of that name, at the page asked for. */
    void show(final String name, final int firstPage) {
        this.projectName = name;
        final ProjectFile project = project();
        this.iconField.set(project == null ? "" : project.icon());
        refreshPlatformButtons();
        refreshVersionButtons();
        choosePage(firstPage);
        this.popup.open();
    }

    /** Opens the window on the project of that name, at its Application page. */
    void show(final String name) {
        show(name, APPLICATION);
    }

    /** Turns the window to its page at {@code index}, as a click on it does. */
    void showPage(final int index) {
        choosePage(index);
    }

    /** What the version buttons say, Default first, while the Build page shows them. */
    List<String> versionButtonLabels() {
        final List<String> out = new ArrayList<>();
        for (final Button button : this.versionButtons) {
            if (button.visible()) {
                out.add(button.label());
            }
        }
        return out;
    }

    /** Where the version button that says {@code label} is drawn, for a test to click it, or null. */
    int[] versionButtonPoint(final String label) {
        for (final Button button : this.versionButtons) {
            if (button.visible() && button.label().equals(label)) {
                return new int[] {button.x() + button.width() / 2, button.y() + button.height() / 2};
            }
        }
        return null;
    }

    /** The lines under the version buttons, as the Build page shows them. */
    List<String> versionHintLines() {
        final List<String> out = new ArrayList<>();
        for (final Label hint : this.versionHints) {
            if (hint.visible()) {
                out.add(hint.text());
            }
        }
        return out;
    }

    private ProjectFile project() {
        return this.loader.projects().get(this.projectName);
    }

    private void choosePage(final int index) {
        if (index < 0 || index >= PAGE_NAMES.size()) {
            return;
        }
        this.page = index;
        this.pages.setSelected(index);
        layout(this.popup);
    }

    private static void drawPage(final GuiGraphics g, final UiContext ctx, final TextKey name, final int index,
                                 final int x, final int y, final int width, final int height, final boolean hovered,
                                 final boolean selected) {
        ctx.skin().listRow(g, x, y, width, height - 1, hovered, selected);
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(GameText.resolve(name), width - 6), x + 4, y + 2,
                ctx.skin().listRowText(selected));
    }

    /* The window's pieces where the page chosen puts them, the others hidden. */
    private void layout(final Popup p) {
        final int x = p.x();
        final int y = p.y();
        this.pages.setBounds(x + StudioPropertiesLayout.PAD, y + StudioPropertiesLayout.pageY(0),
                StudioPropertiesLayout.PAGE_W, PAGE_NAMES.size() * (StudioPropertiesLayout.PAGE_H + 1));
        final int bx = x + StudioPropertiesLayout.BODY_X;
        final int bw = Math.max(0, p.right() - StudioPropertiesLayout.PAD - bx);
        for (final UiComponent each : this.application) {
            each.setVisible(this.page == APPLICATION);
        }
        for (final UiComponent each : this.build) {
            each.setVisible(false);
        }
        for (final Label line : this.lines) {
            line.setVisible(this.page >= DEBUG);
        }
        if (this.page == APPLICATION) {
            layoutApplication(y, bx, bw);
        } else if (this.page == MEMORY) {
            for (final UiComponent each : this.memory) {
                each.setVisible(true);
            }
            this.heapLabel.setBounds(bx, y + StudioPropertiesLayout.MEMORY_LABEL_Y, bw, StudioPropertiesLayout.LINE_H);
            this.heapButton.setBounds(bx, y + StudioPropertiesLayout.MEMORY_Y, bw, StudioPropertiesLayout.BUTTON_H);
            this.heapNote.setBounds(bx, y + StudioPropertiesLayout.MEMORY_NOTE_Y, bw,
                    StudioPropertiesLayout.SMALL_LINE_H);
        } else if (this.page == BUILD) {
            layoutBuild(x, y, bx, bw);
        } else {
            for (int i = 0; i < this.lines.size(); i++) {
                this.lines.get(i).setBounds(bx, y + StudioPropertiesLayout.LINES_Y + i * StudioPropertiesLayout.LINE_H,
                        bw, StudioPropertiesLayout.LINE_H);
            }
        }
        // From the corner the popup really has, since a narrow studio window gives it less than it asked for.
        this.close.setBounds(p.right() - (StudioPropertiesLayout.WIDTH - StudioPropertiesLayout.closeX()),
                p.bottom() - (StudioPropertiesLayout.HEIGHT - StudioPropertiesLayout.CLOSE_Y),
                StudioPropertiesLayout.CLOSE_W, StudioPropertiesLayout.BUTTON_H);
    }

    private void layoutApplication(final int y, final int bx, final int bw) {
        final int line = StudioPropertiesLayout.LINE_H;
        final int box = StudioPropertiesLayout.BUTTON_H;
        this.kindLabel.setBounds(bx, y + StudioPropertiesLayout.KIND_LABEL_Y, bw, line);
        this.kindButton.setBounds(bx, y + StudioPropertiesLayout.KIND_Y, bw, box);
        this.outputLabel.setBounds(bx, y + StudioPropertiesLayout.OUTPUT_LABEL_Y, bw, line);
        this.outputValue.setBounds(bx, y + StudioPropertiesLayout.OUTPUT_Y, bw, box);
        this.outputNote.setBounds(bx, y + StudioPropertiesLayout.OUTPUT_NOTE_Y, bw,
                StudioPropertiesLayout.SMALL_LINE_H);
        this.folderLabel.setBounds(bx, y + StudioPropertiesLayout.FOLDER_LABEL_Y, bw, line);
        this.folderValue.setBounds(bx, y + StudioPropertiesLayout.FOLDER_Y, bw, box);
        this.heapLabel.setBounds(bx, y + StudioPropertiesLayout.HEAP_LABEL_Y, bw, line);
        this.heapButton.setBounds(bx, y + StudioPropertiesLayout.HEAP_Y, bw, box);
        this.heapNote.setBounds(bx, y + StudioPropertiesLayout.HEAP_NOTE_Y, bw, StudioPropertiesLayout.SMALL_LINE_H);
        this.iconLabel.setBounds(bx, y + StudioPropertiesLayout.ICON_LABEL_Y, bw, line);
        this.iconField.setBounds(bx, y + StudioPropertiesLayout.ICON_Y,
                bw - StudioPropertiesLayout.CLOSE_W - StudioPropertiesLayout.PAD, box);
    }

    private void layoutBuild(final int x, final int y, final int bx, final int bw) {
        /*
         * A library has no platform of its own: it is compiled into whatever program references it, and that
         * program's target is the one that counts. So the row is not there rather than there and doing nothing.
         */
        final ProjectFile project = project();
        final boolean shown = project != null && project.buildsAListing();
        this.platformLabel.setVisible(shown);
        this.platformLabel.setBounds(bx, y + StudioPropertiesLayout.PLATFORM_LABEL_Y, bw,
                StudioPropertiesLayout.LINE_H);
        /*
         * The buttons take the row on their own rather than sitting beside the words, so that the row still holds
         * every instruction set when a mod has brought two of its own.
         */
        for (int i = 0; i < this.platformButtons.size(); i++) {
            this.platformButtons.get(i).setVisible(shown);
            this.platformButtons.get(i).setBounds(x + StudioPropertiesLayout.platformButtonX(i),
                    y + StudioPropertiesLayout.PLATFORM_BUTTONS_Y, StudioPropertiesLayout.PLATFORM_BUTTON_W,
                    StudioPropertiesLayout.BUTTON_H);
        }
        this.platformHint.setVisible(shown);
        this.platformHint.setBounds(bx, y + StudioPropertiesLayout.PLATFORM_HINT_Y, bw, StudioPropertiesLayout.LINE_H);
        // Only the languages that have versions have a version to hold a project to.
        final boolean versioned = shown && versionedLevel() != null;
        this.versionLabel.setVisible(versioned);
        this.versionLabel.setBounds(bx, y + StudioPropertiesLayout.VERSION_LABEL_Y, bw, StudioPropertiesLayout.LINE_H);
        for (int i = 0; i < this.versionButtons.size(); i++) {
            this.versionButtons.get(i).setVisible(versioned);
            this.versionButtons.get(i).setBounds(x + StudioPropertiesLayout.versionButtonX(i),
                    y + StudioPropertiesLayout.VERSION_BUTTONS_Y, StudioPropertiesLayout.versionButtonW(i),
                    StudioPropertiesLayout.BUTTON_H);
        }
        for (int i = 0; i < this.versionHints.size(); i++) {
            this.versionHints.get(i).setVisible(versioned);
            this.versionHints.get(i).setBounds(bx, y + StudioPropertiesLayout.versionHintY(i), bw,
                    StudioPropertiesLayout.SMALL_LINE_H);
        }
    }

    /* The icon typed is kept when the window is put away, the way OK keeps a dialog's fields. */
    private void closeAndKeep() {
        final ProjectFile project = project();
        final String typed = this.iconField.edit().trim();
        if (project != null && !typed.equals(project.icon())) {
            this.loader.saveProject(project.withIcon(typed));
        }
        this.popup.close();
    }

    private String kindName() {
        final ProjectFile project = project();
        return project == null ? "" : GameText.resolve(ProjectTemplate.of(project.kind()).title()) + "  v";
    }

    /** Makes the project the next kind, in the order the New Project list shows them. */
    private void nextKind() {
        final ProjectFile project = project();
        if (project == null) {
            return;
        }
        final List<ProjectTemplate> order = List.copyOf(EnumSet.allOf(ProjectTemplate.class));
        final int at = order.indexOf(ProjectTemplate.of(project.kind()));
        this.loader.saveProject(project.withKind(order.get((at + 1) % order.size()).kind()));
        layout(this.popup);
    }

    private Text outputText() {
        final ProjectFile project = project();
        if (project == null) {
            return Text.EMPTY;
        }
        return switch (project.kind()) {
            case CONSOLE, SCRIPT, DESKTOP, SERVICE -> {
                final Platform system = ActiveDesktop.platform();
                final String named = MachineListing.builtName(project.name(), system);
                yield switch (system) {
                    case MC_DOS, MC_NET, FRAMES -> OUTPUT_EXECUTABLE.with(named);
                    case QUINCE -> OUTPUT_APPLICATION.with(named);
                    default -> OUTPUT_PROGRAM.with(named);
                };
            }
            case WEB_APP -> OUTPUT_SITE.with(MachineListing.builtSite(project.name()));
            case PHONE_APP -> OUTPUT_PHONE_APP.with(project.name());
            case LIBRARY -> OUTPUT_LIBRARY.text();
            case PACKAGE -> OUTPUT_PACKAGE.text();
            case SYSTEM -> OUTPUT_SYSTEM.text();
            case EMPTY -> OUTPUT_NONE.text();
        };
    }

    private String folderText() {
        final ProjectFile project = project();
        if (project == null) {
            return "";
        }
        final String dir = this.loader.projectDir(project.name());
        final String folder = project.buildsAListing()
                ? dir + "/bin/" + (this.release.getAsBoolean() ? "Release" : "Debug") + "/" : dir + "/";
        return "C:\\" + folder.replace('/', '\\');
    }

    private String heapText() {
        final ProjectFile project = project();
        final int heap = project == null ? 0 : Math.min(project.heap(), MachinePrograms.MAX_HEAP_MB);
        // What a program that asks for none gets here; on a newer or an older machine it is that machine's own.
        final int given = MachinePrograms.defaultHeapMb(ClientHosts.at(this.host) instanceof IOsHost machine
                ? machine.displayEra() : null);
        return GameText.resolve(heap > 0 ? HEAP_MB.with(heap) : HEAP_DEFAULT.with(given)) + "  v";
    }

    private void nextHeap() {
        final ProjectFile project = project();
        if (project == null) {
            return;
        }
        final int at = HEAPS.indexOf(project.heap());
        this.loader.saveProject(project.withHeap(HEAPS.get((at + 1) % HEAPS.size())));
    }

    /* The Debug page's lines, then the References page's: the project as its file says it. */
    private Text lineText(final int line) {
        final ProjectFile project = project();
        if (project == null) {
            return Text.EMPTY;
        }
        if (this.page == DEBUG) {
            return switch (line) {
                case 0 -> DEBUG_DEFINES.text();
                case 1 -> DEBUG_CHOOSE.text();
                case 2 -> DEBUG_SYMBOLS.with(project.defines().isEmpty() ? NO_SYMBOLS.text()
                        : Text.literal(String.join(", ", project.defines())));
                default -> Text.EMPTY;
            };
        }
        return switch (line) {
            case 0 -> VirtualStudioTexts.NAME_LINE.with(project.name());
            case 1 -> VirtualStudioTexts.KIND_LINE.with(project.kind().key());
            case 2 -> VirtualStudioTexts.LANGUAGE_LINE.with(VirtualStudioApp.languageName(project.language()));
            case 3 -> VirtualStudioTexts.ENTRY_LINE.with(project.entry().isEmpty()
                    ? VirtualStudioTexts.NO_ENTRY.text() : project.entry());
            default -> VirtualStudioTexts.SOURCES_LINE.with(project.sources().size(), project.references().size());
        };
    }

    /** The language the open project is written in when it is one with versions, or null. */
    private LanguageLevel versionedLevel() {
        final ProjectFile project = project();
        return project == null ? null : LanguageLevel.ofId(project.language());
    }

    /** What a version's button says: Default, with the version it follows, then each version by its number. */
    private String versionButtonText(final int version) {
        final LanguageLevel level = versionedLevel();
        final String mark = level == null ? "" : level.mark();
        if (version == 0) {
            return GameText.resolve(VirtualStudioTexts.DEFAULT_VERSION.with(mark,
                    level == null ? SigmaVersions.NEWEST : InstalledCompilers.version(level)));
        }
        return mark + " " + version;
    }

    /**
     * The lines under the version buttons: what Default follows, the installed compiler named with its version;
     * that a lower version refuses what came after it, with the error it gives; and the line a choice writes.
     */
    private Text versionHintText(final int line) {
        final LanguageLevel level = versionedLevel();
        final ProjectFile project = project();
        if (level == null || project == null) {
            return Text.EMPTY;
        }
        return switch (line) {
            case 0 -> VirtualStudioTexts.VERSION_FOLLOWS.with(level.compiler(), installedPackageVersion(level));
            case 1 -> VirtualStudioTexts.VERSION_REFUSES.text();
            // Where a call would sit in the template's program, in the project's own source, as the build prints it.
            case 2 -> VirtualStudioTexts.VERSION_EXAMPLE.with(project.name() + "." + level.sourceExtension(),
                    EXAMPLE_LINE, EXAMPLE_COLUMN, SigmaError.NEEDS_A_LATER_VERSION.code(),
                    SigmaError.NEEDS_A_LATER_VERSION.message("puts", level.mark(), SigmaVersions.NEWEST,
                            level.mark(), SigmaVersions.FIRST));
            default -> VirtualStudioTexts.VERSION_WRITTEN.with(project.languageVersion() > 0
                    ? project.languageVersion() : SigmaVersions.FIRST);
        };
    }

    /** The version the machine's compiler of that language is installed at, or the one it ships at. */
    private static String installedPackageVersion(final LanguageLevel level) {
        final String installed = ActiveDesktop.installedVersion(level.compilerPackage());
        return installed == null || installed.isBlank() ? ProgramVersions.of(level.compilerPackage()) : installed;
    }

    /** Holds the project to that version of its language from now on; 0 lets it follow the compiler again. */
    private void setLanguageVersion(final int version) {
        final ProjectFile project = project();
        if (project == null) {
            return;
        }
        this.loader.saveProject(project.withLanguageVersion(version));
        refreshVersionButtons();
    }

    /** Lights the version the open project is held to, Default when it names none, and unlights the rest. */
    private void refreshVersionButtons() {
        final ProjectFile project = project();
        final int current = project == null ? 0 : project.languageVersion();
        for (int i = 0; i < this.versionButtons.size(); i++) {
            this.versionButtons.get(i).setPrimary(i == current);
        }
    }

    /** Builds the project for that instruction set from now on, and lights the button that says so. */
    private void setPlatform(final String isa) {
        final ProjectFile project = project();
        if (project == null) {
            return;
        }
        this.loader.saveProject(project.withPlatform(isa));
        refreshPlatformButtons();
    }

    /** Lights the instruction set the open project is built for, and unlights the rest. */
    private void refreshPlatformButtons() {
        final ProjectFile project = project();
        final String current = project == null ? AsmProgram.DEFAULT_ISA : project.platform();
        final List<IsaSpec> all = Isas.all();
        for (int i = 0; i < this.platformButtons.size() && i < all.size(); i++) {
            this.platformButtons.get(i).setPrimary(all.get(i).id().equals(current));
        }
    }

    /** What the line under the buttons says: which machines the program will run on once it is built. */
    private Text platformHintText() {
        final ProjectFile project = project();
        if (project == null) {
            return Text.EMPTY;
        }
        final IsaSpec built = Isas.byId(project.platform()).orElse(null);
        if (built == null) {
            return VirtualStudioTexts.NOTHING_ANSWERS.with(project.platform());
        }
        final List<String> runners = new ArrayList<>();
        for (final IsaSpec machine : Isas.all()) {
            if (machine.runs(built)) {
                runners.add(machine.name());
            }
        }
        return runners.isEmpty() ? VirtualStudioTexts.NO_MACHINE.text()
                : VirtualStudioTexts.RUNS_ON.with(String.join(GameText.resolve(VirtualStudioTexts.AND), runners));
    }

    /*
     * Green while the project is built for the instruction set a program gets when nobody asks, which is the one
     * that reaches every machine it could reach. Anything else is a decision to leave machines behind, and the line
     * goes amber so that it is a decision somebody sees themselves making.
     */
    private int platformHintColor() {
        final ProjectFile project = project();
        return project != null && AsmProgram.DEFAULT_ISA.equals(project.platform())
                ? PALETTE.get().platformOn() : PALETTE.get().platformOff();
    }

    /** A value the page shows in a box, read from the project each frame, which the player cannot type into. */
    private static final class ValueBox extends UiComponent {

        private final Supplier<String> value;

        ValueBox(final Supplier<String> value) {
            this.value = value;
        }

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            ctx.skin().field(g, x(), y(), width(), height(), false);
            Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(this.value.get(), width() - 6), x() + 3, y() + 2,
                    ctx.skin().text());
        }
    }

    private record Colours(int platformOn, int platformOff) {
    }
}
