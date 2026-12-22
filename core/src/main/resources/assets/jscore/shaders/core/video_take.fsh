#version 150

// Part of a picture as a video keeps it: how bright each pixel is, four pixels to one of this target's, and under them
// how blue each two by two are, on the left, and how red, on the right. The weights are VideoColour's on the Java side.

uniform sampler2D Sampler0;
// Where the part is in the picture: its left, its top, its right and its foot, each from 0 to 1.
uniform vec4 Part;
// The video's width and height, and how far from a pixel's middle to look, in its pixels: more than one of the
// picture's go into it where the video is the smaller.
uniform vec2 Size;
uniform float Spread;

out vec4 fragColor;

vec3 look(vec2 pixel) {
    return texture(Sampler0, mix(Part.xy, Part.zw, pixel / Size)).rgb;
}

vec3 mixed(vec2 pixel, float spread) {
    return (look(pixel + vec2(-spread, -spread)) + look(pixel + vec2(spread, -spread))
            + look(pixel + vec2(-spread, spread)) + look(pixel + vec2(spread, spread))) * 0.25;
}

float bright(float x, float y) {
    return dot(mixed(vec2(x + 0.5, y + 0.5), Spread), vec3(0.2126, 0.7152, 0.0722));
}

float tint(float x, float y, vec3 weights) {
    return dot(mixed(vec2(x * 2.0 + 1.0, y * 2.0 + 1.0), 0.5), weights) + 128.0 / 255.0;
}

void main() {
    vec2 at = floor(gl_FragCoord.xy);
    if (at.y < Size.y) {
        float x = at.x * 4.0;
        fragColor = vec4(bright(x, at.y), bright(x + 1.0, at.y), bright(x + 2.0, at.y), bright(x + 3.0, at.y));
        return;
    }
    float half_ = Size.x / 8.0;
    bool blue = at.x < half_;
    vec3 weights = blue ? vec3(-0.1146, -0.3854, 0.5) : vec3(0.5, -0.4542, -0.0458);
    float x = (blue ? at.x : at.x - half_) * 4.0;
    float y = at.y - Size.y;
    fragColor = vec4(tint(x, y, weights), tint(x + 1.0, y, weights), tint(x + 2.0, y, weights),
            tint(x + 3.0, y, weights));
}
