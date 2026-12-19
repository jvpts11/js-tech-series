/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.gui.viewport;

import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The camera of a 3D view inside a window, as a modelling program's: it circles a point it looks at, from a turn about
 * the upright and a tilt, at a distance, through a lens of a field of view or, with none, straight on (orthographic).
 * Dragging turns it, a second button pans it, the wheel brings it closer, and it can fit a box, take one of the named
 * views or go back to where it began.
 *
 * <p>Its sides follow the world's: seen from the {@link Preset#FRONT front} it stands south of its point (toward +z)
 * looking north, east on its right. The matrices it gives are the usual ones of a camera (the view and the projection),
 * so a point of the scene lands on the window with y growing downward, as everything else on a screen does, and a
 * point of the window reaches back into the scene as a {@link Ray}, which is how a click finds the block under it.
 */
@ApiStatus.Experimental
public final class Orbit3D {

    private double targetX;
    private double targetY;
    private double targetZ;
    private double yaw;
    private double pitch;
    private double distance;
    private double fov;
    private State home;

    /** The field of view a camera that sees straight on is sized as, so switching lens keeps the size on screen. */
    public static final double STRAIGHT_ON_AS = 50.0;
    /** The nearest and the furthest the camera comes to its point, in blocks. */
    public static final double NEAREST = 0.75;
    public static final double FURTHEST = 4096.0;
    /** How far the tilt goes each way, short of straight up so the camera's upright stays defined. */
    public static final double STEEPEST = 89.9;
    /** The widest and narrowest lens. */
    public static final double WIDEST = 120.0;
    public static final double NARROWEST = 5.0;
    /* How far a pixel of drag turns the camera, in degrees. */
    private static final double DEGREES_PER_PIXEL = 0.5;
    /* How much nearer one notch of the wheel brings the camera. */
    private static final double ZOOM_STEP = 1.12;
    /* What a fitted box leaves around itself. */
    private static final double FIT_MARGIN = 1.08;
    /* The tilt past which the camera is taken to stand above or below rather than at a side. */
    private static final double STEEP_SIDE = 55.0;

    /**
     * A camera looking at {@code (x, y, z)} from {@code yaw} and {@code pitch} degrees, {@code distance} blocks away,
     * through a lens of {@code fov} degrees, or straight on when it is 0; where it begins is where it goes back to.
     */
    public Orbit3D(final double x, final double y, final double z, final double yaw, final double pitch,
                   final double distance, final double fov) {
        this.restore(new State(x, y, z, yaw, pitch, distance, fov));
        this.home = this.state();
    }

    /** A camera seen as {@code state} says, which it also goes back to. */
    public static Orbit3D of(final State state) {
        return new Orbit3D(state.x(), state.y(), state.z(), state.yaw(), state.pitch(), state.distance(), state.fov());
    }

    /** The point it looks at. */
    public double targetX() {
        return this.targetX;
    }

    public double targetY() {
        return this.targetY;
    }

    public double targetZ() {
        return this.targetZ;
    }

    /** The turn about the upright, in degrees from the front, growing toward the east. */
    public double yaw() {
        return this.yaw;
    }

    /** The tilt, in degrees above the level. */
    public double pitch() {
        return this.pitch;
    }

    /** How far it is from its point, in blocks. */
    public double distance() {
        return this.distance;
    }

    /** The lens, in degrees; 0 when it sees straight on. */
    public double fov() {
        return this.fov;
    }

    /** Whether it sees straight on, every line of sight parallel, as a drafting view does. */
    public boolean straightOn() {
        return this.fov <= 0.0;
    }

    /** Where the camera stands, in blocks. */
    public Vector3f eye() {
        final double yawRad = Math.toRadians(this.yaw);
        final double pitchRad = Math.toRadians(this.pitch);
        final double level = Math.cos(pitchRad) * this.distance;
        return new Vector3f((float) (this.targetX + Math.sin(yawRad) * level),
                (float) (this.targetY + Math.sin(pitchRad) * this.distance),
                (float) (this.targetZ + Math.cos(yawRad) * level));
    }

    /** Turns it by a drag of {@code dx} by {@code dy} pixels: across about the upright, down tilting it higher. */
    public void orbit(final double dx, final double dy) {
        this.yaw = wrap(this.yaw - dx * DEGREES_PER_PIXEL);
        this.pitch = clamp(this.pitch + dy * DEGREES_PER_PIXEL, -STEEPEST, STEEPEST);
    }

    /**
     * Moves its point by a drag of {@code dx} by {@code dy} pixels in a view {@code viewHeight} pixels tall, so what is
     * at its point follows the pointer.
     */
    public void pan(final double dx, final double dy, final int viewHeight) {
        final double perPixel = this.blocksPerPixel(viewHeight);
        final double yawRad = Math.toRadians(this.yaw);
        final double pitchRad = Math.toRadians(this.pitch);
        // Its right, level; and its own up, square to the right and to the line of sight.
        final double rightX = Math.cos(yawRad);
        final double rightZ = -Math.sin(yawRad);
        final double upX = -Math.sin(pitchRad) * Math.sin(yawRad);
        final double upY = Math.cos(pitchRad);
        final double upZ = -Math.sin(pitchRad) * Math.cos(yawRad);
        this.targetX += (-dx * rightX + dy * upX) * perPixel;
        this.targetY += dy * upY * perPixel;
        this.targetZ += (-dx * rightZ + dy * upZ) * perPixel;
    }

