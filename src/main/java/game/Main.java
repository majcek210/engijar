package game;

import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;
import engine.graphics.ShaderProgram;
import engine.graphics.Mesh;
import org.joml.Matrix4f;

public class Main {
    public static void main(String[] args) {
        Window window = new Window("engine3d", 1280, 720);
        window.init();
        glClearColor(0.1f,0.12f,0.15f, 1f);


        float[] vertices = {
                //   x      y     z     u  v    nx ny nz
                -0.5f, -0.5f, 0f,   0, 0,   0, 0, 1,   // 0 bottom left
                0.5f, -0.5f, 0f,   1, 0,   0, 0, 1,   // 1 bottom right
                0.5f,  0.5f, 0f,   1, 1,   0, 0, 1,   // 2 top right
                -0.5f,  0.5f, 0f,   0, 1,   0, 0, 1    // 3 top left
        };

        int[] indicies = { 0, 1, 2,  2,3,0};

        Mesh quad = new Mesh(vertices, indicies);

        Matrix4f projection = new Matrix4f();
        Matrix4f view = new Matrix4f().translation(0,0, -3);
        Matrix4f model = new Matrix4f();



        ShaderProgram Shader = new ShaderProgram("/shaders/scene.vert", "/shaders/scene.frag");

        while (!window.shouldClose()) {

            if (window.isResized()) {
                glViewport(0,0, window.getWidth(), window.getHeight());
                window.clearResized();
            }

            glClear(GL_COLOR_BUFFER_BIT);

            float aspect = (float) window.getWidth() / window.getHeight();
            projection.setPerspective((float) Math.toRadians(70), aspect, 0.01f, 1000f);

            model.identity().rotateY((float) glfwGetTime());



            Shader.bind();
            Shader.setUniform("uProjection", projection);
            Shader.setUniform("uView", view);
            Shader.setUniform("uModel", model);
            Shader.setUniform("uColor", 1f,0.5f,0.2f);


            quad.draw();

            window.update();
        }
        quad.clean();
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