package com.github.teamfossilsarcheology.fossil.entity.util;

import net.minecraft.util.RandomSource;


/**
 * The random value from this class has a high chance to be centered around 1 and then linearly drops off towards the edges
 */
public class RandomScale {
    public static final RandomScale WHITE_STURGEON = new RandomScale(0.5, 2, 0.1);
    public static final RandomScale BELUGA_STURGEON = new RandomScale(0.5, 2.4, 0.1);
    private static final double LEFT_PROB = 0.35;
    private static final double MID_PROB = 0.45;
    private static final double RIGHT_PROB = 1 - (LEFT_PROB + MID_PROB);
    /** chance that the end of the tail is picked */
    private static final double END_CHANCE = 0.001f;
    /** fraction of the tail that is the end */
    private static final double END_SIZE = 0.01f;
    private final double minScale;
    private final double maxScale;
    /** half size of the middle bucket */
    private final double midHalfWidth;
    private final double leftWidth;
    private final double rightWidth;
    /** density on the left side of the left bucket */
    private final double leftDensityStart;
    /** density on the right side of the left bucket */
    private final double leftDensityEnd; //LEFT_PROB = (LEFT_DENSITY_START + LEFT_DENSITY_END) / 2 * WIDTH
    /** density on the right side of the right bucket */
    private final double rightDensityEnd;
    /** density on the left side of the right bucket */
    private final double rightDensityStart;
    private final double sigmaLeft;
    private final double sigmaRight;
    /** share of the middle mass on the left half */
    private final double pMidLeft;

    public RandomScale(double minScale, double maxScale, double midHalfWidth) {
        //I'm too lazy to add sanity checks here. Just add them in the future if this class gets used more often or depends on data driven values
        this.minScale = minScale;
        this.maxScale = maxScale;
        this.midHalfWidth = midHalfWidth;
        double midStart = 1 - midHalfWidth;
        double midEnd = 1 + midHalfWidth;
        leftWidth = midStart - minScale;
        rightWidth = maxScale - midEnd;

        leftDensityStart = (END_CHANCE / END_SIZE) / leftWidth;
        leftDensityEnd = 2 * LEFT_PROB / leftWidth - leftDensityStart; //LEFT_PROB = (LEFT_DENSITY_START + LEFT_DENSITY_END) / 2 * WIDTH
        rightDensityEnd = (END_CHANCE / END_SIZE) / rightWidth;
        rightDensityStart = 2 * RIGHT_PROB / rightWidth - rightDensityEnd;

        //Find the peakHeight so that the middle bucket has MID_PROB
        double a = Math.max(leftDensityEnd, rightDensityStart);
        double b = a * 2;
        //Find the b so that the mass is greater than MID_PROB. In practice probably only loops once or twice
        while (middleBucketMass(b, midHalfWidth) < MID_PROB) {
            b *= 2;
        }
        //The answer now lies in [a, b]. Pick the midpoint and iterate for a while using bisection
        for (int i = 0; i < 20; i++) {
            double mid = (a + b) / 2;
            if (middleBucketMass(mid, midHalfWidth) < MID_PROB) {
                a = mid;
            } else {
                b = mid;
            }
        }
        double bestEstimate = (a + b) / 2;
        sigmaLeft = sigmaForEdge(bestEstimate, leftDensityEnd, midHalfWidth);
        sigmaRight = sigmaForEdge(bestEstimate, rightDensityStart, midHalfWidth);
        double mLeft = half(bestEstimate, sigmaLeft, midHalfWidth);
        double mRight = half(bestEstimate, sigmaRight, midHalfWidth);
        pMidLeft = mLeft / (mLeft + mRight);
    }

    public double generateRandomScale(RandomSource random) {
        Bucket bucket = chooseBucket(random, LEFT_PROB, MID_PROB);

        return switch (bucket) {
            case LEFT -> minScale + sampleTailPosition(random, leftDensityStart, leftDensityEnd) * leftWidth;
            case MID -> {
                boolean left = random.nextDouble() < pMidLeft;
                double s = left ? sigmaLeft : sigmaRight;
                int i = 20;
                while (i > 0) {
                    i--;
                    double d = Math.abs(random.nextGaussian() * s);
                    if (d <= midHalfWidth) {
                        yield left ? 1 - d : 1 + d;
                    }
                }
                yield 1;
            }
            case RIGHT -> maxScale - sampleTailPosition(random, rightDensityEnd, rightDensityStart) * rightWidth;
        };
    }

    private static double sigmaForEdge(double peakHeight, double density, double distance) {
        return distance / Math.sqrt(2 * Math.log(peakHeight / density));
    }

    private double middleBucketMass(double peakHeight, double w) {
        return half(peakHeight, sigmaForEdge(peakHeight, leftDensityEnd, w), w) + half(peakHeight, sigmaForEdge(peakHeight, rightDensityStart, w), w);
    }

    private static double bellHeight(double distFromCenter, double peakHeight, double varianceTwice) {
        return peakHeight * Math.exp(-(distFromCenter * distFromCenter) / varianceTwice);
    }

    /**
     * Uses Simpsons 1/3 Rule to integrate to get the probability mass of one half of the bell
     */
    private static double half(double peakHeight, double sigma, double w) {
        //Number of iterations. In testing even something like 8 was enough
        final int n = 50;
        double h = w / n;
        double varianceTwice = 2 * sigma * sigma;
        double sum = bellHeight(0, peakHeight, varianceTwice) + bellHeight(w, peakHeight, varianceTwice);
        for (int i = 1; i < n; i++) {
            sum += bellHeight(i * h, peakHeight, varianceTwice) * (i % 2 == 0 ? 2 : 4);
        }
        return sum * h / 3;
    }

    /**
     * This is the inverse cdf of a linear density or smth like that. I don't quite understand it myself, and it might be possible to simplify this.
     * Returns a sample point from 0 to 1 based on the given densities on each end
     */
    private static double sampleTailPosition(RandomSource random, double densityLeft, double densityRight) {
        double x = random.nextDouble();
        double d = densityRight - densityLeft;
        double mean = (densityLeft + densityRight) / 2;
        return (-densityLeft + Math.sqrt(densityLeft * densityLeft + 2 * d * x * mean)) / d;
    }

    private static Bucket chooseBucket(RandomSource random, double leftSize, double midSize) {
        double bucket = random.nextDouble();
        if (bucket < leftSize) {
            return Bucket.LEFT;
        }
        if (bucket < leftSize + midSize) {
            return Bucket.MID;
        }
        return Bucket.RIGHT;
    }

    enum Bucket {
        LEFT, MID, RIGHT
    }
}
