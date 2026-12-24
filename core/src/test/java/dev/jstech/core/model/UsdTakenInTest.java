/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.font.PngWriter;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * What a USD stage takes in from another file keeps the look it has there, and a skeleton moved at some times and
 * turned at others is, at each of them, where both say.
 */
class UsdTakenInTest {

    private static final double EPSILON = 1.0e-4;
    /* A centimetre, USD's unit unless a stage says another, in the game's pixels. */
    private static final float CENTIMETRE = 16.0F / 100.0F;
    private static final String ROOM = """
            #usda 1.0
            (
                defaultPrim = "Room"
            )

            def Xform "Room"
            {
                def "Seat" (
                    references = @./props.usda@</Chair>
                )
                {
                }
            }
            """;
    /* A chair, painted by the material that the path in {@code %1$s} names, which stands beside it. */
    private static final String CHAIR = """
            #usda 1.0

            def Mesh "Chair"
            {
                point3f[] points = [(0, 0, 0), (4, 0, 0), (4, 1, 0)]
                int[] faceVertexCounts = [3]
                int[] faceVertexIndices = [0, 1, 2]
                texCoord2f[] primvars:st = [(0, 0), (1, 0), (1, 1)] (
                    interpolation = "faceVarying"
                )
                rel material:binding = <%1$s>
            }

            """;
    /* That material, its picture reached through a shader joined to another. */
    private static final String WOOD = """
            def Material "%2$s"
            {
                token outputs:surface.connect = <%1$s/Surface.outputs:surface>

                def Shader "Surface"
                {
                    uniform token info:id = "UsdPreviewSurface"
                    color3f inputs:diffuseColor.connect = <%1$s/Picture.outputs:rgb>
                    token outputs:surface
                }

                def Shader "Picture"
                {
                    uniform token info:id = "UsdUVTexture"
                    asset inputs:file = @textures/wood.png@
                    float3 outputs:rgb
                }
            }
            """;
    /*
     * An arm whose elbow goes from 10 cm to 20 above the shoulder and turns a quarter round Z, both in a second and
     * both sampled only at its start and its end, while its size is sampled halfway too.
     */
    private static final String ARM = """
            #usda 1.0
            (
                defaultPrim = "Arm"
                metersPerUnit = 0.01
                upAxis = "Y"
                startTimeCode = 0
                endTimeCode = 10
                timeCodesPerSecond = 10
            )

            def SkelRoot "Arm"
            {
                def Skeleton "Bones"
                {
                    uniform token[] joints = ["Shoulder", "Shoulder/Elbow"]
                    uniform matrix4d[] restTransforms = [((1, 0, 0, 0), (0, 1, 0, 0), (0, 0, 1, 0), (0, 0, 0, 1)),
                        ((1, 0, 0, 0), (0, 1, 0, 0), (0, 0, 1, 0), (0, 10, 0, 1))]
                    rel skel:animationSource = </Arm/Bones/Wave>

                    def SkelAnimation "Wave"
                    {
                        uniform token[] joints = ["Shoulder/Elbow"]
                        float3[] translations.timeSamples = {
                            0: [(0, 10, 0)],
                            10: [(0, 20, 0)],
                        }
                        quatf[] rotations.timeSamples = {
                            0: [(1, 0, 0, 0)],
                            10: [(0.70710677, 0, 0, 0.70710677)],
                        }
                        float3[] scales.timeSamples = {
                            0: [(1, 1, 1)],
                            5: [(1, 1, 1)],
                            10: [(1, 1, 1)],
                        }
                    }
                }
            }
            """;

    @Test
    void read_aMeshTakenInKeepsAMaterialThatStandsOutsideIt() {
        final String wood = "def Scope \"Looks\"\n{\n" + WOOD.formatted("/Looks/Wood", "Wood") + "}\n";
        assertWooden(CHAIR.formatted("/Looks/Wood") + wood);
    }

    @Test
    void read_aMaterialNamedAsThePrimAndMoreIsNotTakenForAPartOfIt() {
        assertWooden(CHAIR.formatted("/ChairWood") + WOOD.formatted("/ChairWood", "ChairWood"));
    }

    @Test
    void skeleton_betweenItsSamplesIsOnTheWayFromOneToTheNext() {
        final ModelAnimation.Tracks elbow = UsdReader.read("arm.usda", ARM.getBytes(StandardCharsets.UTF_8),
                path -> null).animations().getFirst().bones().get("Elbow");
        final float[] move = new float[3];
        elbow.position().evaluate(0.5, new ExpressionContext(), move);
        assertEquals(5 * CENTIMETRE, move[1], EPSILON, "halfway up from its rest");
        final float[] turn = new float[4];
        elbow.rotation().evaluate(0.5, new ExpressionContext(), turn);
        assertEquals(Math.sin(Math.PI / 8), Math.abs(turn[2]), EPSILON, "and an eighth of a turn round Z");
    }

    /* The seat of the room, taken in from the file {@code props}, is one mesh painted with the wood's picture. */
    private static void assertWooden(final String props) {
        final ModelData room = UsdReader.read("room.usda", ROOM.getBytes(StandardCharsets.UTF_8),
                path -> switch (path) {
                    case "props.usda" -> props.getBytes(StandardCharsets.UTF_8);
                    case "textures/wood.png" -> PngWriter.rgba(2, 2, (x, y) -> 0xFFC8A03C);
                    default -> null;
                });
        assertEquals(2, room.bones().size(), "the room and its seat, and no bone for the look");
        final ModelMesh seat = room.bone("Seat").orElseThrow().meshes().getFirst();
        assertEquals("textures/wood.png", room.textures().get(seat.texture()).name());
        assertTrue(room.textures().get(seat.texture()).embedded(), "with its picture read");
    }
}
