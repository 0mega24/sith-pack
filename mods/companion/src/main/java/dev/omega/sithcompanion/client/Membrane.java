package dev.omega.sithcompanion.client;

import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * One folded skin (a gyroid) that flows through an egg-shaped space. It is a surface of numbers: sin x cos y + sin y cos z + sin z cos x = 0.
 * Each cell of a grid that the surface crosses gives one point, four such cells give one face. No game classes in here: it runs beside the game.
 */
final class Membrane {
    private static final float THICK = .17F;
    /** Six numbers for each corner: place and color. Four corners are one face. */
    float[] out = new float[6 * 4 * 3000];
    int used;
    private final float r, h, folds, step;
    private final float[] one, two, hot;

    /** r: half its width, h: half its height, folds: how tight. one and two: the colors of its sides, hot: the color of its edge. */
    Membrane(float r, float h, float folds, float[] one, float[] two, float[] hot) {
        this.r = r;
        this.h = h;
        this.folds = folds;
        this.one = one;
        this.two = two;
        this.hot = hot;
        step = .42F / folds;
    }

    private float egg(float x, float y, float z) {
        return (x * x + z * z) / (r * r) + y * y / (h * h);
    }

    /** t: seconds of motion. eye: where you look from, in the space of the skin. */
    Membrane build(float t, Vector3f eye) {
        used = 0;
        int nx = 2 * Mth.ceil((r + step) / step), ny = 2 * Mth.ceil((h + step) / step), w = nx + 1;
        float pa = .5F * Mth.sin(t * .31F), pb = -t * .28F, pc = .5F * Mth.cos(t * .27F);
        float[] sa = new float[w], ca = new float[w], sb = new float[ny + 1], cb = new float[ny + 1], sc = new float[w], cc = new float[w];
        for (int i = 0; i <= nx; i++) {
            float x = (i - nx / 2) * step * folds;
            sa[i] = (float) Math.sin(x + pa);
            ca[i] = (float) Math.cos(x + pa);
            sc[i] = (float) Math.sin(x + pc);
            cc[i] = (float) Math.cos(x + pc);
        }
        for (int j = 0; j <= ny; j++) {
            float y = (j - ny / 2) * step * folds;
            sb[j] = (float) Math.sin(y + pb);
            cb[j] = (float) Math.cos(y + pb);
        }
        float[] f = new float[w * w * (ny + 1)];
        for (int j = 0, q = 0; j <= ny; j++) for (int k = 0; k <= nx; k++) for (int i = 0; i <= nx; i++) f[q++] = sa[i] * cb[j] + sb[j] * cc[k] + sc[k] * ca[i];
        int[] point = new int[f.length], near = {0, 1, w, w + 1, w * w, w * w + 1, w * w + w, w * w + w + 1};
        Arrays.fill(point, -1);
        float[] p = new float[3 * 4096];
        boolean[] outside = new boolean[4096];
        int n = 0;
        for (int j = 0; j < ny; j++)
            for (int k = 0; k < nx; k++)
                for (int i = 0; i < nx; i++) {
                    int q = (j * w + k) * w + i, below = 0;
                    if (egg((i + .5F - nx / 2F) * step, (j + .5F - ny / 2F) * step, (k + .5F - nx / 2F) * step) > 1.7F) continue;
                    for (int c = 0; c < 8; c++) if (f[q + near[c]] < 0) below |= 1 << c;
                    if (below == 0 || below == 255 || n == outside.length) continue;
                    float x = 0, y = 0, z = 0;
                    int hits = 0;
                    for (int c = 0; c < 8; c++)
                        for (int b = 1; b < 8; b <<= 1) {
                            if ((c & b) != 0 || (below >> c & 1) == (below >> (c | b) & 1)) continue;
                            float a = f[q + near[c]] / (f[q + near[c]] - f[q + near[c | b]]);
                            x += (c & 1) + (b == 1 ? a : 0);
                            z += (c >> 1 & 1) + (b == 2 ? a : 0);
                            y += (c >> 2) + (b == 4 ? a : 0);
                            hits++;
                        }
                    x = (i + x / hits - nx / 2F) * step;
                    y = (j + y / hits - ny / 2F) * step;
                    z = (k + z / hits - nx / 2F) * step;
                    float e = egg(x, y, z);
                    if (outside[n] = e > 1) { // the skin ends on the egg, not in steps of the grid
                        e = Mth.sqrt(e);
                        x /= e;
                        y /= e;
                        z /= e;
                    }
                    p[n * 3] = x;
                    p[n * 3 + 1] = y;
                    p[n * 3 + 2] = z;
                    point[q] = n++;
                }
        float[] up = new float[n * 3], light = new float[n * 6];
        for (int i = 0; i < n; i++) shade(p, up, light, i, pa, pb, pc, t, eye);
        int[] ways = {1, w, w * w};
        for (int j = 1; j < ny; j++)
            for (int k = 1; k < nx; k++)
                for (int i = 1; i < nx; i++) {
                    int q = (j * w + k) * w + i;
                    for (int d = 0; d < 3; d++) {
                        if (f[q] < 0 == f[q + ways[d]] < 0) continue;
                        int u = ways[(d + 1) % 3], v = ways[(d + 2) % 3];
                        int[] c = {point[q], point[q - u], point[q - u - v], point[q - v]};
                        if (c[0] < 0 || c[1] < 0 || c[2] < 0 || c[3] < 0 || outside[c[0]] && outside[c[1]] && outside[c[2]] && outside[c[3]]) continue;
                        for (int s = 0; s < 2; s++) for (int a : c) put(p, up, light, a, s);
                        for (int a = 0; a < 4; a++) { // the cut edge joins both sides
                            int g = c[a], o = c[(a + 1) % 4];
                            if (!outside[g] || !outside[o]) continue;
                            put(p, up, null, g, 0);
                            put(p, up, null, o, 0);
                            put(p, up, null, o, 1);
                            put(p, up, null, g, 1);
                        }
                    }
                }
        return this;
    }

