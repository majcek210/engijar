package engine.graphics;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Camera {
    public final Vector3f position = new Vector3f(0,0,3);
    public float yaw;
    public float pitch;

    private static final float PITCH_LIMIT = (float) Math.toRadians(89);
    private final Matrix4f view = new Matrix4f();

    public Matrix4f getView() {
        return view.identity()
                .rotateX(pitch)
                .rotateY(yaw)
                .translate(-position.x, - position.y, -position.z);
    }

    public void move(float forward, float right, float up) {
        float sin = (float) Math.sin(yaw);
        float cos = (float) Math.cos(yaw);


        position.x += forward * sin + right * cos;
        position.z += -forward * cos + right * sin;
        position.y += up;
    }

    public void rotate(float dYaw, float dPitch ) {
        yaw += dYaw;
        pitch = Math.clamp(pitch + dPitch, -PITCH_LIMIT, PITCH_LIMIT);
    }
}
