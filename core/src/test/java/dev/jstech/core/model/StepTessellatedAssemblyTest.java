/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * A STEP file whose parts are not all written alike: one that carries its own triangles is drawn by them, and one
 * beside it that has only its exact solid is still drawn by that.
 */
class StepTessellatedAssemblyTest {

    private static final String BEGINNING = "ISO-10303-21;\nHEADER;\nFILE_DESCRIPTION((''),'2;1');\n"
            + "FILE_NAME('test','',(''),(''),'','','');\nFILE_SCHEMA(('AUTOMOTIVE_DESIGN'));\nENDSEC;\nDATA;\n"
            + "#1=(LENGTH_UNIT() NAMED_UNIT(*) SI_UNIT(.MILLI.,.METRE.));\n";
    private static final String END = "ENDSEC;\nEND-ISO-10303-21;\n";
    /* A solid of four flat faces, #30, as an exact solid writes it. */
    private static final String EXACT = """
            #10=CARTESIAN_POINT('',(0.,0.,0.));
            #11=CARTESIAN_POINT('',(10.,0.,0.));
            #12=CARTESIAN_POINT('',(0.,10.,0.));
            #13=CARTESIAN_POINT('',(0.,0.,10.));
            #14=POLY_LOOP('',(#10,#12,#11));
            #15=POLY_LOOP('',(#10,#11,#13));
            #16=POLY_LOOP('',(#11,#12,#13));
            #17=POLY_LOOP('',(#12,#10,#13));
            #18=FACE_OUTER_BOUND('',#14,.T.);
            #19=FACE_OUTER_BOUND('',#15,.T.);
            #20=FACE_OUTER_BOUND('',#16,.T.);
            #21=FACE_OUTER_BOUND('',#17,.T.);
            #22=FACE_SURFACE('',(#18),$,.T.);
            #23=FACE_SURFACE('',(#19),$,.T.);
            #24=FACE_SURFACE('',(#20),$,.T.);
            #25=FACE_SURFACE('',(#21),$,.T.);
            #26=CLOSED_SHELL('',(#22,#23,#24,#25));
            #30=FACETED_BREP('',#26);
            """;
    /* Two triangles, #42, as a part that carries what it is drawn by writes them. */
    private static final String TRIANGLES = """
            #40=COORDINATES_LIST('',4,((20.,0.,0.),(30.,0.,0.),(30.,10.,0.),(20.,10.,0.)));
            #41=TRIANGULATED_FACE('',#40,4,(),$,(),((1,2,3),(1,3,4)));
            #42=TESSELLATED_SOLID('',(#41),$);
            """;

    @Test
    void read_aPartOfExactSolidsBesideOneOfTrianglesIsStillDrawn() {
        final ModelData read = read(EXACT + TRIANGLES + product(50, "housing", "#30") + product(60, "gauge", "#42"));
        assertEquals(4, triangles(read, "housing"), "the part with no triangles of its own, by its solid");
        assertEquals(2, triangles(read, "gauge"), "and the other by the triangles it carries");
    }

    @Test
    void read_aPartOfBothIsDrawnOnceByItsTriangles() {
        final ModelData read = read(EXACT + TRIANGLES + product(50, "housing", "#30,#42"));
        assertEquals(2, triangles(read, "housing"));
    }

    @Test
    void read_aFileOfShapesAloneIsDrawnByItsTriangles() {
        final ModelData read = read(EXACT + TRIANGLES);
        assertEquals(2, triangles(read, read.bones().getFirst().name()));
    }

    /* A product whose shape is {@code items}, its lines numbered from {@code id}. */
    private static String product(final int id, final String name, final String items) {
        return """
                #%1$d0=PRODUCT('%2$s','%2$s','',());
                #%1$d1=PRODUCT_DEFINITION_FORMATION('','',#%1$d0);
                #%1$d2=PRODUCT_DEFINITION('design','',#%1$d1,$);
                #%1$d3=PRODUCT_DEFINITION_SHAPE('','',#%1$d2);
                #%1$d4=SHAPE_REPRESENTATION('%2$s',(%3$s),$);
                #%1$d5=SHAPE_DEFINITION_REPRESENTATION(#%1$d3,#%1$d4);
                """.formatted(id, name, items);
    }

    private static ModelData read(final String data) {
        return StepReader.read("test", (BEGINNING + data + END).getBytes(StandardCharsets.ISO_8859_1));
    }

    private static int triangles(final ModelData data, final String bone) {
        return data.bone(bone).orElseThrow().meshes().stream().mapToInt(mesh -> mesh.triangles().length / 3).sum();
    }
}
