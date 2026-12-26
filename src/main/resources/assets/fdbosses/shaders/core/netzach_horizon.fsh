#version 150

in vec2 texCoord0;
in vec3 pixelPos;
in vec4 vertexColor;

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float time;

#define LIGHTNINGS_MAX 5

// x y z size alpha
uniform float lightningsData[LIGHTNINGS_MAX * 5];

out vec4 fragColor;

#define PI 3.14

float hash1(float p){
    p *= 434.0;
    p = fract(p * .1031);
    p *= p + 33.33;
    p *= p + p;
    return fract(p);
}

const uint k = 1103515245U;

vec3 hashwithoutsine33( uvec3 x )
{
    x = ((x>>8U)^x.yzx)*k;
    x = ((x>>8U)^x.yzx)*k;
    x = ((x>>8U)^x.yzx)*k;

    return vec3(x)*(1.0/float(0xffffffffU));
}

//https://www.shadertoy.com/view/XlGcRh
float hashwithoutsine13(vec3 p3)
{
    p3  = fract(p3 * .1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}


const vec3 GRADIENTS[32] = vec3[](

        vec3( 1, 1, 0), vec3(-1, 1, 0),
        vec3( 1,-1, 0), vec3(-1,-1, 0),

        vec3( 1, 0, 1), vec3(-1, 0, 1),
        vec3( 1, 0,-1), vec3(-1, 0,-1),

        vec3( 0, 1, 1), vec3( 0,-1, 1),
        vec3( 0, 1,-1), vec3( 0,-1,-1),

        vec3( 0.5773503,  0.5773503,  0.5773503),
        vec3(-0.5773503,  0.5773503,  0.5773503),
        vec3( 0.5773503, -0.5773503,  0.5773503),
        vec3(-0.5773503, -0.5773503,  0.5773503),

        vec3( 0.5773503,  0.5773503, -0.5773503),
        vec3(-0.5773503,  0.5773503, -0.5773503),
        vec3( 0.5773503, -0.5773503, -0.5773503),
        vec3(-0.5773503, -0.5773503, -0.5773503),

        vec3( 0.7071068,  0.7071068, 0.0),
        vec3(-0.7071068,  0.7071068, 0.0),
        vec3( 0.7071068, -0.7071068, 0.0),
        vec3(-0.7071068, -0.7071068, 0.0),

        vec3( 0.7071068, 0.0,  0.7071068),
        vec3(-0.7071068, 0.0,  0.7071068),
        vec3( 0.7071068, 0.0, -0.7071068),
        vec3(-0.7071068, 0.0, -0.7071068),

        vec3(0.0,  0.7071068,  0.7071068),
        vec3(0.0, -0.7071068,  0.7071068),
        vec3(0.0,  0.7071068, -0.7071068),
        vec3(0.0, -0.7071068, -0.7071068)

);


vec3 generateGradientVector(float x,float y,float z){
    return GRADIENTS[uint(hashwithoutsine13(vec3(x, y, z)) * 32) & 31u];
}

float dotPr(float dx, float dy, float dz,float lx,float ly,float lz,float xo,float yo,float zo){

    vec3 gradient = generateGradientVector(
            dx + xo,
            dy + yo,
            dz + zo
    );

    vec3 toLocal = vec3(
            lx - xo,
            ly - yo,
            lz - zo
    );

    return dot(toLocal,gradient);
}

float fade(float t) {
    return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
}

float perlinNoise3d(float x,float y,float z,float sections){

    x = x * sections;
    y = y * sections;
    z = z * sections;

    float dx = floor(x);
    float dy = floor(y);
    float dz = floor(z);

    float lx = fract(x);
    float ly = fract(y);
    float lz = fract(z);

    float val1 = dotPr(dx,dy,dz,lx,ly,lz,0.,0.,0.);
    float val2 = dotPr(dx,dy,dz,lx,ly,lz,1.,0.,0.);

    float val3 = dotPr(dx,dy,dz,lx,ly,lz,0.,1.,0.);
    float val4 = dotPr(dx,dy,dz,lx,ly,lz,1.,1.,0.);

    float val5 = dotPr(dx,dy,dz,lx,ly,lz,0.,0.,1.);
    float val6 = dotPr(dx,dy,dz,lx,ly,lz,1.,0.,1.);

    float val7 = dotPr(dx,dy,dz,lx,ly,lz,0.,1.,1.);
    float val8 = dotPr(dx,dy,dz,lx,ly,lz,1.,1.,1.);


    lx = fade(lx);
    ly = fade(ly);
    lz = fade(lz);

    float val9 = mix(val1,val2,lx);
    float val10 = mix(val3,val4,lx);
    float val11 = mix(val5,val6,lx);
    float val12 = mix(val7,val8,lx);

    float val13 = mix(val9,val10,ly);
    float val14 = mix(val11,val12,ly);

    float final = mix(val13,val14,lz);

    return final;
}

vec4 lightnings(vec3 spherePos, vec4 col){
    vec4 result = col;

    for (int i = 0; i < LIGHTNINGS_MAX; i++){
        int index = i * 5;

        float lx = lightningsData[index];
        float ly = lightningsData[index + 1];
        float lz = lightningsData[index + 2];
        float lrad = lightningsData[index + 3];
        float lalpha = lightningsData[index + 4];

        if (lalpha == 0) continue;

        float d = dot(spherePos, normalize(vec3(lx, ly, lz)));

        float edge = 1.0 / sqrt(1.0 + lrad * lrad * 2);
        float strength = smoothstep(edge, 1.0, d);

        result *= 1 + strength * lalpha * 2 + vec4(1, 0.6, 0.1, 0) * strength * lalpha;

    }

    return result;
}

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

    vec3 center = normalize(vec3(0.25, 1, -0.24));

    vec3 right = normalize(cross(center, vec3(0,1,0)));
    vec3 up = cross(right, center);

    float z = dot(spherePos, center);

    float distortionStrength = 0.0;

    vec2 localPos = vec2(
            dot(spherePos, right),
            dot(spherePos, up)
    ) / z;

    if (z > 0.0) {
        vec2 ellipseSize = vec2(0.75, 0.35);

        float dist = length(localPos / ellipseSize);

        distortionStrength = 1.0 - smoothstep(0.0, 1.0, dist);
    }

    float distortion = 0;

    if (distortionStrength > 0){
        distortion = perlinNoise3d(localPos.x, localPos.y, time * 0.0025, 5);
    }

    float r = distortion * PI / 4;
    vec2 rot = vec2(sin(r), cos(r)) * distortionStrength * 0.025;

    vec2 pickPointRed = texCoord0 + rot + normalize(vec2(0, 1)) * distortionStrength * 0.00175;
    vec2 pickPointGreen = texCoord0 + rot + normalize(vec2(-1,-1)) * distortionStrength * 0.00175;
    vec2 pickPointBlue = texCoord0 + rot + normalize(vec2(1,-1)) * distortionStrength * 0.00175;

    vec4 texelR = vertexColor * texture(Sampler0, pickPointRed);
    vec4 texelG = vertexColor * texture(Sampler0, pickPointGreen);
    vec4 texelB = vertexColor * texture(Sampler0, pickPointBlue);

    float md = 1 + (distortionStrength * (sin(time * 0.04) + 1) * 0.5);

    vec4 col = vec4(texelR.r * md, texelG.g * md, texelB.b * md, texelR.a) + horizon + clock;

    col = lightnings(spherePos, col);

    fragColor = col * ColorModulator;
}
