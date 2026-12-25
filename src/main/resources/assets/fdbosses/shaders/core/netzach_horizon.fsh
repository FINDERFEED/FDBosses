#version 150

in vec2 texCoord0;
in vec4 vertexColor;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

out vec4 fragColor;

void main() {
    vec4 texel = vertexColor * texture(Sampler0, texCoord0);

    fragColor = texel * ColorModulator;
}
