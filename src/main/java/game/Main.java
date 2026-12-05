package game;

import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;
import engine.graphics.ShaderProgram;
import engine.graphics.Mesh;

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


        ShaderProgram Shader = new ShaderProgram("/shaders/scene.vert", "/shaders/scene.frag");

        while (!window.shouldClose()) {
            glClear(GL_COLOR_BUFFER_BIT);

            Shader.bind();
            float red = (float) (Math.sin(glfwGetTime()) * 0.5 + 0.5);
            Shader.setUniform("uColor", red, 0.5f, 0.2f);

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

        int sucess = glGetShaderi(shader,GL_COMPILE_STATUS);

        if (sucess == GL_FALSE) {
            String log = glGetShaderInfoLog(shader);
            throw new RuntimeException(log);
        }

        return shader;
    }
}