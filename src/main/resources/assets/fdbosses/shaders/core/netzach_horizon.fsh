#version 150

in vec2 texCoord0;
in vec3 pixelPos;
in vec4 vertexColor;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float time;

out vec4 fragColor;

void main() {

    vec4 brass = vec4(1.0, 0.59, 0.16, 1);
    vec4 core = vec4(1.65, 1.65, 1.65, 1);

    vec3 spherePos = normalize(pixelPos);

    float horizonMinusOneDawnP = abs(dot(spherePos, vec3(0,1,0)));
    float horizonMinusOneDawn = 1 - smoothstep(0, 0.15, horizonMinusOneDawnP);
    float horizonMinusOneDawnCore = 1 - smoothstep(0, 0.075, horizonMinusOneDawnP);

    float clockCoreP = dot(spherePos, vec3(-1,0,0));
    float clockCore = 1 - smoothstep(1, 0.875, clockCoreP);
    float clockCoreCore = 1 - smoothstep(1, 0.975, clockCoreP);

    vec4 horizon = horizonMinusOneDawn * horizonMinusOneDawn * brass + horizonMinusOneDawnCore * horizonMinusOneDawnCore * core;
    vec4 clock = clockCore * clockCore * brass + clockCoreCore * core;

    vec4 texel = vertexColor * texture(Sampler0, texCoord0) + horizon + clock;

    fragColor = texel * ColorModulator;
}
