#version 150

// Poses a model's corners into a buffer on the graphics card, for a shader pack's own program to draw from: each
// corner laid out as the pack has it, word by word, and handed on with its place, its normal, its tangent, its colour
// and its light worked out for the frame. Where each of those is among the words is told before this is compiled, as
// PLACE's three words are always the first. Instances holds four texels a bone: the three rows of its place, then its
// colour. A hidden bone's are all zero, which puts its faces in one point.

in vec3 Position;
in uvec4 Corner0;
in uvec4 Corner1;
in uvec4 Corner2;
in uvec4 Corner3;
in uint Part;

uniform samplerBuffer Instances;
uniform uint Light;
uniform uint Overlay;
uniform int Lamps;
uniform vec3 Sides[6];

out vec3 Placed;
flat out uint Word3;
flat out uint Word4;
flat out uint Word5;
flat out uint Word6;
flat out uint Word7;
flat out uint Word8;
flat out uint Word9;
flat out uint Word10;
flat out uint Word11;
flat out uint Word12;
flat out uint Word13;
flat out uint Word14;
flat out uint Word15;

const uint FULL = 0x00F000F0u;

vec3 direction(uint word) {
    ivec3 bytes = ivec3(int(word & 0xFFu), int(word >> 8 & 0xFFu), int(word >> 16 & 0xFFu));
    return vec3(bytes - 256 * ivec3(greaterThan(bytes, ivec3(127)))) / 127.0;
}

uint packed(vec3 way, uint word) {
    ivec3 bytes = ivec3(clamp(way, -1.0, 1.0) * 127.0) & 0xFF;
    return uint(bytes.x) | uint(bytes.y) << 8 | uint(bytes.z) << 16 | (word & 0xFF000000u);
}

vec3 turned(vec3 way, vec3 otherwise) {
    return dot(way, way) == 0.0 ? otherwise : normalize(way);
}

void main() {
    uint words[16] = uint[16](Corner0.x, Corner0.y, Corner0.z, Corner0.w, Corner1.x, Corner1.y, Corner1.z, Corner1.w,
            Corner2.x, Corner2.y, Corner2.z, Corner2.w, Corner3.x, Corner3.y, Corner3.z, Corner3.w);
    int bone = int(Part >> 1) * 4;
    bool glow = (Part & 1u) == 1u;
    vec4 row0 = texelFetch(Instances, bone);
    vec4 row1 = texelFetch(Instances, bone + 1);
    vec4 row2 = texelFetch(Instances, bone + 2);
    vec4 tint = texelFetch(Instances, bone + 3);
    vec4 local = vec4(Position, 1.0);
    Placed = vec3(dot(row0, local), dot(row1, local), dot(row2, local));

    // The rows' turn, transposed; its inverse turns the normals as the faces are turned, stretched or not.
    mat3 turn = mat3(row0.xyz, row1.xyz, row2.xyz);
    vec3 normal = direction(words[NORMAL]);
    normal = determinant(turn) == 0.0 ? normal : turned(inverse(turn) * normal, normal);
    words[NORMAL] = packed(normal, words[NORMAL]);
#if TANGENT >= 0
    vec3 tangent = direction(words[TANGENT]);
    words[TANGENT] = packed(turned(tangent * turn, tangent), words[TANGENT]);
#endif

    // Each side's colour by how much the face looks to it, as the lamps around leave it.
    vec3 around = vec3(1.0);
    if (Lamps == 1 && !glow) {
        vec3 looks = normal * normal;
        around = looks.x * Sides[normal.x >= 0.0 ? 0 : 1] + looks.y * Sides[normal.y >= 0.0 ? 2 : 3]
                + looks.z * Sides[normal.z >= 0.0 ? 4 : 5];
    }
    uvec4 colour = uvec4(clamp(vec4(tint.rgb * around, tint.a) * 255.0 + 0.5, 0.0, 255.0));
    words[COLOUR] = colour.r | colour.g << 8 | colour.b << 16 | colour.a << 24;
    words[LIGHT] = glow ? FULL : Light;
    words[OVERLAY] = Overlay;

    Word3 = words[3];
    Word4 = words[4];
    Word5 = words[5];
    Word6 = words[6];
    Word7 = words[7];
    Word8 = words[8];
    Word9 = words[9];
    Word10 = words[10];
    Word11 = words[11];
    Word12 = words[12];
    Word13 = words[13];
    Word14 = words[14];
    Word15 = words[15];
}
