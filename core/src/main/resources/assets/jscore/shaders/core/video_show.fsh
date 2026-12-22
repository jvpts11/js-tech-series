#version 150

// A video's picture as a screen shows it, from how bright, how blue and how red it is kept. The weights are
// VideoColour's on the Java side.

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

in vec2 texCoord0;

out vec4 fragColor;

void main() {
    float bright = texture(Sampler0, texCoord0).r;
    float blue = texture(Sampler1, texCoord0).r - 128.0 / 255.0;
    float red = texture(Sampler2, texCoord0).r - 128.0 / 255.0;
    fragColor = vec4(clamp(vec3(bright + 1.5748 * red, bright - 0.1873 * blue - 0.4681 * red,
            bright + 1.8556 * blue), 0.0, 1.0), 1.0);
}
