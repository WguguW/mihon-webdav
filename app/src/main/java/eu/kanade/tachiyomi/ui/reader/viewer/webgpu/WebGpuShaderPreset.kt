package eu.kanade.tachiyomi.ui.reader.viewer.webgpu

import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.MR

/**
 * Built-in WGSL compute shader presets tuned for manga clarity on [ca.mpreg.webgpuviewer.renderer.ImageFilterWgsl].
 *
 * Stored as virtual `builtin:<id>.wgsl` entries so they require no disk copies and survive backup/restore cleanly.
 */
enum class WebGpuShaderPreset(
    val file: String,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val source: String,
) {
    CAS_SHARPEN(
        file = "builtin:cas_sharpen.wgsl",
        titleRes = MR.strings.pref_clarity_preset_cas,
        descriptionRes = MR.strings.pref_clarity_preset_cas_summary,
        source = CAS_SHARPEN_WGSL,
    ),
    MANGA_LINE_ENHANCE(
        file = "builtin:manga_line_enhance.wgsl",
        titleRes = MR.strings.pref_clarity_preset_line,
        descriptionRes = MR.strings.pref_clarity_preset_line_summary,
        source = MANGA_LINE_ENHANCE_WGSL,
    ),
    ANIME4K_FAST(
        file = "builtin:anime4k_fast.wgsl",
        titleRes = MR.strings.pref_clarity_preset_anime4k,
        descriptionRes = MR.strings.pref_clarity_preset_anime4k_summary,
        source = ANIME4K_FAST_WGSL,
    ),
    ;

    companion object {
        const val PREFIX = "builtin:"

        private val byFile = entries.associateBy { it.file }

        fun fromFile(file: String): WebGpuShaderPreset? = byFile[file]

        fun isBuiltin(file: String): Boolean = file.startsWith(PREFIX) && file in byFile

        fun sourceFor(file: String): String? = byFile[file]?.source

        fun activeIn(shaders: List<WebGpuShader>): WebGpuShaderPreset? {
            return shaders.firstNotNullOfOrNull { byFile[it.file] }
        }
    }
}

private const val CAS_SHARPEN_WGSL = """
//!DESC FidelityFX CAS Sharpen
//!HOOK MAIN
//!BIND HOOKED
//!HALO 1
//!COMPUTE 8 8
//!PARAM sharpness
//!DESC Sharpening strength
//!TYPE float
//!DEFAULT 0.6
//!MINIMUM 0.0
//!MAXIMUM 1.0
override sharpness: f32;

@group(0) @binding(0) var tex: texture_2d<f32>;
@group(0) @binding(1) var outputTexture: texture_storage_2d<rgba16float, write>;

fn load_clamped(p: vec2<i32>, max_p: vec2<i32>) -> vec4<f32> {
    return textureLoad(tex, clamp(p, vec2<i32>(0), max_p), 0);
}

fn luma(c: vec3<f32>) -> f32 {
    return dot(c, vec3<f32>(0.299, 0.587, 0.114));
}

@compute @workgroup_size(8, 8)
fn main(@builtin(global_invocation_id) id: vec3<u32>) {
    let dims = textureDimensions(outputTexture);
    if (any(id.xy >= dims)) {
        return;
    }
    let p = vec2<i32>(id.xy);
    let max_p = vec2<i32>(textureDimensions(tex)) - vec2<i32>(1);

    let e = load_clamped(p, max_p);
    let b = load_clamped(p + vec2<i32>(0, -1), max_p).rgb;
    let d = load_clamped(p + vec2<i32>(-1, 0), max_p).rgb;
    let f = load_clamped(p + vec2<i32>(1, 0), max_p).rgb;
    let h = load_clamped(p + vec2<i32>(0, 1), max_p).rgb;

    let lb = luma(b);
    let ld = luma(d);
    let le = luma(e.rgb);
    let lf = luma(f);
    let lh = luma(h);

    let min_l = min(min(min(lb, ld), min(lf, lh)), le);
    let max_l = max(max(max(lb, ld), max(lf, lh)), le);

    let amp = sqrt(clamp(min(min_l, 1.0 - max_l) / max(max_l, 1e-4), 0.0, 1.0));
    let peak = -1.0 / mix(8.0, 5.0, clamp(sharpness, 0.0, 1.0));
    let w = amp * peak;

    let sharpened = (e.rgb + (b + d + f + h) * w) / max(1.0 + 4.0 * w, 1e-4);
    let lo = min(min(min(b, d), min(f, h)), e.rgb);
    let hi = max(max(max(b, d), max(f, h)), e.rgb);
    let result = clamp(sharpened, lo, hi);

    textureStore(outputTexture, id.xy, vec4<f32>(result, e.a));
}
"""

