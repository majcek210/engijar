package game;

import static org.lwjgl.glfw.GLFW.glfwGetTime;
import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;
import engine.graphics.ShaderProgram;

public class Main {
    public static void main(String[] args) {
        Window window = new Window("engine3d", 1280, 720);
        window.init();
        glClearColor(0.1f,0.12f,0.15f, 1f);


        float[] vertices = {
                // Pos            //colors
                -0.5f, -0.5f, 0f, 1.0f, 0.0f, 0.0f,
                0.5f, -0.5f, 0f,  0.0f, 1.0f, 0.0f,
                0.0f,  0.5f, 0f,  0.0f, 0.0f, 1.0f
        };

        int vao = glGenVertexArrays();
        glBindVertexArray(vao);

        int bufferID = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, bufferID);
        glBufferData(GL_ARRAY_BUFFER, vertices, GL_STATIC_DRAW);

        glVertexAttribPointer(0,3, GL_FLOAT, false, 6 * Float.BYTES, 0);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1, 3, GL_FLOAT, false, 6 * Float.BYTES, 3L * Float.BYTES);
        glEnableVertexAttribArray(1);

        ShaderProgram Shader = new ShaderProgram("/shaders/scene.vert", "/shaders/scene.frag");

        while (!window.shouldClose()) {
            glClear(GL_COLOR_BUFFER_BIT);

            Shader.bind();
            float red = (float) (Math.sin(glfwGetTime()) * 0.5 + 0.5);
            Shader.setUniform("uColor", red, 0.5f, 0.2f);

            glBindVertexArray(vao);
            glDrawArrays(GL_TRIANGLES, 0, 3);

            window.update();
        }
        Shader.cleanup();
        glDeleteBuffers(bufferID);
        glDeleteVertexArrays(vao);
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