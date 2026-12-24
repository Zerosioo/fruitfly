package net.fruitflymc.server.player.debug;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.debugshape.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicLong;

/**
 * World-space debug shapes rendered via Bedrock {@code DebugDrawerPacket},
 *.
 */
public sealed interface DebugShape permits
        DebugShape.Line,
        DebugShape.Box,
        DebugShape.Circle,
        DebugShape.Sphere,
        DebugShape.Arrow,
        DebugShape.Text,
        DebugShape.Cylinder,
        DebugShape.Pyramid,
        DebugShape.Ellipsoid,
        DebugShape.Cone {

    AtomicLong NEXT_SHAPE_ID = new AtomicLong(1);

    long id();

    @NotNull org.cloudburstmc.protocol.bedrock.data.debugshape.DebugShape toBedrock(int dimensionId);

    private static Vector3f toVec3f(Point p) {
        return Vector3f.from((float) p.x(), (float) p.y(), (float) p.z());
    }

    record Line(long id, @NotNull Vec start, @NotNull Vec end, @NotNull Color color, @Nullable Float maxRenderDistance) implements DebugShape {
        public static Line of(@NotNull Point start, @NotNull Point end, @NotNull Color color) {
            return new Line(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(start), Vec.fromPoint(end), color, null);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugLine line = new DebugLine(toVec3f(end));
            line.setId(id);
            line.setDimension(dimensionId);
            line.setPosition(toVec3f(start));
            line.setColor(color);
            line.setMaximumRenderDistance(maxRenderDistance);
            return line;
        }
    }

    record Box(long id, @NotNull Vec position, @NotNull Vec bounds, float scale, @NotNull Color color) implements DebugShape {
        public static Box of(@NotNull Point position, @NotNull Point bounds, @NotNull Color color) {
            return new Box(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), Vec.fromPoint(bounds), 1.0f, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugBox box = new DebugBox(toVec3f(bounds));
            box.setId(id);
            box.setDimension(dimensionId);
            box.setPosition(toVec3f(position));
            box.setScale(scale);
            box.setColor(color);
            return box;
        }
    }

    record Circle(long id, @NotNull Vec position, float scale, int segments, @NotNull Color color) implements DebugShape {
        public static Circle of(@NotNull Point position, float scale, int segments, @NotNull Color color) {
            return new Circle(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), scale, segments, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugCircle circle = new DebugCircle(segments > 0 ? segments : 20);
            circle.setId(id);
            circle.setDimension(dimensionId);
            circle.setPosition(toVec3f(position));
            circle.setScale(scale);
            circle.setColor(color);
            return circle;
        }
    }

    record Sphere(long id, @NotNull Vec position, float scale, int segments, @NotNull Color color) implements DebugShape {
        public static Sphere of(@NotNull Point position, float scale, int segments, @NotNull Color color) {
            return new Sphere(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), scale, segments, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugSphere sphere = new DebugSphere(segments > 0 ? segments : 20);
            sphere.setId(id);
            sphere.setDimension(dimensionId);
            sphere.setPosition(toVec3f(position));
            sphere.setScale(scale);
            sphere.setColor(color);
            return sphere;
        }
    }

    record Arrow(long id, @NotNull Vec start, @NotNull Vec end, float headLength, float headRadius, int headSegments, @NotNull Color color) implements DebugShape {
        public static Arrow of(@NotNull Point start, @NotNull Point end, @NotNull Color color) {
            return new Arrow(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(start), Vec.fromPoint(end), 1.0f, 0.5f, 4, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugArrow arrow = new DebugArrow(toVec3f(end), headLength, headRadius, headSegments);
            arrow.setId(id);
            arrow.setDimension(dimensionId);
            arrow.setPosition(toVec3f(start));
            arrow.setColor(color);
            return arrow;
        }
    }

    record Text(long id, @NotNull Vec position, @NotNull String text, float scale, @NotNull Color color) implements DebugShape {
        public static Text of(@NotNull Point position, @NotNull String text, @NotNull Color color) {
            return new Text(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), text, 1.0f, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugText dt = new DebugText();
            dt.setId(id);
            dt.setDimension(dimensionId);
            dt.setPosition(toVec3f(position));
            dt.setScale(scale);
            dt.setColor(color);
            dt.setText(text);
            return dt;
        }
    }

    record Cylinder(long id, @NotNull Vec position, float height, int segments, float baseRadiusX, float baseRadiusZ, @NotNull Color color) implements DebugShape {
        public static Cylinder of(@NotNull Point position, float height, float radius, @NotNull Color color) {
            return new Cylinder(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), height, 20, radius, radius, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            Vector2f rx = Vector2f.from(baseRadiusX, baseRadiusX);
            Vector2f rz = Vector2f.from(baseRadiusZ, baseRadiusZ);
            DebugCylinder cyl = new DebugCylinder(height, segments, rx, rz);
            cyl.setId(id);
            cyl.setDimension(dimensionId);
            cyl.setPosition(toVec3f(position));
            cyl.setColor(color);
            return cyl;
        }
    }

    record Pyramid(long id, @NotNull Vec position, float width, float depth, float height, @NotNull Color color) implements DebugShape {
        public static Pyramid of(@NotNull Point position, float width, float depth, float height, @NotNull Color color) {
            return new Pyramid(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), width, depth, height, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugPyramid pyr = new DebugPyramid(height, width, depth);
            pyr.setId(id);
            pyr.setDimension(dimensionId);
            pyr.setPosition(toVec3f(position));
            pyr.setColor(color);
            return pyr;
        }
    }

    record Ellipsoid(long id, @NotNull Vec position, @NotNull Vec radii, int segmentsPerAxis, @NotNull Color color) implements DebugShape {
        public static Ellipsoid of(@NotNull Point position, @NotNull Point radii, @NotNull Color color) {
            return new Ellipsoid(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), Vec.fromPoint(radii), 20, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugEllipsoid ell = new DebugEllipsoid(segmentsPerAxis, toVec3f(radii));
            ell.setId(id);
            ell.setDimension(dimensionId);
            ell.setPosition(toVec3f(position));
            ell.setColor(color);
            return ell;
        }
    }

    record Cone(long id, @NotNull Vec position, float height, float radiusX, float radiusZ, int segments, @NotNull Color color) implements DebugShape {
        public static Cone of(@NotNull Point position, float height, float radius, @NotNull Color color) {
            return new Cone(NEXT_SHAPE_ID.getAndIncrement(), Vec.fromPoint(position), height, radius, radius, 20, color);
        }

        @Override
        public org.cloudburstmc.protocol.bedrock.data.debugshape.@NotNull DebugShape toBedrock(int dimensionId) {
            DebugCone cone = new DebugCone(height, segments, Vector2f.from(radiusX, radiusZ));
            cone.setId(id);
            cone.setDimension(dimensionId);
            cone.setPosition(toVec3f(position));
            cone.setColor(color);
            return cone;
        }
    }
}