private const val MANGA_LINE_ENHANCE_WGSL = """
//!DESC Manga Line & Text Enhance
//!HOOK MAIN
//!BIND HOOKED
//!HALO 1
//!COMPUTE 8 8
//!PARAM strength
//!DESC Edge sharpening strength
//!TYPE float
//!DEFAULT 0.7
//!MINIMUM 0.0
//!MAXIMUM 1.5
override strength: f32;

//!PARAM line_darkening
//!DESC Dark ink line enhancement
//!TYPE float
//!DEFAULT 0.15
//!MINIMUM 0.0
//!MAXIMUM 0.5
override line_darkening: f32;

//!PARAM denoise
//!DESC Flat-area JPEG artifact smoothing
//!TYPE float
//!DEFAULT 0.25
//!MINIMUM 0.0
//!MAXIMUM 1.0
override denoise: f32;

@group(0) @binding(0) var tex: texture_2d<f32>;
@group(0) @binding(1) var outputTexture: texture_storage_2d<rgba16float, write>;

fn load_clamped(p: vec2<i32>, max_p: vec2<i32>) -> vec4<f32> {
    return textureLoad(tex, clamp(p, vec2<i32>(0), max_p), 0);
}

fn luma(c: vec3<f32>) -> f32 {
    return dot(c, vec3<f32>(0.299, 0.587, 0.114));
}

@compute @workgroup_size(8, 8)
fn main(@builtin(global_invocation_id) id: vec3<u32>) {
    let dims = textureDimensions(outputTexture);
    if (any(id.xy >= dims)) {
        return;
    }
    let p = vec2<i32>(id.xy);
    let max_p = vec2<i32>(textureDimensions(tex)) - vec2<i32>(1);

    let c00 = load_clamped(p + vec2<i32>(-1, -1), max_p).rgb;
    let c10 = load_clamped(p + vec2<i32>(0, -1), max_p).rgb;
    let c20 = load_clamped(p + vec2<i32>(1, -1), max_p).rgb;
    let c01 = load_clamped(p + vec2<i32>(-1, 0), max_p).rgb;
    let c11 = load_clamped(p, max_p);
    let c21 = load_clamped(p + vec2<i32>(1, 0), max_p).rgb;
    let c02 = load_clamped(p + vec2<i32>(-1, 1), max_p).rgb;
    let c12 = load_clamped(p + vec2<i32>(0, 1), max_p).rgb;
    let c22 = load_clamped(p + vec2<i32>(1, 1), max_p).rgb;

    let center = c11.rgb;
    let lc = luma(center);

    // Gaussian blur for unsharp mask
    let blur = (
        c00 + c20 + c02 + c22 +
        (c10 + c01 + c21 + c12) * 2.0 +
        center * 4.0
    ) / 16.0;

    // Sobel gradient magnitude on luminance
    let gx = -luma(c00) + luma(c20) - 2.0 * luma(c01) + 2.0 * luma(c21) - luma(c02) + luma(c22);
    let gy = -luma(c00) - 2.0 * luma(c10) - luma(c20) + luma(c02) + 2.0 * luma(c12) + luma(c22);
    let edge = clamp(sqrt(gx * gx + gy * gy) * 0.5, 0.0, 1.0);

    // Light edge-preserving denoise in flat/noisy areas (preserves screentones and sharp ink)
    let flat_mask = 1.0 - smoothstep(0.04, 0.18, edge);
    let denoised = mix(center, blur, denoise * 0.55 * flat_mask);

    // Edge-weighted unsharp mask
    let detail = denoised - blur;
    let sharp_weight = strength * smoothstep(0.03, 0.25, edge);
    var out_rgb = denoised + detail * sharp_weight;

    // Gentle ink darkening on dark edges (makes faded manga lines & speech text pop)
    let dark_edge = max(0.0, luma(blur) - lc) * smoothstep(0.05, 0.3, edge);
    out_rgb = out_rgb - vec3<f32>(dark_edge * line_darkening * 2.0);

    let lo = min(min(min(c10, c01), min(c21, c12)), center) - vec3<f32>(line_darkening * 0.15);
    let hi = max(max(max(c10, c01), max(c21, c12)), center);
    let safe_lo = max(lo, vec3<f32>(0.0));
    let safe_hi = max(safe_lo, min(hi, vec3<f32>(1.0)));
    let final_rgb = clamp(out_rgb, safe_lo, safe_hi);

    textureStore(outputTexture, id.xy, vec4<f32>(final_rgb, c11.a));
}
"""

