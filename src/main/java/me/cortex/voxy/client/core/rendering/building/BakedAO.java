package me.cortex.voxy.client.core.rendering.building;

/**
 * Vanilla style (smooth lighting) ambient occlusion baked into LOD quads.
 *
 * Each face corner gets an occlusion level 0-3 (shade 1.0, 0.8, 0.6, 0.4) from the two side cells and the corner cell
 * in front of the face, exactly like vanilla. A face can have 112 different corner patterns but quads only have 5 spare
 * bits, so the 32 most common patterns (picked from simulated terrain, symmetric under rotation/mirroring) are stored
 * exactly and any other pattern uses its closest table entry. Faces only merge with faces of the same pattern, and the
 * shader applies the pattern per cell, so merged quads stay correct.
 */
public final class BakedAO {
    private BakedAO() {}

    //Corner levels packed as c00 | c10<<2 | c01<<4 | c11<<6, corners in the face's (u, v) plane
    public static final int[] PATTERNS = {
            0, 160, 136, 34, 10, 228, 216, 177, 141, 114, 78, 39, 27, 64, 16, 4,
            1, 144, 96, 132, 72, 33, 9, 18, 6, 212, 113, 77, 23, 17, 68, 5
    };

    //Neighbour bits (in the layer in front of the face): 0 -u, 1 +u, 2 -v, 3 +v, 4 -u-v, 5 +u-v, 6 -u+v, 7 +u+v
    private static final byte[] NEIGHBOURS_TO_PATTERN = new byte[256];
    static {
        for (int bits = 0; bits < 256; bits++) {
            int nu = bits&1, pu = (bits>>1)&1, nv = (bits>>2)&1, pv = (bits>>3)&1;
            int[] levels = {
                    cornerLevel(nu, nv, (bits>>4)&1),
                    cornerLevel(pu, nv, (bits>>5)&1),
                    cornerLevel(nu, pv, (bits>>6)&1),
                    cornerLevel(pu, pv, (bits>>7)&1)
            };
            int best = 0;
            int bestError = Integer.MAX_VALUE;
            for (int i = 0; i < PATTERNS.length; i++) {
                int error = 0;
                for (int c = 0; c < 4; c++) {
                    int d = levels[c] - ((PATTERNS[i]>>(c*2))&3);
                    error += d*d;
                }
                if (error < bestError) {
                    bestError = error;
                    best = i;
                }
            }
            NEIGHBOURS_TO_PATTERN[bits] = (byte) best;
        }
    }

    private static int cornerLevel(int side1, int side2, int corner) {
        return (side1 != 0 && side2 != 0) ? 3 : side1 + side2 + corner;
    }

    public static int patternFor(int neighbourBits) {
        return NEIGHBOURS_TO_PATTERN[neighbourBits];
    }

    //Pattern id is stored in the free quad bits 42-45 (low 4 bits) and 63 (high bit)
    public static long toQuadBits(int pattern) {
        return (((long) pattern & 0xF) << 42) | (((long) pattern >> 4) << 63);
    }

    public static String shaderTable() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < PATTERNS.length; i++) {
            if (i != 0) sb.append(", ");
            sb.append(PATTERNS[i]).append('u');
        }
        return sb.toString();
    }
}
