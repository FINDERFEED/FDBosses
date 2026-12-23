#version 150

in vec3 fragmentPosition;
out vec4 fragColor;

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

float simplexNoise3d(float x, float y, float z, float sections) {
    vec3 point = vec3(x, y, z) * sections;
    vec3 skewed = point + (point.x + point.y + point.z) / 3.0;

    vec3 cell = floor(skewed);
    vec3 local = skewed - cell;

    float xy = local.x >= local.y ? 1.0 : 0.0;
    float yz = local.y >= local.z ? 1.0 : 0.0;
    float xz = local.x >= local.z ? 1.0 : 0.0;
    vec3 first = vec3(xy * xz, (1.0 - xy) * yz, (1.0 - xz) * (1.0 - yz));
    vec3 second = vec3(1.0) - vec3((1.0 - xy) * (1.0 - xz), xy * (1.0 - yz), xz * yz);

    vec3 origin = point - cell + (cell.x + cell.y + cell.z) / 6.0;

    vec3 gradient = generateGradientVector(cell.x, cell.y, cell.z);
    float weight = max(0.5 - dot(origin, origin), 0.0);
    weight *= weight;
    float value = weight * weight * dot(gradient, origin);

    vec3 corner = cell + first;
    gradient = generateGradientVector(corner.x, corner.y, corner.z);
    vec3 delta = origin - first + 1.0 / 6.0;
    weight = max(0.5 - dot(delta, delta), 0.0);
    weight *= weight;
    value += weight * weight * dot(gradient, delta);

    corner = cell + second;
    gradient = generateGradientVector(corner.x, corner.y, corner.z);
    delta = origin - second + 2.0 / 6.0;
    weight = max(0.5 - dot(delta, delta), 0.0);
    weight *= weight;
    value += weight * weight * dot(gradient, delta);

    corner = cell + 1.0;
    gradient = generateGradientVector(corner.x, corner.y, corner.z);
    delta = origin - 1.0 + 0.5;
    weight = max(0.5 - dot(delta, delta), 0.0);
    weight *= weight;
    value += weight * weight * dot(gradient, delta);

    return value * 50.0;
}

float simplexNoise(float x, float y, float z, float sections, float octaves, float lacunarity) {
    float value = 0.0;
    float amplitude = 1.0;

    for (float i = 0.0; i < octaves; ++i) {
        value += amplitude * simplexNoise3d(x, y, z, sections);
        sections *= 2.0;
        amplitude *= lacunarity;
    }

    return value;
}

vec4 srcAlphaOneMinusSrcAlpha(vec4 dest, vec4 source){

    float asour = source.w;

    return vec4(
            source.r * asour + dest.r * (1. - asour),
            source.g * asour + dest.g * (1. - asour),
            source.b * asour + dest.b * (1. - asour),
            source.a * asour + dest.a * (1. - asour)
    );

}

vec4 srcOneSrcAlpha(vec4 src, vec4 dest){

    return vec4(
            src.r + dest.r * src.a,
            src.g + dest.g * src.a,
            src.b + dest.b * src.a,
            src.a + dest.a * src.a
    );
}

float stars(vec3 pixel){

    pixel *= 450;
    pixel = floor(pixel);
    float v = hashwithoutsine13(pixel);

    if (v >= 0.998){
        return 1;
    }else{
        return 0;
    }

}

float noiseEdge(float noiseValue, float edge){

    if (noiseValue < edge){
        return 0;
    }else{
        return (noiseValue - edge) / (1 - edge);
    }

}

float normalizeNoise(float val){
    return 0.5 * (val + 1);
}

void main() {

    vec4 fog1 = vec4(0.42, 0.292, 0.096, 1.0);
    vec4 fog2 = vec4(0.44, 0.362, 0.192, 1.0);
    vec4 brightFog = vec4(1.0, 0.89, 0.53, 1.0);
    vec4 star = vec4(1, 0.6, 0.2, 1.0);
    vec4 white = vec4(1, 1, 0.6, 1.0);


    vec3 direction = normalize(fragmentPosition);
    float starValue = stars(fragmentPosition);

    float noise = simplexNoise(direction.x, direction.y, direction.z, 0.5, 2, 0.5);
    noise = normalizeNoise(noise);
    starValue *= noise;

    float noiseFog1 = simplexNoise(direction.x, direction.y, direction.z, 2, 3, 0.4);
    float aroundTheWooorldAroundTheWooorld = simplexNoise(direction.x + 529, direction.y + 454, direction.z + 943, 0.2f, 1, 0.5);

    noiseFog1 = normalizeNoise(noiseFog1) * 0.5;
    noiseFog1 *= smoothstep(0, 1, noiseEdge((1 - abs(aroundTheWooorldAroundTheWooorld)), 0.65));

    vec4 col = noiseFog1 * fog1;
    vec4 stars = mix(star, white, smoothstep(0, 1, noise)) * starValue;


    float noiseFog2Global = simplexNoise(direction.x + 54, direction.y - 434, direction.z + 343, 5, 4, 0.25);
    noiseFog2Global = normalizeNoise(noiseFog2Global) * 0.1;

    vec4 globalFog = fog2 * noiseFog2Global;

    float nebulaMask = simplexNoise(direction.x - 64, direction.y + 240, direction.z + 25, 1, 1, 0.5);
    float nebula = 1 - abs(simplexNoise(direction.x - 935, direction.y + 210, direction.z + 25, 3, 5, 0.4));
    nebula *= noiseEdge(max(0, nebulaMask), 0.1);

    vec4 nebulaCol = pow(nebula * 2, 3) * fog1;

    vec4 final = col + stars + globalFog + nebulaCol;

    fragColor = vec4(final);
}
