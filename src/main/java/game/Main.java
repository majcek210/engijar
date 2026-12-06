package game;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;
import engine.graphics.*;
import org.joml.Matrix4f;
import engine.core.Input;

public class Main {
    public static void main(String[] args) {
        Window window = new Window("engine3d", 1280, 720);
        window.init();
        glClearColor(0.1f,0.12f,0.15f, 1f);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);

        ShaderProgram Shader = new ShaderProgram("/shaders/scene.vert", "/shaders/scene.frag");
        Mesh cube = Primitives.cube();
        Texture wood = new Texture("assets/textures/wood.png");

        Input inputManager = new Input(window.getHandle());
        Camera camera = new Camera();
        Matrix4f projection = new Matrix4f();
        Matrix4f model = new Matrix4f();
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

            if (window.isResized()) {
                glViewport(0,0, window.getWidth(), window.getHeight());
                window.clearResized();
            }

            glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

            float aspect = (float) window.getWidth() / window.getHeight();
            projection.setPerspective((float) Math.toRadians(70), aspect, 0.01f, 1000f);

            model.identity().rotateY((float) glfwGetTime() * 0.5f);



            Shader.bind();
            Shader.setUniform("uProjection", projection);
            Shader.setUniform("uView", camera.getView());
            Shader.setUniform("uModel", model);
            Shader.setUniform("uTexture", 0);
            wood.bind(0);


            cube.draw();

            window.update();
        }
        cube.clean();
        wood.cleanup();
        Shader.cleanup();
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