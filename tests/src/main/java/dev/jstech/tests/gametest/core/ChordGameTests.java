/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.audio.Audio;
import dev.jstech.core.audio.AudioDevice;
import dev.jstech.core.audio.AudioDevices;
import dev.jstech.core.audio.ChordSoundPayload;
import dev.jstech.core.audio.IAudioHost;
import dev.jstech.core.audio.SoundContext;
import dev.jstech.core.audio.pcm.Tone;
import dev.jstech.core.audio.pcm.Waveform;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestSounds;
import io.netty.buffer.Unpooled;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A chord goes out whole: one sound from each of a machine's speakers with every line of it inside, which arrives as
 * it was sent, and a machine that makes no sound plays none of it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChordGameTests {

    private static final String ARENA = "empty";
    private static final List<List<Tone>> CHORD = List.of(List.of(new Tone(Waveform.TRIANGLE, 440, 100, 0.8F)),
            List.of(Tone.beep(550, 60), Tone.beep(660, 40)));

    private ChordGameTests() {
    }

    @GameTest(template = ARENA)
    public static void chord_playsOnceFromEachSpeaker(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final Vec3 left = Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
        final Vec3 right = Vec3.atCenterOf(helper.absolutePos(new BlockPos(3, 2, 1)));
        helper.assertTrue(Audio.chord(level, new Host(TestSounds.BUZZER, 0.5F, List.of(left, right)),
                TestSounds.BEEP, CHORD, "jstests:chord") == 2, "a machine with two speakers plays it from both");
        helper.assertTrue(Audio.chord(level, new Host(AudioDevices.NONE, 1.0F, List.of(left)), TestSounds.BEEP,
                CHORD, "") == 0, "one with no sound hardware from none");
        helper.assertTrue(Audio.chord(level, new Host(TestSounds.BUZZER, 0.0F, List.of(left)), TestSounds.BEEP,
                CHORD, "") == 0, "nor one whose volume is down");
        final Host host = new Host(TestSounds.BUZZER, 1.0F, List.of(left));
        refused(helper, () -> Audio.chord(level, host, TestSounds.BEEP, List.of(), ""), "no lines at all");
        refused(helper, () -> Audio.chord(level, host, TestSounds.BEEP, List.of(List.of()), ""), "an empty line");
        refused(helper, () -> Audio.chord(level, host, TestSounds.BEEP,
                Collections.nCopies(ChordSoundPayload.MAX_PARTS + 1, CHORD.getFirst()), ""),
                "more lines than one send");
        refused(helper, () -> Audio.chord(level, host, TestSounds.TUNE, CHORD, ""), "a made sound of the interface");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void chord_arrivesAsItWasSent(final GameTestHelper helper) {
        final ChordSoundPayload sent = new ChordSoundPayload(TestSounds.BEEP.id(), 10.5, 64.0, -3.25, CHORD,
                "jstests:chord");
        final RegistryFriendlyByteBuf wire = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        try {
            ChordSoundPayload.STREAM_CODEC.encode(wire, sent);
            helper.assertTrue(sent.equals(ChordSoundPayload.STREAM_CODEC.decode(wire)),
                    "every line, the place and the voice arrive as they were sent");
            helper.assertTrue(wire.readableBytes() == 0, "and nothing is left over on the wire");
        } finally {
            wire.release();
        }
        helper.succeed();
    }

    private static void refused(final GameTestHelper helper, final Runnable call, final String what) {
        try {
            call.run();
        } catch (final IllegalArgumentException expected) {
            return;
        }
        helper.fail(what + " is refused");
    }

    /** A machine playing through a device, at a volume, from its speakers. */
    private record Host(AudioDevice audioDevice, float audioVolume, List<Vec3> audioOutputs) implements IAudioHost {

        @Override
        public SoundContext soundContext() {
            return SoundContext.EMPTY.with(SoundContext.ERA, "vintage");
        }
    }
}
