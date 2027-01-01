#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>
#include <minecraft:matrix.glsl>
#include <minecraft:texture_sampling.glsl>
#include <minecraft:oit.glsl>
#include <minecraft:terrainglobals.glsl>
#ifndef MULTIDRAW_TERRAIN
    #include <minecraft:chunksection.glsl>
#endif

uniform sampler2D Sampler0;

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec4 vertexColor;
layout(location = 3) in vec2 texCoord0;
layout(location = 4) in float chunkVisibility;
layout(location = 5) in vec4 voidProj; // Void Gear

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif

vec4 calculateFinalColor(vec4 color) {
    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    vec4 fogColor = vec4(FogColor.rgb * color.a, FogColor.a);
    #else
    vec4 fogColor = FogColor;
    #endif
    return apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, fogColor);
}

// ---- Void Gear: the end portal effect on Void Blocks ----
// Their textures are one flat colour that no other block uses. Those pixels get the portal instead.
const vec3 VOID_MARK = vec3(3.0, 1.0, 2.0) / 255.0;
const vec3 WHITE_VOID_MARK = vec3(252.0, 254.0, 253.0) / 255.0;

// same colours and layer movement as vanilla's rendertype_end_portal shader
const vec3 VOID_COLORS[16] = vec3[](
    vec3(0.022087, 0.098399, 0.110818), vec3(0.011892, 0.095924, 0.089485),
    vec3(0.027636, 0.101689, 0.100326), vec3(0.046564, 0.109883, 0.114838),
    vec3(0.064901, 0.117696, 0.097189), vec3(0.063761, 0.086895, 0.123646),
    vec3(0.084817, 0.111994, 0.166380), vec3(0.097489, 0.154120, 0.091064),
    vec3(0.106152, 0.131144, 0.195191), vec3(0.097721, 0.110188, 0.187229),
    vec3(0.133516, 0.138278, 0.148582), vec3(0.070006, 0.243332, 0.235792),
    vec3(0.196766, 0.142899, 0.214696), vec3(0.047281, 0.315338, 0.321970),
    vec3(0.204675, 0.390010, 0.302066), vec3(0.080955, 0.314821, 0.661491)
);

// The block shader cannot read the portal's textures, so this draws the same thing they contain:
// a dim purple sky (end_sky) and sparse gray stars with a short tail (end_portal, 256x256).
float void_hash(ivec2 cell, int salt) {
    uint h = uint(cell.x) * 374761393u + uint(cell.y) * 668265263u + uint(salt) * 2246822519u;
    h = (h ^ (h >> 13)) * 1274126177u;
    h ^= h >> 16;
    return float(h & 65535u) / 65535.0;
}

float void_stars(vec2 uv) {
    ivec2 texel = ivec2(fract(uv) * 256.0);
    ivec2 cell = texel / 8; // at most one star in every 8x8 cell
    if (void_hash(cell, 1) > 0.65) {
        return 0.0;
    }
    ivec2 star = ivec2(1 + int(void_hash(cell, 2) * 5.99), 1 + int(void_hash(cell, 3) * 4.99));
    ivec2 offset = texel - cell * 8 - star;
    float brightness = 0.15 + 0.85 * void_hash(cell, 4);

    if (offset.x == 0) {
        if (offset.y == 0) return brightness;
        if (offset.y == 1) return brightness * 0.4;
        if (offset.y == 2) return brightness * 0.12;
    } else if (abs(offset.x) == 1 && (offset.y == 0 || offset.y == 1)) {
        return brightness * 0.1;
    }
    return 0.0;
}

vec3 void_portal(vec4 proj) {
    vec2 screen = proj.xy / proj.w;
    vec3 sky = vec3(115.0, 88.0, 156.0) / 255.0 * (0.8 + 0.4 * void_hash(ivec2(screen * 128.0), 99));
    vec3 color = sky * VOID_COLORS[0];
    for (int i = 0; i < 15; i++) {
        float layer = float(i + 1);
        mat4 translate = mat4(
            1.0, 0.0, 0.0, 17.0 / layer,
            0.0, 1.0, 0.0, (2.0 + layer / 1.5) * (GameTime * 1.5),
            0.0, 0.0, 1.0, 0.0,
            0.0, 0.0, 0.0, 1.0
        );
        mat4 scaleTranslate = mat4(
            0.5, 0.0, 0.0, 0.25,
            0.0, 0.5, 0.0, 0.25,
            0.0, 0.0, 1.0, 0.0,
            0.0, 0.0, 0.0, 1.0
        );
        mat2 rotate = mat2_rotate_z(radians((layer * layer * 4321.0 + layer * 9.0) * 2.0));
        mat2 scale = mat2((4.5 - layer / 4.0) * 2.0);
        vec4 p = proj * (mat4(scale * rotate) * translate * scaleTranslate);
        color += void_stars(p.xy / p.w) * VOID_COLORS[i];
    }
    return color;
}

void main() {
    vec4 color = (UseRgss == 1 ? sampleRGSS(Sampler0, texCoord0, 1.0f / TextureSize) : sampleNearest(Sampler0, texCoord0, 1.0f / TextureSize)) * vertexColor;
    #ifndef OIT_ALPHA_ONLY
    vec3 texel = textureLod(Sampler0, texCoord0, 0.0).rgb;
    bool isVoid = all(lessThan(abs(texel - VOID_MARK), vec3(0.6 / 255.0)));
    bool isWhiteVoid = all(lessThan(abs(texel - WHITE_VOID_MARK), vec3(0.6 / 255.0)));
    if (isVoid || isWhiteVoid) {
        // not lit or shaded, like the real portal
        vec3 portal = void_portal(voidProj);
        // the white block is the negative, in black and white only
        float gray = dot(portal, vec3(0.299, 0.587, 0.114));
        color.rgb = isWhiteVoid ? vec3(clamp(1.0 - gray * 2.0, 0.0, 1.0)) : portal;
    }
    color = mix(FogColor * vec4(1, 1, 1, color.a), color, chunkVisibility);
    #endif
    #ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT) {
        discard;
    }
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
