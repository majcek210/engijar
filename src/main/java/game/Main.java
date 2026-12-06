package game;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;
import engine.graphics.*;
import engine.io.ObjLoader;
import engine.scene.Entity;
import engine.scene.Scene;
import org.joml.Matrix4f;
import engine.core.Input;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Window window = new Window("engine3d", 1280, 720);
        window.init();

        Input inputManager = new Input(window.getHandle());
        Renderer renderer = new Renderer();
        Scene scene = new Scene();
        Camera camera = scene.getCamera();

        Mesh cube = Primitives.cube();
        Texture wood = new Texture("assets/textures/wood.png");

        Mesh monkeyMesh = ObjLoader.load("assets/models/monkey.obj");
        Entity monkey = new Entity(monkeyMesh, wood);
        monkey.pos.set(0,0,-2);
        scene.add(monkey);

        List<Entity> spinningOnes = new ArrayList<>();

        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                Entity entity = new Entity(cube, wood);
                entity.pos.set((x - 5) * 2f, -2f, (z - 5) * 2f);
                scene.add(entity);
                if ((x + z) % 3 == 0) spinningOnes.add(entity); // so we can make some spin
            }
        }

        double last = glfwGetTime();



        while (!window.shouldClose()) {

            double now = glfwGetTime();
            float dt = (float) (now - last);
            last = now;

            float speed = 4f * dt;
            float forward = 0, right = 0, up = 0;

            if (inputManager.isDown(GLFW_KEY_W)) forward += speed;
            if (inputManager.isDown(GLFW_KEY_S)) forward -= speed;

            if (inputManager.isDown(GLFW_KEY_D)) right += speed;
            if (inputManager.isDown(GLFW_KEY_A)) right -= speed;

            if (inputManager.isDown(GLFW_KEY_SPACE)) up += speed;
            if (inputManager.isDown(GLFW_KEY_LEFT_SHIFT)) up -= speed;

            camera.move(forward, right, up);
            camera.rotate(inputManager.mouseDX() * 0.002f, inputManager.mouseDY() * 0.002f);
            inputManager.endFrame();

            if (inputManager.isDown(GLFW_KEY_ESCAPE)) glfwSetWindowShouldClose(window.getHandle(), true);

            float t = (float) glfwGetTime();
            scene.lightPos.set((float) Math.cos(t) * 8f, 4f, (float) Math.sin(t) * 8f);

            for (Entity entity : spinningOnes) {
                entity.rotation.rotateY(dt);
            }
            renderer.render(scene, window);
            window.update();
        }
        cube.clean();
        wood.cleanup();
        renderer.cleanup();
        window.cleanup();
    }

    static int compile(int type, String src) {

        int shader = glCreateShader(type);
        glShaderSource(shader, src);
        glCompileShader(shader);

        int success = glGetShaderi(shader,GL_COMPILE_STATUS);

        if (success == GL_FALSE) {
            String log = glGetShaderInfoLog(shader);
            throw new RuntimeException(log);
        }

        return shader;
    }
}