    /** Puts a point exactly on the skin and gives it a normal and the light of both sides: dark and wet, bright where you look along it. */
    private void shade(float[] p, float[] up, float[] light, int i, float pa, float pb, float pc, float t, Vector3f eye) {
        float x = p[i * 3], y = p[i * 3 + 1], z = p[i * 3 + 2], gx = 0, gy = 0, gz = 0;
        for (int turn = 0; turn < 2; turn++) {
            float sa = Mth.sin(x * folds + pa), ca = Mth.cos(x * folds + pa), sb = Mth.sin(y * folds + pb), cb = Mth.cos(y * folds + pb), sc = Mth.sin(z * folds + pc), cc = Mth.cos(z * folds + pc);
            gx = ca * cb - sc * sa;
            gy = cb * cc - sa * sb;
            gz = cc * ca - sb * sc;
            float l = Math.max(.2F, gx * gx + gy * gy + gz * gz);
            if (turn == 0) {
                float off = (sa * cb + sb * cc + sc * ca) / (l * folds);
                x -= gx * off;
                y -= gy * off;
                z -= gz * off;
            }
        }
        float l = 1 / Mth.sqrt(gx * gx + gy * gy + gz * gz + 1e-6F);
        up[i * 3] = gx *= l;
        up[i * 3 + 1] = gy *= l;
        up[i * 3 + 2] = gz *= l;
        p[i * 3] = x;
        p[i * 3 + 1] = y;
        p[i * 3 + 2] = z;
        float ex = eye.x - x, ey = eye.y - y, ez = eye.z - z, el = 1 / Mth.sqrt(ex * ex + ey * ey + ez * ez + 1e-6F), see = (gx * ex + gy * ey + gz * ez) * el;
        float rim = 1 - Math.abs(see), end = Mth.clamp((egg(x, y, z) - .84F) / .16F, 0, 1), wave = Mth.frac(y * .11F - t * .13F + .05F * x) - .5F;
        rim *= rim;
        wave = .5F * (float) Math.exp(-wave * wave / .0081F);
        for (int s = 0; s < 2; s++) {
            float side = s == 0 ? 1 : -1, hx = ex * el - .45F, hy = ey * el + .8F, hz = ez * el - .5F, sun = side * (gx * hx + gy * hy + gz * hz) / Mth.sqrt(hx * hx + hy * hy + hz * hz), lit = Math.max(0, side * (gx * -.43F + gy * .76F + gz * -.48F));
            float k = .09F + .13F * lit + .55F * rim + wave + .5F * end * end * end, white = sun <= 0 ? 0 : (float) Math.pow(sun, 48) * .45F;
            float[] c = s == 0 ? one : two;
            for (int a = 0; a < 3; a++) light[i * 6 + s * 3 + a] = Math.min(255, (c[a] + (hot[a] - c[a]) * end * end * .7F) * k + 255 * white);
        }
    }

    private void put(float[] p, float[] up, float[] light, int i, int side) {
        if (used + 6 > out.length) out = Arrays.copyOf(out, out.length * 2);
        float end = Mth.clamp((egg(p[i * 3], p[i * 3 + 1], p[i * 3 + 2]) - .62F) / .38F, 0, 1), off = (side == 0 ? THICK : -THICK) * (1 - .84F * end * end); // thin as a blade where it ends
        for (int a = 0; a < 3; a++) {
            out[used + a] = p[i * 3 + a] + up[i * 3 + a] * off;
            out[used + 3 + a] = light == null ? hot[a] * .8F : light[i * 6 + side * 3 + a];
        }
        used += 6;
    }
}
