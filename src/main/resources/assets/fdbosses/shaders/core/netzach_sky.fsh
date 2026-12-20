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

float simplexNoise(float x, float y, float z, float sections, float octaves) {
    float value = 0.0;
    float amplitude = 1.0;
    for (float i = 0.0; i < octaves; ++i) {
        value += amplitude * simplexNoise3d(x, y, z, sections);
        sections *= 2.0;
        amplitude *= 0.5;
    }
    return value;
}

void main() {
    vec3 direction = normalize(fragmentPosition);
    float value = simplexNoise(direction.x, direction.y, direction.z, 2.0, 3);
    fragColor = vec4(vec3(value * 0.5 + 0.5), 1.0);
}
