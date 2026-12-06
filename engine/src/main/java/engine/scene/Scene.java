package engine.scene;

import engine.graphics.Camera;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    private final List<Entity> entities = new ArrayList<>();

    private final Camera cam = new Camera();

    public final Vector3f lightPos = new Vector3f(5,5,5);
    public final Vector3f lightColor = new Vector3f(1,1,1);



    public void add(Entity entity) {
        entities.add(entity);
    }

    public List<Entity> getEntities() {
        return entities;
    }

    public Camera getCamera() {
        return cam;
    }
}
