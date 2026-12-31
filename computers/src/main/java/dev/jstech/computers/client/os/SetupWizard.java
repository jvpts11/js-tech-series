/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.desktop.BeginSetupPayload;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.PartSelection;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.os.parts.SetupPace;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A setup that asks, as its window goes through it: what the machine said of the program, the parts the player ticks,
 * the folder, the copy under way and how it ended. It copies nothing itself; the choice goes to the machine, and what
 * the machine says of the copy comes back here.
 */
final class SetupWizard {

    private final SetupOfferPayload offer;
    private final PartSelection selection;
    /* The parts the copy under way puts in, the ones that were there already aside. */
    private List<ProgramPart> copied = List.of();
    private String folder;
    private String lit;
    private Page page = Page.WELCOME;
    @Nullable
    private SetupProgressPayload progress;

    /** Where the setup is. */
    enum Page { WELCOME, PARTS, COPYING, DONE, STOPPED }

    SetupWizard(final SetupOfferPayload offer) {
        this.offer = offer;
        this.selection = new PartSelection(offer.programId(), offer.parts(),
                offer.blocked().stream().map(SetupOfferPayload.Blocked::part).toList());
        this.folder = offer.folder().isEmpty() ? "" : SetupChoice.written(offer.folder());
        final List<ProgramPart> parts = this.parts();
        this.lit = parts.isEmpty() ? "" : parts.getFirst().id();
    }

    SetupOfferPayload offer() {
        return this.offer;
    }

    Page page() {
        return this.page;
    }

    void turnTo(final Page next) {
        this.page = next;
    }

    /** The parts the program comes in; none for one that goes in whole. */
    List<ProgramPart> parts() {
        return ProgramParts.of(this.offer.programId());
    }

    boolean has(final ProgramPart part) {
        return this.selection.has(part.id());
    }

    boolean free(final ProgramPart part) {
        return this.selection.free(part.id());
    }

    void toggle(final ProgramPart part) {
        this.lit = part.id();
        this.selection.toggle(part.id());
    }

    /** The part whose words are shown. */
    @Nullable
    ProgramPart lit() {
        return ProgramParts.part(this.offer.programId(), this.lit);
    }

    void light(final ProgramPart part) {
        this.lit = part.id();
    }

    /** Why that part cannot go on this machine, or empty when it can. */
    Text refusalOf(final ProgramPart part) {
        final Optional<SetupOfferPayload.Blocked> blocked = this.offer.blocked().stream()
                .filter(one -> one.part().equals(part.id())).findFirst();
        return blocked.map(SetupOfferPayload.Blocked::why).orElse(Text.EMPTY);
    }

    /** The folder as Frames writes it. */
    String folder() {
        return this.folder;
    }

    /** Puts the program in a folder of its own in the one the player picked; false when a program cannot go there. */
    boolean chooseFolder(final String picked) {
        final String within = picked.replace('/', '\\').replaceAll("\\\\+$", "");
        final String own = within.endsWith("\\" + this.offer.name()) ? within : within + "\\" + this.offer.name();
        final String kept = SetupChoice.folder(own, FramesTree.SYSTEM);
        if (kept == null) {
            return false;
        }
        this.folder = SetupChoice.written(kept);
        return true;
    }

    /** What the parts ticked take. */
    int sizeMb() {
        return this.selection.sizeMb(PartSetup::sizeKb, List.of());
    }

    /** What of it is still to be copied. */
    int addedMb() {
        return this.selection.sizeMb(PartSetup::sizeKb, this.offer.installed() ? this.offer.parts() : List.of());
    }

    /** The same to the kilobyte, as the setups of floppies' day said it. */
    int addedKb() {
        return this.selection.sizeKb(PartSetup::sizeKb, this.offer.installed() ? this.offer.parts() : List.of());
    }

    /** What is left on the disk after it. */
    long leftMb() {
        return this.offer.freeMb() - this.addedMb();
    }

    /** Whether the machine takes the program, and has the room for what is ticked. */
    boolean ready() {
        return this.offer.refusal().isEmpty() && this.leftMb() >= 0;
    }

    /** Sends the choice to the machine, which begins the copy. */
    void begin() {
        final List<String> there = this.offer.installed() ? this.offer.parts() : List.of();
        this.copied = this.parts().stream().filter(part -> has(part) && !there.contains(part.id())
                && PartSetup.sizeKb(part) > 0).toList();
        this.page = Page.COPYING;
        PacketDistributor.sendToServer(new BeginSetupPayload(this.offer.hostPos(), this.offer.readerPos(),
                this.offer.bay(), this.selection.parts(), this.folder, this.offer.programId()));
    }

    /** What the machine says of the copy. */
    void accept(final SetupProgressPayload payload) {
        this.progress = payload;
        this.page = switch (payload.state()) {
            case SetupProgressPayload.STATE_DONE -> Page.DONE;
            case SetupProgressPayload.STATE_REFUSED, SetupProgressPayload.STATE_CANCELLED -> Page.STOPPED;
            default -> Page.COPYING;
        };
    }

    /** What the machine said last, or null before it has begun. */
    @Nullable
    SetupProgressPayload progress() {
        return this.progress;
    }

    int permille() {
        return this.progress == null ? 0 : this.progress.permille();
    }

    /** The parts being put in, in the order they are copied. */
    List<ProgramPart> copied() {
        return this.copied;
    }

    /** Where the copy is among them. */
    SetupPace pace() {
        return SetupPace.at(this.copied, PartSetup::sizeKb, this.permille());
    }
}
