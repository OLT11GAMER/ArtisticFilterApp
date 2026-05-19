package com.group12.artisticfilters;

import java.awt.image.BufferedImage;
import java.util.Arrays;

public class ImageProcessor {

    // ─────────────── Helpers ───────────────
    private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }
    private static int rgb(int r, int g, int b) { return (255 << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b); }
    private static int grayValue(int argb) {
        int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
        return clamp((int) Math.round(0.299 * r + 0.587 * g + 0.114 * b));
    }

    public static BufferedImage copy(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) out.setRGB(x, y, src.getRGB(x, y));
        return out;
    }

    // ─────────────── Basic ───────────────
    public static BufferedImage grayscale(BufferedImage src) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) { int g = grayValue(src.getRGB(x, y)); out.setRGB(x, y, rgb(g, g, g)); }
        return out;
    }

    public static BufferedImage brightness(BufferedImage src, int delta) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                out.setRGB(x, y, rgb(((p >> 16) & 255) + delta, ((p >> 8) & 255) + delta, (p & 255) + delta));
            }
        return out;
    }

    public static BufferedImage contrast(BufferedImage src, double factor) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y); int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                out.setRGB(x, y, rgb((int)((r - 128) * factor + 128), (int)((g - 128) * factor + 128), (int)((b - 128) * factor + 128)));
            }
        return out;
    }

    // ─────────────── Gaussian Blur ───────────────
    /** Legacy 3x3 gaussian (default, backwards compatible). */
    public static BufferedImage gaussianBlur(BufferedImage src) {
        return gaussianBlur(src, 1, 1.0);
    }

    /**
     * Parameterised Gaussian blur.
     * @param radius  half-width of the kernel (1 = 3x3, 2 = 5x5, 3 = 7x7 …)
     * @param sigma   standard deviation; controls how "spread" the bell curve is
     */
    public static BufferedImage gaussianBlur(BufferedImage src, int radius, double sigma) {
        if (radius < 1) radius = 1;
        if (sigma <= 0) sigma = 0.5;
        int size = 2 * radius + 1;
        double[][] k = buildGaussianKernel(size, sigma);
        double div = 0;
        for (double[] row : k) for (double v : row) div += v;
        return convolve(src, k, div, 0);
    }

    private static double[][] buildGaussianKernel(int size, double sigma) {
        int rad = size / 2;
        double[][] k = new double[size][size];
        double s2 = 2 * sigma * sigma;
        for (int y = -rad; y <= rad; y++)
            for (int x = -rad; x <= rad; x++)
                k[y + rad][x + rad] = Math.exp(-(x * x + y * y) / s2);
        return k;
    }

    // ─────────────── Median Filter ───────────────
    /** Legacy median 3x3. */
    public static BufferedImage medianFilter(BufferedImage src, int size) {
        if (size % 2 == 0) size++;          // force odd
        if (size < 3) size = 3;
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int rad = size / 2;
        int[] rs = new int[size * size], gs = new int[size * size], bs = new int[size * size];
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int n = 0;
                for (int ky = -rad; ky <= rad; ky++)
                    for (int kx = -rad; kx <= rad; kx++) {
                        int xx = Math.max(0, Math.min(src.getWidth() - 1, x + kx));
                        int yy = Math.max(0, Math.min(src.getHeight() - 1, y + ky));
                        int p = src.getRGB(xx, yy);
                        rs[n] = (p >> 16) & 255; gs[n] = (p >> 8) & 255; bs[n] = p & 255; n++;
                    }
                Arrays.sort(rs, 0, n); Arrays.sort(gs, 0, n); Arrays.sort(bs, 0, n);
                out.setRGB(x, y, rgb(rs[n / 2], gs[n / 2], bs[n / 2]));
            }
        return out;
    }

    // ─────────────── Sharpening ───────────────
    public static BufferedImage sharpen(BufferedImage src) {
        double[][] k = {{0, -1, 0}, {-1, 5, -1}, {0, -1, 0}};
        return convolve(src, k, 1.0, 0);
    }

    /**
     * Unsharp mask: amplifies fine detail.
     * @param strength  how strongly edges are boosted (0.5–3.0 is typical)
     * @param radius    blur radius used to compute the mask
     * @param sigma     blur sigma used to compute the mask
     */
    public static BufferedImage unsharpMask(BufferedImage src, double strength, int radius, double sigma) {
        BufferedImage blurred = gaussianBlur(src, radius, sigma);
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int sp = src.getRGB(x, y), bp = blurred.getRGB(x, y);
                int sr = (sp >> 16) & 255, sg = (sp >> 8) & 255, sb = sp & 255;
                int br = (bp >> 16) & 255, bg = (bp >> 8) & 255, bb = bp & 255;
                out.setRGB(x, y, rgb(
                    (int)(sr + strength * (sr - br)),
                    (int)(sg + strength * (sg - bg)),
                    (int)(sb + strength * (sb - bb))
                ));
            }
        return out;
    }

    // ─────────────── Sobel / Edges ───────────────
    public static BufferedImage sobelEdges(BufferedImage src) {
        return sobelEdges(src, 80);
    }

    /**
     * Sobel edge detection with tunable threshold.
     * @param threshold  pixels with gradient magnitude above this value are highlighted (0-255)
     */
    public static BufferedImage sobelEdges(BufferedImage src, int threshold) {
        BufferedImage gray = grayscale(src);
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int[][] gx = {{-1,0,1},{-2,0,2},{-1,0,1}}, gy = {{-1,-2,-1},{0,0,0},{1,2,1}};
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int sx = 0, sy = 0;
                for (int ky = -1; ky <= 1; ky++)
                    for (int kx = -1; kx <= 1; kx++) {
                        int xx = Math.max(0, Math.min(src.getWidth()-1, x+kx));
                        int yy = Math.max(0, Math.min(src.getHeight()-1, y+ky));
                        int v = grayValue(gray.getRGB(xx, yy));
                        sx += gx[ky+1][kx+1]*v; sy += gy[ky+1][kx+1]*v;
                    }
                int mag = clamp((int) Math.sqrt(sx*sx + sy*sy));
                int val = mag >= threshold ? mag : 0;
                out.setRGB(x, y, rgb(val, val, val));
            }
        return out;
    }

    // ─────────────── Histogram ───────────────
    public static int[] histogram(BufferedImage src) {
        int[] h = new int[256]; BufferedImage g = grayscale(src);
        for (int y = 0; y < g.getHeight(); y++) for (int x = 0; x < g.getWidth(); x++) h[grayValue(g.getRGB(x,y))]++;
        return h;
    }

    public static BufferedImage histogramEqualization(BufferedImage src) {
        BufferedImage gray = grayscale(src); int w = gray.getWidth(), h = gray.getHeight();
        int[] hist = histogram(gray); int[] cdf = new int[256]; cdf[0] = hist[0];
        for (int i = 1; i < 256; i++) cdf[i] = cdf[i-1] + hist[i];
        int cdfMin = 0; for (int v : cdf) { if (v > 0) { cdfMin = v; break; } }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int g = grayValue(gray.getRGB(x, y));
                int eq = clamp((int) Math.round((cdf[g] - cdfMin) * 255.0 / (w * h - cdfMin)));
                out.setRGB(x, y, rgb(eq, eq, eq));
            }
        return out;
    }

    // ─────────────── Crop ───────────────
    /** Center crop keeping the middle 75% (legacy). */
    public static BufferedImage cropCenter(BufferedImage src) {
        return cropCenter(src, 75);
    }

    /**
     * Center crop.
     * @param keepPercent  percentage of each dimension to keep (1-99)
     */
    public static BufferedImage cropCenter(BufferedImage src, int keepPercent) {
        keepPercent = Math.max(1, Math.min(99, keepPercent));
        int w = src.getWidth(), h = src.getHeight();
        int nw = (int)(w * keepPercent / 100.0);
        int nh = (int)(h * keepPercent / 100.0);
        int sx = (w - nw) / 2, sy = (h - nh) / 2;
        BufferedImage out = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < nh; y++) for (int x = 0; x < nw; x++) out.setRGB(x, y, src.getRGB(sx+x, sy+y));
        return out;
    }

    /**
     * Crop to a square using the shortest side, centred.
     */
    public static BufferedImage cropSquare(BufferedImage src) {
        int side = Math.min(src.getWidth(), src.getHeight());
        int sx = (src.getWidth() - side) / 2, sy = (src.getHeight() - side) / 2;
        BufferedImage out = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < side; y++) for (int x = 0; x < side; x++) out.setRGB(x, y, src.getRGB(sx+x, sy+y));
        return out;
    }

    /**
     * Crop to fixed pixel dimensions, centred.
     * @param cropW  target width in pixels
     * @param cropH  target height in pixels
     */
    public static BufferedImage cropToSize(BufferedImage src, int cropW, int cropH) {
        cropW = Math.min(cropW, src.getWidth());
        cropH = Math.min(cropH, src.getHeight());
        int sx = (src.getWidth() - cropW) / 2, sy = (src.getHeight() - cropH) / 2;
        BufferedImage out = new BufferedImage(cropW, cropH, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < cropH; y++) for (int x = 0; x < cropW; x++) out.setRGB(x, y, src.getRGB(sx+x, sy+y));
        return out;
    }

    /**
     * Crop using explicit coordinates and dimensions.
     * @param x top-left X coordinate
     * @param y top-left Y coordinate
     * @param w width
     * @param h height
     */
    public static BufferedImage cropCoordinates(BufferedImage src, int x, int y, int w, int h) {
        x = Math.max(0, Math.min(x, src.getWidth() - 1));
        y = Math.max(0, Math.min(y, src.getHeight() - 1));
        w = Math.max(1, Math.min(w, src.getWidth() - x));
        h = Math.max(1, Math.min(h, src.getHeight() - y));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int cy = 0; cy < h; cy++) {
            for (int cx = 0; cx < w; cx++) {
                out.setRGB(cx, cy, src.getRGB(x + cx, y + cy));
            }
        }
        return out;
    }

    // ─────────────── Rotate ───────────────
    public static BufferedImage rotate90(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(h, w, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) out.setRGB(h-1-y, x, src.getRGB(x, y));
        return out;
    }

    public static BufferedImage rotate180(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) out.setRGB(w-1-x, h-1-y, src.getRGB(x, y));
        return out;
    }

    public static BufferedImage flipHorizontal(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) out.setRGB(w-1-x, y, src.getRGB(x, y));
        return out;
    }

    // ─────────────── Artistic ───────────────
    public static BufferedImage cartoon(BufferedImage src) {
        BufferedImage smooth = medianFilter(gaussianBlur(src), 3);
        BufferedImage quant = colorQuantize(smooth, 48);
        BufferedImage edge = sobelEdges(src);
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int e = grayValue(edge.getRGB(x, y));
                out.setRGB(x, y, e > 80 ? rgb(0, 0, 0) : quant.getRGB(x, y));
            }
        return out;
    }

    public static BufferedImage sketch(BufferedImage src) {
        BufferedImage gray = grayscale(src);
        BufferedImage inv = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) { int g = grayValue(gray.getRGB(x,y)); inv.setRGB(x,y,rgb(255-g,255-g,255-g)); }
        BufferedImage blur = gaussianBlur(gaussianBlur(inv));
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int base = grayValue(gray.getRGB(x,y)); int blend = grayValue(blur.getRGB(x,y));
                int res = clamp(blend == 255 ? 255 : (base * 255) / (255 - blend));
                out.setRGB(x, y, rgb(res, res, res));
            }
        return out;
    }

    public static BufferedImage stylization(BufferedImage src) {
        BufferedImage sm = gaussianBlur(gaussianBlur(src)); BufferedImage eq = contrast(sm, 1.25);
        BufferedImage edges = sobelEdges(src);
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int p = eq.getRGB(x,y), e = grayValue(edges.getRGB(x,y));
                int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                if (e > 110) { r = (int)(r*0.55); g = (int)(g*0.55); b = (int)(b*0.55); }
                out.setRGB(x, y, rgb(r, g, b));
            }
        return out;
    }

    // ─────────────── Internals ───────────────
    private static BufferedImage convolve(BufferedImage src, double[][] k, double div, double bias) {
        int rad = k.length / 2;
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                double r = 0, g = 0, b = 0;
                for (int ky = -rad; ky <= rad; ky++)
                    for (int kx = -rad; kx <= rad; kx++) {
                        int xx = Math.max(0, Math.min(src.getWidth()-1, x+kx));
                        int yy = Math.max(0, Math.min(src.getHeight()-1, y+ky));
                        int p = src.getRGB(xx, yy); double kv = k[ky+rad][kx+rad];
                        r += ((p >> 16) & 255) * kv; g += ((p >> 8) & 255) * kv; b += (p & 255) * kv;
                    }
                out.setRGB(x, y, rgb((int)(r/div+bias), (int)(g/div+bias), (int)(b/div+bias)));
            }
        return out;
    }

    private static BufferedImage colorQuantize(BufferedImage src, int step) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++)
            for (int x = 0; x < src.getWidth(); x++) {
                int p = src.getRGB(x, y);
                int r = ((p >> 16) & 255)/step*step, g = ((p >> 8) & 255)/step*step, b = (p & 255)/step*step;
                out.setRGB(x, y, rgb(r, g, b));
            }
        return out;
    }
}