    /** Brings it nearer by {@code notches} of the wheel, or further for a negative count. */
    public void zoom(final double notches) {
        this.distance = clamp(this.distance / Math.pow(ZOOM_STEP, notches), NEAREST, FURTHEST);
    }

    /** How many blocks a pixel spans at its point, in a view {@code viewHeight} pixels tall. */
    public double blocksPerPixel(final int viewHeight) {
        return 2.0 * this.distance * Math.tan(Math.toRadians(this.lens()) / 2.0) / Math.max(1, viewHeight);
    }

    /**
     * Looks at the middle of the box from {@code min} to {@code max} (in blocks, the far corners of the last cells
     * included by the caller) from as near as shows it all in a view {@code aspect} wide to its height, keeping its
     * turn and tilt.
     */
    public void fit(final double minX, final double minY, final double minZ, final double maxX, final double maxY,
                    final double maxZ, final double aspect) {
        this.targetX = (minX + maxX) / 2.0;
        this.targetY = (minY + maxY) / 2.0;
        this.targetZ = (minZ + maxZ) / 2.0;
        final double tanTall = Math.tan(Math.toRadians(this.lens()) / 2.0);
        final double tanWide = tanTall * Math.max(0.01, aspect);
        final double yawRad = Math.toRadians(this.yaw);
        final double pitchRad = Math.toRadians(this.pitch);
        // Its right, its own up and its line of sight, as the view is made.
        final double rightX = Math.cos(yawRad);
        final double rightZ = -Math.sin(yawRad);
        final double upX = -Math.sin(pitchRad) * Math.sin(yawRad);
        final double upY = Math.cos(pitchRad);
        final double upZ = -Math.sin(pitchRad) * Math.cos(yawRad);
        final double aheadX = -Math.cos(pitchRad) * Math.sin(yawRad);
        final double aheadY = -Math.sin(pitchRad);
        final double aheadZ = -Math.cos(pitchRad) * Math.cos(yawRad);
        /*
         * Each corner of the box, seen from the camera, must stand inside the lens: as far across as the width lets
         * and as far up as the height does, at its own depth, which is the distance and how far past the point it
         * lies. A flat floor seen from above takes far less height than the sphere round it would.
         */
        double needed = NEAREST;
        for (int corner = 0; corner < 8; corner++) {
            final double cx = ((corner & 1) == 0 ? minX : maxX) - this.targetX;
            final double cy = ((corner & 2) == 0 ? minY : maxY) - this.targetY;
            final double cz = ((corner & 4) == 0 ? minZ : maxZ) - this.targetZ;
            final double across = Math.abs(cx * rightX + cz * rightZ);
            final double up = Math.abs(cx * upX + cy * upY + cz * upZ);
            final double ahead = this.straightOn() ? 0.0 : cx * aheadX + cy * aheadY + cz * aheadZ;
            needed = Math.max(needed, Math.max(across / tanWide, up / tanTall) - ahead);
        }
        this.distance = clamp(needed * FIT_MARGIN, NEAREST, FURTHEST);
    }

    /**
     * The named side the camera stands nearest, for a view cube to show: straight above or below past a steep tilt,
     * else the side its turn faces from.
     */
    public Preset nearestSide() {
        if (this.pitch > STEEP_SIDE) {
            return Preset.TOP;
        }
        if (this.pitch < -STEEP_SIDE) {
            return Preset.BOTTOM;
        }
        final double turn = wrap(this.yaw + 45.0);
        return turn < 90.0 ? Preset.FRONT : turn < 180.0 ? Preset.RIGHT : turn < 270.0 ? Preset.BACK : Preset.LEFT;
    }

    /** Turns it to one of the named views, keeping its point and distance. */
    public void preset(final Preset preset) {
        this.yaw = preset.yaw();
        this.pitch = preset.pitch();
    }

    /** Changes its lens, in degrees, 0 to see straight on. */
    public void lens(final double degrees) {
        this.fov = degrees <= 0.0 ? 0.0 : clamp(degrees, NARROWEST, WIDEST);
    }

    /** Moves its point, keeping how it looks at it. */
    public void target(final double x, final double y, final double z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
    }

    /** Goes back to where it began, or to where {@link #home(State)} last said. */
    public void reset() {
        this.restore(this.home);
    }

    /** Where {@link #reset()} goes back to from now on. */
    public void home(final State state) {
        this.home = state;
    }

    /** How it looks now, to keep (a window's state, a drawing's view) and give back to {@link #restore(State)}. */
    public State state() {
        return new State(this.targetX, this.targetY, this.targetZ, this.yaw, this.pitch, this.distance, this.fov);
    }

