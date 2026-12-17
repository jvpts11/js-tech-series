/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Courier Tower and the machine: asked, with {@code launch:N} to run job N's playbook again, answered with the jobs,
 * newest last, and the last job's output.
 *
 * @param hostPos the machine
 * @param ask     whether this is the window asking
 * @param action  what to do, empty for nothing
 * @param jobs    the jobs
 * @param output  the last job's output, each line its kind and words
 */
public record TowerPayload(IHostAddress hostPos, boolean ask, String action, List<Job> jobs, List<Line> output)
        implements CustomPacketPayload {

    private static final int MAX = 64;
    private static final int TEXT = 128;

    public static final CustomPacketPayload.Type<TowerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "tower"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TowerPayload> STREAM_CODEC =
            StreamCodec.of(TowerPayload::write, TowerPayload::read);

    public TowerPayload {
        jobs = List.copyOf(jobs.subList(0, Math.min(MAX, jobs.size())));
        output = List.copyOf(output.subList(0, Math.min(MAX, output.size())));
    }

    /** The window asking, with {@code action}. */
    public static TowerPayload asking(final IHostAddress hostPos, final String action) {
        return new TowerPayload(hostPos, true, action, List.of(), List.of());
    }

    @Override
    public CustomPacketPayload.Type<TowerPayload> type() {
        return TYPE;
    }

    /** A job: its number, template, playbook and inventory, when it started, how long it ran, and its machines. */
    public record Job(int number, String template, String playbook, String inventory, String started, int seconds,
                      boolean failed, List<Host> hosts) {

        public Job {
            hosts = List.copyOf(hosts.subList(0, Math.min(MAX, hosts.size())));
        }
    }

    /** A machine of a job and how it came out: ok, changed, failed or unreachable. */
    public record Host(String name, String status) {
    }

    /** An output line: its kind and words. */
    public record Line(String kind, String text) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final TowerPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeUtf(clip(p.action()), TEXT);
        buf.writeVarInt(p.jobs().size());
        for (final Job j : p.jobs()) {
            buf.writeVarInt(j.number());
            buf.writeUtf(clip(j.template()), TEXT);
            buf.writeUtf(clip(j.playbook()), TEXT);
            buf.writeUtf(clip(j.inventory()), TEXT);
            buf.writeUtf(clip(j.started()), TEXT);
            buf.writeVarInt(j.seconds());
            buf.writeBoolean(j.failed());
            buf.writeVarInt(j.hosts().size());
            for (final Host h : j.hosts()) {
                buf.writeUtf(clip(h.name()), TEXT);
                buf.writeUtf(clip(h.status()), TEXT);
            }
        }
        buf.writeVarInt(p.output().size());
        for (final Line l : p.output()) {
            buf.writeUtf(clip(l.kind()), TEXT);
            buf.writeUtf(clip(l.text()), TEXT);
        }
    }

    private static TowerPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String action = buf.readUtf(TEXT);
        final int jobCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Job> jobs = new ArrayList<>(jobCount);
        for (int i = 0; i < jobCount; i++) {
            final int number = buf.readVarInt();
            final String template = buf.readUtf(TEXT);
            final String playbook = buf.readUtf(TEXT);
            final String inventory = buf.readUtf(TEXT);
            final String started = buf.readUtf(TEXT);
            final int seconds = buf.readVarInt();
            final boolean failed = buf.readBoolean();
            final int hostCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
            final List<Host> hosts = new ArrayList<>(hostCount);
            for (int k = 0; k < hostCount; k++) {
                hosts.add(new Host(buf.readUtf(TEXT), buf.readUtf(TEXT)));
            }
            jobs.add(new Job(number, template, playbook, inventory, started, seconds, failed, hosts));
        }
        final int lineCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Line> output = new ArrayList<>(lineCount);
        for (int i = 0; i < lineCount; i++) {
            output.add(new Line(buf.readUtf(TEXT), buf.readUtf(TEXT)));
        }
        return new TowerPayload(hostPos, ask, action, jobs, output);
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
