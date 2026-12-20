#version 150

in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec3 fragmentPosition;

void main() {
    fragmentPosition = Position;
    vec4 pos = ProjMat * ModelViewMat * vec4(Position.x, Position.y, Position.z, 1.0);
    gl_Position = pos;
}