    /** Looks again as {@code state} says. */
    public void restore(final State state) {
        this.targetX = state.x();
        this.targetY = state.y();
        this.targetZ = state.z();
        this.yaw = wrap(state.yaw());
        this.pitch = clamp(state.pitch(), -STEEPEST, STEEPEST);
        this.distance = clamp(state.distance(), NEAREST, FURTHEST);
        this.fov = state.fov() <= 0.0 ? 0.0 : clamp(state.fov(), NARROWEST, WIDEST);
    }

    /** The view: from the scene's blocks to the camera's own space. */
    public Matrix4f view() {
        final Vector3f eye = this.eye();
        return new Matrix4f().lookAt(eye.x, eye.y, eye.z, (float) this.targetX, (float) this.targetY,
                (float) this.targetZ, 0.0F, 1.0F, 0.0F);
    }

    /** The projection of a view {@code aspect} wide to its height, through the lens or straight on. */
    public Matrix4f projection(final double aspect) {
        final float wide = (float) Math.max(0.01, aspect);
        if (this.straightOn()) {
            final float half = (float) (this.distance * Math.tan(Math.toRadians(STRAIGHT_ON_AS) / 2.0));
            final float depth = (float) (this.distance + FURTHEST);
            return new Matrix4f().setOrtho(-half * wide, half * wide, -half, half, -depth, depth);
        }
        final float near = (float) Math.max(0.05, this.distance / 512.0);
        final float far = (float) (this.distance * 8.0 + 1024.0);
        return new Matrix4f().setPerspective((float) Math.toRadians(this.fov), wide, near, far);
    }

    /** The projection after the view, of a view {@code width} by {@code height} pixels. */
    public Matrix4f viewProjection(final int width, final int height) {
        return this.projection(aspect(width, height)).mul(this.view());
    }

    /**
     * Where the scene's point {@code (x, y, z)} lands on a view {@code width} by {@code height} pixels: x and y in
     * pixels from its top left, z its depth from -1 (near) to 1 (far); a point behind the camera has a z past 1.
     */
    public Vector3f project(final double x, final double y, final double z, final int width, final int height) {
        final Vector3f at = this.viewProjection(width, height).transformProject(new Vector3f((float) x, (float) y,
                (float) z));
        return new Vector3f((at.x + 1.0F) / 2.0F * width, (1.0F - at.y) / 2.0F * height, at.z);
    }

    /** The line of sight through the pixel {@code (px, py)} of a view {@code width} by {@code height} pixels. */
    public Ray ray(final double px, final double py, final int width, final int height) {
        final Matrix4f inverse = this.viewProjection(width, height).invert();
        final float ndcX = (float) (2.0 * px / Math.max(1, width) - 1.0);
        final float ndcY = (float) (1.0 - 2.0 * py / Math.max(1, height));
        final Vector3f near = inverse.transformProject(new Vector3f(ndcX, ndcY, -1.0F));
        final Vector3f far = inverse.transformProject(new Vector3f(ndcX, ndcY, 1.0F));
        final Vector3f direction = far.sub(near).normalize();
        return new Ray(near.x, near.y, near.z, direction.x, direction.y, direction.z);
    }

    /* The lens the camera's size on screen is worked out with: its own, or what straight on is sized as. */
    private double lens() {
        return this.straightOn() ? STRAIGHT_ON_AS : this.fov;
    }

    private static double aspect(final int width, final int height) {
        return Math.max(1, width) / (double) Math.max(1, height);
    }

    private static double clamp(final double value, final double low, final double high) {
        return Math.max(low, Math.min(high, value));
    }

    /* A turn kept within one round, so a long drag never grows it without end. */
    private static double wrap(final double degrees) {
        final double turned = degrees % 360.0;
        return turned < 0.0 ? turned + 360.0 : turned;
    }

    /**
     * How a camera looks, as it is kept.
     *
     * @param x        the point it looks at
     * @param y        the point's height
     * @param z        the point's depth
     * @param yaw      the turn about the upright, in degrees
     * @param pitch    the tilt, in degrees
     * @param distance how far from its point, in blocks
     * @param fov      the lens, in degrees, 0 straight on
     */
    public record State(double x, double y, double z, double yaw, double pitch, double distance, double fov) {
    }

    /** The named views a drawing program offers, by the side the camera stands on. */
    public enum Preset {
        FRONT(0.0, 0.0),
        BACK(180.0, 0.0),
        LEFT(270.0, 0.0),
        RIGHT(90.0, 0.0),
        TOP(0.0, STEEPEST),
        BOTTOM(0.0, -STEEPEST),
        /* From the south-east, a third of the way up, as an isometric drawing looks. */
        ISOMETRIC(45.0, 35.264);

        private final double yaw;
        private final double pitch;

        Preset(final double yaw, final double pitch) {
            this.yaw = yaw;
            this.pitch = pitch;
        }

        public double yaw() {
            return this.yaw;
        }

        public double pitch() {
            return this.pitch;
        }
    }
}
