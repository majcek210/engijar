package engine.scene;

import engine.graphics.Camera;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    private final List<Entity> entities = new ArrayList<>();

    private final Camera cam = new Camera();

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
