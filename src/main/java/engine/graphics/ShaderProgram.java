package engine.graphics;
import engine.io.Resources;
import java.util.HashMap;
import java.util.Map;

import static org.lwjgl.opengl.GL11.GL_FALSE;
import static org.lwjgl.opengl.GL20.*;

public class ShaderProgram {
    private final int programId;
    private final Map<String, Integer> uniforms = new HashMap<>();

    public ShaderProgram(String vertexPath, String fragmentPath) {
        int vs = compile(GL_VERTEX_SHADER, Resources.readText(vertexPath));
        int fs = compile(GL_FRAGMENT_SHADER, Resources.readText(fragmentPath));

        programId = glCreateProgram();
        glAttachShader(programId, vs);
        glAttachShader(programId, fs);
        glLinkProgram(programId);
        if (glGetProgrami(programId, GL_LINK_STATUS) == GL_FALSE) {
            throw new RuntimeException("Could not link shaders:\n" + glGetProgramInfoLog(programId));
        }

        glDetachShader(programId, vs);
        glDetachShader(programId, fs);
        glDeleteShader(vs);
        glDeleteShader(fs);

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

    private int location(String name) {
        return uniforms.computeIfAbsent(name, n -> {
            int loc = glGetUniformLocation(programId, n);
            if (loc == -1) System.err.println("Warning: uniform '" + n + "' not found (typo, or unused in the shader)");
            return loc;
        });
    }

    public void setUniform(String name, float r, float g, float b) {
        glUniform3f(location(name), r, g, b);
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