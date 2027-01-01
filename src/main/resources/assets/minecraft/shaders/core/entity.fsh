#version 330
#extension GL_ARB_separate_shader_objects : require

#ifdef GLINT
#include <minecraft:globals.glsl>
#endif
#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>
#include <minecraft:oit.glsl>

uniform sampler2D Sampler0;

#ifdef DISSOLVE
uniform sampler2D DissolveMaskSampler;
#endif

#ifdef GLINT
uniform sampler2D GlintSampler;
#endif

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
#ifdef PER_FACE_LIGHTING
layout(location = 2) in vec4 vertexPerFaceColorBack;
layout(location = 3) in vec4 vertexPerFaceColorFront;
#else
layout(location = 2) in vec4 vertexColor;
#endif

#ifndef EMISSIVE
layout(location = 4) in vec4 lightMapColor;
#endif

#ifndef NO_OVERLAY
layout(location = 5) in vec4 overlayColor;
#endif

layout(location = 6) in vec2 texCoord0;
#ifdef GLINT
layout(location = 7) in vec2 texCoordGlint;
#endif

#ifndef OIT_ALPHA_ONLY
layout(location = 0) out vec4 fragColor;
#endif


// --- Void Gear: live end portal on marker pixels ---
bool voidPortal = false;
vec3 voidColor = vec3(0.0);

float void_hash(vec2 p) {
    vec3 q = fract(vec3(p.xyx) * 0.1031);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

// Sampled by screen position, like the end portal block. time runs 0..1 and loops.
vec3 void_portal(vec2 frag, float time) {
    const vec3 layers[12] = vec3[](
        vec3(20.0, 70.0, 80.0), vec3(16.0, 85.0, 82.0), vec3(30.0, 100.0, 100.0), vec3(45.0, 110.0, 115.0),
        vec3(40.0, 135.0, 115.0), vec3(70.0, 85.0, 125.0), vec3(85.0, 110.0, 165.0), vec3(110.0, 110.0, 115.0),
        vec3(45.0, 165.0, 165.0), vec3(75.0, 75.0, 80.0), vec3(40.0, 190.0, 195.0), vec3(95.0, 180.0, 150.0));
    vec3 color = vec3(5.0, 10.0, 20.0);
    for (int i = 0; i < 12; i++) {
        float n = float(i);
        float cell = 2.0 + mod(n, 3.0);
        float angle = n * 2.39996;
        vec2 p = mat2(cos(angle), sin(angle), -sin(angle), cos(angle)) * frag;
        p += n * vec2(17.3, 53.1);
        p.y += time * 32.0 * cell * (i < 9 ? 1.0 : 2.0);
        vec2 c = mod(floor(p / cell), 32.0);
        if (void_hash(floor(c / 2.0) + n * 19.0) > 0.955 && void_hash(c + n * 7.0) > 0.3) {
            color += layers[i] * 0.8;
        }
    }
    return min(color / 255.0, vec3(1.0));
}

vec4 calculateFinalColor(vec4 color) {
    if (voidPortal) {
        color = vec4(voidColor, 1.0);
    } else {
    #ifndef NO_OVERLAY
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    #endif

    #ifndef EMISSIVE
    color *= lightMapColor;
    #endif
    }

    #ifdef GLINT
    vec4 glintColor = GlintAlpha * texture(GlintSampler, texCoordGlint);
    // Matches BlendFuntion.GLINT
    color.rgb += glintColor.rgb * glintColor.rgb;
    #endif

    #ifdef OIT_ACCUMULATE
    color = sampleColorForAccumulation(color);
    vec4 fogColor = vec4(FogColor.rgb * color.a, FogColor.a);
    #else
    vec4 fogColor = FogColor;
    #endif

    return apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, fogColor);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    vec4 voidTexel = textureLod(Sampler0, texCoord0, 0.0);
    if (abs(voidTexel.a * 255.0 - 252.0) < 0.5 && voidTexel.g == 0.0 && voidTexel.b == 0.0) {
        voidPortal = true;
        voidColor = void_portal(gl_FragCoord.xy, voidTexel.r * 255.0 / 256.0);
        color = vec4(voidColor, 1.0);
    }

    #ifdef OIT_ADDITIVE
    color.a = min(0.99, color.a);
    #endif

    #ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT) {
        discard;
    }
    #endif

    #ifdef PER_FACE_LIGHTING
    vec4 faceVertexColor = gl_FrontFacing ? vertexPerFaceColorFront : vertexPerFaceColorBack;
    #else
    vec4 faceVertexColor = vertexColor;
    #endif

    #ifdef DISSOLVE
    if (faceVertexColor.a < texture(DissolveMaskSampler, texCoord0).a) {
        discard;
    }
    // The dissolve effect entirely replaces translucency
    faceVertexColor.a = 1.0;
    #endif

    color *= faceVertexColor * ColorModulator;

    #ifdef GLINT
    color.a = max(color.a, GlintAlpha);
    #endif

    #ifdef OIT_ALPHA_ONLY
    executeAlphaOnlyPhase(gl_FragCoord.z, color.a);
    #else
    fragColor = calculateFinalColor(color);
    #endif
}
