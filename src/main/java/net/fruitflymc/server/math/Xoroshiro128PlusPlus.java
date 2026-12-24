package net.fruitflymc.server.math;

/**
 * 128-bit Xoroshiro128++ PRNG and Stafford 13 bit mixer,
 *.
 */
public final class Xoroshiro128PlusPlus {

    private long seed0;
    private long seed1;

    public Xoroshiro128PlusPlus(long seed0, long seed1) {
        this.seed0 = seed0;
        this.seed1 = seed1;
    }

    public static @org.jetbrains.annotations.NotNull Xoroshiro128PlusPlus fromWorldSeed(long worldSeed) {
        long s0 = mixStafford13(worldSeed);
        long s1 = mixStafford13(worldSeed ^ 0x6A09E667F3BCC909L);
        return new Xoroshiro128PlusPlus(s0, s1);
    }

    public long nextLong() {
        long s0 = this.seed0;
        long s1 = this.seed1;
        long result = Long.rotateLeft(s0 + s1, 17) + s0;
        s1 ^= s0;
        this.seed0 = Long.rotateLeft(s0, 49) ^ s1 ^ (s1 << 21);
        this.seed1 = Long.rotateLeft(s1, 28);
        return result;
    }

    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive: " + bound);
        }
        return (int) (Integer.toUnsignedLong((int) (nextLong() >>> 32)) % bound);
    }

    public float nextFloat() {
        return (nextLong() >>> 40) * 0x1.0p-24f;
    }

    public double nextDouble() {
        return (nextLong() >>> 11) * 0x1.0p-53d;
    }

    public static long mixStafford13(long seed) {
        seed = (seed ^ (seed >>> 30)) * 0xBF58476D1CE4E5B9L;
        seed = (seed ^ (seed >>> 27)) * 0x94D049BB133111EBL;
        return seed ^ (seed >>> 31);
    }
}
