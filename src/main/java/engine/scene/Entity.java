package engine.scene;

import engine.graphics.Mesh;
import engine.graphics.Texture;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;


public class Entity {
    private final Mesh mesh;
    private final Texture texture;

    public final Vector3f pos = new Vector3f();
    public final Quaternionf rotation = new Quaternionf();
    public float scale = 1f;

    private final Matrix4f model = new Matrix4f();

    public Entity(Mesh mesh, Texture texture) {
        this.mesh = mesh;
        this.texture = texture;
    }

    public Matrix4f getModelMatrix() {
        return model.translationRotateScale(pos, rotation, scale);
    }

    public Mesh getMesh() {
        return mesh;
    }

    public Texture getTexture() {
        return texture;
    }

}
