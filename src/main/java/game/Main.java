package game;

import static org.lwjgl.opengl.GL33.*;
import engine.core.Window;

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

        String vertexSrc = """
                #version 330 core
                
                 layout(location = 0) in vec3 aPos;
                 layout(location = 1) in vec3 aColor;
                 
                 out vec3 vColor;
                
                 void main() {
                     gl_Position = vec4(aPos, 1.0);
                     vColor = aColor;
                 }
               """;

        String fragementSrc = """
                #version 330 core
                
                in vec3 vColor;
                out vec4 FragColor;
                
                void main() {
                    FragColor = vec4(vColor, 1.0);
                }
                """;

        int fragementShader = compile(GL_FRAGMENT_SHADER, fragementSrc);
        int vertexShader = compile(GL_VERTEX_SHADER, vertexSrc);

        int programID = glCreateProgram();
        glAttachShader(programID, vertexShader);
        glAttachShader(programID, fragementShader);

        glLinkProgram(programID);

        int programSucess = glGetProgrami(programID, GL_LINK_STATUS);
        if (programSucess == GL_FALSE) {
            String log = glGetProgramInfoLog(programID);
            throw new RuntimeException(log);
        }



        while (!window.shouldClose()) {
            glClear(GL_COLOR_BUFFER_BIT);

            glUseProgram(programID);
            glBindVertexArray(vao);
            glDrawArrays(GL_TRIANGLES, 0, 3);

            window.update();
        }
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