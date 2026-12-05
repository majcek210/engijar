package engine.graphics;
import engine.io.Resources;

import static org.lwjgl.opengl.GL11.GL_FALSE;
import static org.lwjgl.opengl.GL20.*;

public class ShaderProgram {
    private final int programId;

    public ShaderProgram(String vertexPath, String fragmentPath) {
        String vertexFile = Resources.readText(vertexPath);
        String fragementFile = Resources.readText(fragmentPath);



        int vertexShader = compile(GL_VERTEX_SHADER, vertexFile);
        int fragementShader = compile(GL_FRAGMENT_SHADER, fragementFile);

        programId = glCreateProgram();
        glAttachShader(programId, vertexShader);
        glAttachShader(programId, fragementShader);

        glLinkProgram(programId);

        int programSucess = glGetProgrami(programId, GL_LINK_STATUS);
        if (programSucess == GL_FALSE) {
            String log = glGetProgramInfoLog(programId);
            throw new RuntimeException(log);
        }

        glDeleteShader(vertexShader);
        glDeleteShader(fragementShader);

    }

    private static int compile(int type, String source) {
        int shader = glCreateShader(type);
        glShaderSource(shader, source);
        glCompileShader(shader);

        int success = glGetShaderi(shader,GL_COMPILE_STATUS);

        if (success == GL_FALSE) {
            String log = glGetShaderInfoLog(shader);
            throw new RuntimeException(log);
        }

        return shader;
    }

    public void bind()    {
        glUseProgram(programId);
    }
    public void unbind()  {
        glUseProgram(0);
    }
    public void cleanup() {
        glDeleteProgram(programId);
    }
}