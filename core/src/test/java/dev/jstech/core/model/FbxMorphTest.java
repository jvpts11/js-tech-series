/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** An FBX mesh's own turn and size, which its blend shapes take as its corners do. */
class FbxMorphTest {

    private static final float EPSILON = 1.0e-3F;
    /* One corner of a triangle smiling a unit to the east, on a mesh made twice as big, turned and moved. */
    private static final String FACE = """
            ; FBX 7.4.0 project file
            FBXHeaderExtension:  {
                FBXVersion: 7400
            }
            Objects:  {
                Geometry: 10, "Geometry::Face", "Mesh" {
                    Vertices: *9 {
                        a: 0.0,0.0,0.0,1.0,0.0,0.0,0.0,1.0,0.0
                    }
                    PolygonVertexIndex: *3 {
                        a: 0,1,-3
                    }
                }
                Geometry: 42, "Geometry::Smile", "Shape" {
                    Indexes: *1 {
                        a: 1
                    }
                    Vertices: *3 {
                        a: 1.0,0.0,0.0
                    }
                }
                Deformer: 40, "Deformer::Shapes", "BlendShape" {
                }
                Deformer: 41, "SubDeformer::Smile", "BlendShapeChannel" {
                }
                Model: 20, "Model::Face", "Mesh" {
                    Properties70:  {
                        P: "GeometricTranslation", "Vector3D", "Vector", "", 5.0,0.0,0.0
                        P: "GeometricRotation", "Vector3D", "Vector", "", 0.0,0.0,90.0
                        P: "GeometricScaling", "Vector3D", "Vector", "", 2.0,2.0,2.0
                    }
                }
            }
            Connections:  {
                C: "OO",20,0
                C: "OO",10,20
                C: "OO",40,10
                C: "OO",41,40
                C: "OO",42,41
            }
            """;

    @Test
    void read_turnsAndSizesAMorphsMovesAsTheCornersTheyMove() {
        final ModelMesh face = FbxReader.read("face", FACE.getBytes(StandardCharsets.UTF_8)).bone("Face").orElseThrow()
                .meshes().getFirst();
        assertArrayEquals(new float[] {5, 0, 0, 5, 2, 0, 3, 0, 0}, face.positions(), EPSILON,
                "the corners are made twice as big, turned a quarter and moved");
        assertArrayEquals(new float[] {0, 0, 0, 0, 2, 0, 0, 0, 0}, face.morphs().getFirst().moves(), EPSILON,
                "the move is as big and turned as they are, and is a way to go, so it is not moved");
    }
}
