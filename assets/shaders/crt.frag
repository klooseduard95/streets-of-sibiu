#ifdef GL_ES
#ifdef GL_FRAGMENT_PRECISION_HIGH
precision highp float;
#else
precision mediump float;
#endif
#endif

uniform sampler2D u_texture;
uniform vec2 u_origin;
uniform vec2 u_resolution;
uniform float u_time;

const float brightness = 1.02;
const float contrast = 1.08;
const float saturation = 1.1;
const float gamma = 1.05;
const float curvature = 0.0;
const float corner_soften = 0.06;
const float vignette = 0.38;
const float scanline_strength = 0.95;
const float scanline_density = 1.15;
const float interlace_strength = 0.2;
const float mask_strength = 0.22;
const float mask_scale = 1.0;
const float chroma_offset_px = 1.6;
const float luma_smear_px = 2.2;
const float jitter_px = 1.8;
const float wobble_px = 1.5;
const float tape_noise = 0.22;
const float tape_lines = 0.35;
const float roll_speed = 0.1;
const float roll_strength = 0.15;
const float glow_strength = 0.25;
const float glow_threshold = 0.65;

float hash11(float n) {
	return fract(sin(n) * 43758.5453123);
}

float hash12(vec2 p) {
	return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

vec2 crt_curve(vec2 uv, float k) {
	vec2 cc = uv * 2.0 - 1.0;
	vec2 d = cc * cc;
	cc *= 1.0 + k * vec2(d.y, d.x);
	return cc * 0.5 + 0.5;
}

float inside01(vec2 uv) {
	return step(0.0, uv.x) * step(uv.x, 1.0) * step(0.0, uv.y) * step(uv.y, 1.0);
}

vec3 apply_color_controls(vec3 c) {
	c *= brightness;
	c = mix(vec3(0.5), c, contrast);
	float l = dot(c, vec3(0.2126, 0.7152, 0.0722));
	c = mix(vec3(l), c, saturation);
	c = pow(max(c, vec3(0.0)), vec3(1.0 / max(gamma, 0.0001)));
	return c;
}

vec3 triad_mask(vec2 frag_xy) {
	float x = floor(frag_xy.x / max(mask_scale, 0.0001));
	float m = mod(x, 3.0);
	if (m < 1.0) return vec3(1.10, 0.85, 0.85);
	if (m < 2.0) return vec3(0.85, 1.10, 0.85);
	return vec3(0.85, 0.85, 1.10);
}

vec3 sample_screen(vec2 uv) {
	return texture2D(u_texture, vec2(uv.x, 1.0 - uv.y)).rgb;
}

void main() {
	vec2 res = u_resolution;
	vec2 px = 1.0 / res;
	float t = u_time;
	vec2 frag = vec2(gl_FragCoord.x - u_origin.x, res.y - (gl_FragCoord.y - u_origin.y));

	vec2 uv = frag * px;

	float y_line = floor(uv.y * res.y);
	float jitter = (hash11(y_line + floor(t * 15.0) * 37.0) - 0.5) * 2.0;
	uv.x += jitter * (jitter_px * px.x);

	uv.x += sin(uv.y * 8.0 + t * 1.2) * (wobble_px * px.x);

	vec2 cuv = crt_curve(uv, curvature);
	float in_bounds = inside01(cuv);

	vec2 d = abs(cuv - 0.5) * 2.0;
	float edge = max(d.x, d.y);
	float corner_mask = 1.0 - smoothstep(1.0 - corner_soften, 1.0, edge);

	vec2 chroma = vec2(chroma_offset_px * px.x, 0.0);
	float r = sample_screen(cuv + chroma).r;
	float g = sample_screen(cuv).g;
	float b = sample_screen(cuv - chroma).b;
	vec3 col = vec3(r, g, b);

	float smear = luma_smear_px * px.x;
	vec3 s1 = sample_screen(cuv + vec2(smear, 0.0));
	vec3 s2 = sample_screen(cuv - vec2(smear, 0.0));
	col = mix(col, (col + s1 + s2) / 3.0, 0.35);

	float scan = sin((cuv.y * res.y) * 3.14159 * scanline_density);
	float scan_mul = 1.0 - scanline_strength * (0.5 - 0.5 * scan);
	col *= scan_mul;

	float field = mod(floor(frag.y) + floor(t * 60.0), 2.0);
	col *= 1.0 - interlace_strength * field * 0.10;

	float roll_y = fract(t * max(roll_speed, 0.0001));
	float dist = abs(cuv.y - roll_y);
	float bar = smoothstep(0.20, 0.0, dist);
	col += bar * roll_strength * vec3(0.12, 0.12, 0.12);

	float line_n = hash11(y_line * 0.7 + floor(t * 12.0) * 11.0);
	float line = smoothstep(0.985, 1.0, line_n) * tape_lines;
	col += line * vec3(0.18, 0.18, 0.18);

	float n = hash12(frag + vec2(t * 120.0, t * 90.0));
	float grain = (n - 0.5) * 2.0;
	col += grain * (tape_noise * 0.06);

	float speck = smoothstep(0.995, 1.0, hash12(frag * 0.73 + t * 40.0));
	col += speck * (tape_noise * 0.25);

	vec3 c0 = col;
	vec3 cx1 = sample_screen(cuv + vec2(px.x, 0.0));
	vec3 cx2 = sample_screen(cuv - vec2(px.x, 0.0));
	vec3 cy1 = sample_screen(cuv + vec2(0.0, px.y));
	vec3 cy2 = sample_screen(cuv - vec2(0.0, px.y));
	vec3 blur = (c0 + cx1 + cx2 + cy1 + cy2) / 5.0;
	float br = dot(blur, vec3(0.2126, 0.7152, 0.0722));
	vec3 glow = max(blur - vec3(glow_threshold), vec3(0.0));
	col += glow * glow_strength * (0.5 + 0.5 * br);

	vec2 v = cuv - 0.5;
	float vig = smoothstep(0.9, 0.2, dot(v, v) * 2.2);
	col *= mix(1.0 - vignette, 1.0, vig);

	vec3 mask = triad_mask(frag);
	col *= mix(vec3(1.0), mask, mask_strength);

	col = apply_color_controls(col);

	col *= in_bounds * corner_mask;

	gl_FragColor = vec4(col, 1.0);
}
