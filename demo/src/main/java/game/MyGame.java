package game;

import engine.core.Engine;
import engine.core.GameLogic;
import engine.core.Input;
import engine.graphics.Camera;
import engine.graphics.Mesh;
import engine.graphics.Primitives;
import engine.graphics.Texture;
import engine.io.ObjLoader;
import engine.scene.Entity;
import engine.scene.Scene;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.glfw.GLFW.*;

public class MyGame implements GameLogic {
    private Engine engine;
    private Scene scene;

    private Mesh cube, monkeyMesh;
    private Texture wood;
    private final List<Entity> spinners = new ArrayList<>();
    private float time;


    public void init(Engine engine) {
        this.engine = engine;
        this.scene = engine.getScene();

        cube = Primitives.cube();
        wood = new Texture("assets/textures/wood.png");
        monkeyMesh = ObjLoader.load("assets/models/monkey.obj");

        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                Entity entity = new Entity(cube,wood);
                entity.pos.set((x - 5) * 2f, -2f, (z - 5) * 2f);
                scene.add(entity);
                if ((x + z) % 3 == 0) spinners.add(entity);
            }
        }

        Entity monkey = new Entity(monkeyMesh, wood);
        monkey.pos.set(0, 0, -2);
        scene.add(monkey);
        spinners.add(monkey);
    }

    public void input(Input input, float dt) {
        Camera camera = scene.getCamera();

        float speed = 4f * dt;
        float forward = 0, right = 0, up = 0;
        if (input.isDown(GLFW_KEY_W)) forward += speed;
        if (input.isDown(GLFW_KEY_S)) forward -= speed;
        if (input.isDown(GLFW_KEY_D)) right += speed;
        if (input.isDown(GLFW_KEY_A)) right -= speed;
        if (input.isDown(GLFW_KEY_SPACE)) up += speed;
        if (input.isDown(GLFW_KEY_LEFT_SHIFT)) up -= speed;
        camera.move(forward, right, up);
        camera.rotate(input.mouseDX() * 0.002f, input.mouseDY() * 0.002f);

        if (input.isDown(GLFW_KEY_ESCAPE)) engine.stop();
    }

    public void update(float dt) {
        time += dt;
        for (Entity e : spinners) e.rotation.rotateY(dt);
        scene.lightPos.set((float) Math.cos(time) * 8f, 4f, (float) Math.sin(time) * 8f);
    }

    public void cleanup() {
        cube.cleanup();
        monkeyMesh.cleanup();
        wood.cleanup();
    }

}