private const val ANIME4K_FAST_WGSL = """
//!DESC Anime4K Fast 2x - Upsample & Luma
//!HOOK MAIN
//!BIND HOOKED
//!SAVE A4K_UP
//!WIDTH HOOKED.w 2 *
//!HEIGHT HOOKED.h 2 *
//!WHEN OUTPUT.w HOOKED.w / 1.05 >
//!HALO 2
//!COMPUTE 8 8
@group(0) @binding(0) var tex: texture_2d<f32>;
@group(0) @binding(1) var linSampler: sampler;
@group(0) @binding(2) var outputTexture: texture_storage_2d<rgba16float, write>;

@compute @workgroup_size(8, 8)
fn main(@builtin(global_invocation_id) id: vec3<u32>) {
    let dims = textureDimensions(outputTexture);
    if (any(id.xy >= dims)) {
        return;
    }
    let uv = (vec2<f32>(id.xy) + 0.5) / vec2<f32>(dims);
    let c = textureSampleLevel(tex, linSampler, uv, 0.0);
    let l = dot(c.rgb, vec3<f32>(0.299, 0.587, 0.114));
    textureStore(outputTexture, id.xy, vec4<f32>(c.rgb, l));
}

//!DESC Anime4K Fast 2x - Thin Lines Push
//!HOOK MAIN
//!BIND A4K_UP
//!SAVE A4K_PUSH
//!WIDTH HOOKED.w 2 *
//!HEIGHT HOOKED.h 2 *
//!WHEN OUTPUT.w HOOKED.w / 1.05 >
//!HALO 2
//!COMPUTE 8 8
//!PARAM push_strength
//!DESC Line thinning strength
//!TYPE float
//!DEFAULT 0.45
//!MINIMUM 0.0
//!MAXIMUM 1.0
override push_strength: f32;

@group(0) @binding(0) var tex: texture_2d<f32>;
@group(0) @binding(1) var outputTexture: texture_storage_2d<rgba16float, write>;

fn load_c(p: vec2<i32>, max_p: vec2<i32>) -> vec4<f32> {
    return textureLoad(tex, clamp(p, vec2<i32>(0), max_p), 0);
}

fn min3(a: f32, b: f32, c: f32) -> f32 {
    return min(min(a, b), c);
}

fn max3(a: f32, b: f32, c: f32) -> f32 {
    return max(max(a, b), c);
}

@compute @workgroup_size(8, 8)
fn main(@builtin(global_invocation_id) id: vec3<u32>) {
    let dims = textureDimensions(outputTexture);
    if (any(id.xy >= dims)) {
        return;
    }
    let p = vec2<i32>(id.xy);
    let max_p = vec2<i32>(textureDimensions(tex)) - vec2<i32>(1);

    let tl = load_c(p + vec2<i32>(-1, -1), max_p);
    let tc = load_c(p + vec2<i32>(0, -1), max_p);
    let tr = load_c(p + vec2<i32>(1, -1), max_p);
    let ml = load_c(p + vec2<i32>(-1, 0), max_p);
    let mc = load_c(p, max_p);
    let mr = load_c(p + vec2<i32>(1, 0), max_p);
    let bl = load_c(p + vec2<i32>(-1, 1), max_p);
    let bc = load_c(p + vec2<i32>(0, 1), max_p);
    let br = load_c(p + vec2<i32>(1, 1), max_p);

    var cur = mc;
    let s = clamp(push_strength, 0.0, 1.0);

    // Classic Anime4K 4-direction dark-line push (sharpens fuzzy upscaled ink lines)
    var min_d = min3(tl.a, tc.a, tr.a);
    var max_l = max3(bl.a, bc.a, br.a);
    if (min_d > cur.a && min_d > max_l) {
        let avg = (tl.rgb + tc.rgb + tr.rgb) / 3.0;
        cur = vec4<f32>(mix(cur.rgb, avg, s * 0.5), cur.a);
    }
    min_d = min3(bl.a, bc.a, br.a);
    max_l = max3(tl.a, tc.a, tr.a);
    if (min_d > cur.a && min_d > max_l) {
        let avg = (bl.rgb + bc.rgb + br.rgb) / 3.0;
        cur = vec4<f32>(mix(cur.rgb, avg, s * 0.5), cur.a);
    }
    min_d = min3(tl.a, ml.a, bl.a);
    max_l = max3(tr.a, mr.a, br.a);
    if (min_d > cur.a && min_d > max_l) {
        let avg = (tl.rgb + ml.rgb + bl.rgb) / 3.0;
        cur = vec4<f32>(mix(cur.rgb, avg, s * 0.5), cur.a);
    }
    min_d = min3(tr.a, mr.a, br.a);
    max_l = max3(tl.a, ml.a, bl.a);
    if (min_d > cur.a && min_d > max_l) {
        let avg = (tr.rgb + mr.rgb + br.rgb) / 3.0;
        cur = vec4<f32>(mix(cur.rgb, avg, s * 0.5), cur.a);
    }

    // Push darkest neighbor inward where center sits on a blurred dark-line shoulder
    let darkest = min(min(min(tl.a, tc.a), min(tr.a, ml.a)), min(min(mr.a, bl.a), min(bc.a, br.a)));
    let brightest = max(max(max(tl.a, tc.a), max(tr.a, ml.a)), max(max(mr.a, bl.a), max(bc.a, br.a)));
    if (brightest - darkest > 0.08 && mc.a < (darkest + brightest) * 0.5) {
        var dark_rgb = mc.rgb;
        var best_l = mc.a;
        if (tc.a < best_l) { best_l = tc.a; dark_rgb = tc.rgb; }
        if (bc.a < best_l) { best_l = bc.a; dark_rgb = bc.rgb; }
        if (ml.a < best_l) { best_l = ml.a; dark_rgb = ml.rgb; }
        if (mr.a < best_l) { best_l = mr.a; dark_rgb = mr.rgb; }
        cur = vec4<f32>(mix(cur.rgb, dark_rgb, s * 0.45), cur.a);
    }

    textureStore(outputTexture, id.xy, vec4<f32>(cur.rgb, 1.0));
}

//!DESC Anime4K Fast 2x - CAS Finish
//!HOOK MAIN
//!BIND A4K_PUSH
//!WIDTH HOOKED.w 2 *
//!HEIGHT HOOKED.h 2 *
//!WHEN OUTPUT.w HOOKED.w / 1.05 >
//!HALO 2
//!COMPUTE 8 8
//!PARAM sharpen
//!DESC Final sharpening strength
//!TYPE float
//!DEFAULT 0.5
//!MINIMUM 0.0
//!MAXIMUM 1.0
override sharpen: f32;

@group(0) @binding(0) var tex: texture_2d<f32>;
@group(0) @binding(1) var outputTexture: texture_storage_2d<rgba16float, write>;

fn load_c(p: vec2<i32>, max_p: vec2<i32>) -> vec3<f32> {
    return textureLoad(tex, clamp(p, vec2<i32>(0), max_p), 0).rgb;
}

fn luma(c: vec3<f32>) -> f32 {
    return dot(c, vec3<f32>(0.299, 0.587, 0.114));
}

@compute @workgroup_size(8, 8)
fn main(@builtin(global_invocation_id) id: vec3<u32>) {
    let dims = textureDimensions(outputTexture);
    if (any(id.xy >= dims)) {
        return;
    }
    let p = vec2<i32>(id.xy);
    let max_p = vec2<i32>(textureDimensions(tex)) - vec2<i32>(1);

    let e = load_c(p, max_p);
    let b = load_c(p + vec2<i32>(0, -1), max_p);
    let d = load_c(p + vec2<i32>(-1, 0), max_p);
    let f = load_c(p + vec2<i32>(1, 0), max_p);
    let h = load_c(p + vec2<i32>(0, 1), max_p);

    let lb = luma(b);
    let ld = luma(d);
    let le = luma(e);
    let lf = luma(f);
    let lh = luma(h);

    let min_l = min(min(min(lb, ld), min(lf, lh)), le);
    let max_l = max(max(max(lb, ld), max(lf, lh)), le);
    let amp = sqrt(clamp(min(min_l, 1.0 - max_l) / max(max_l, 1e-4), 0.0, 1.0));
    let peak = -1.0 / mix(8.0, 5.0, clamp(sharpen, 0.0, 1.0));
    let w = amp * peak;

    let sharpened = (e + (b + d + f + h) * w) / max(1.0 + 4.0 * w, 1e-4);
    let lo = min(min(min(b, d), min(f, h)), e);
    let hi = max(max(max(b, d), max(f, h)), e);
    textureStore(outputTexture, id.xy, vec4<f32>(clamp(sharpened, lo, hi), 1.0));
}
"""
