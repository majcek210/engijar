package engine.graphics;

import engine.core.Window;
import engine.scene.Entity;
import engine.scene.Scene;
import org.joml.Matrix4f;

import static org.lwjgl.opengl.GL33.*;

public class Renderer {
    private static final float FOV = (float) Math.toRadians(70);
    private final ShaderProgram shader;
    private final Matrix4f projection = new Matrix4f();
    public Renderer() {
        shader = new ShaderProgram("/shaders/scene.vert", "/shaders/scene.frag");
        glClearColor(0.1f, 0.12f, 0.15f, 1f);
        glEnable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
    }
    public void render(Scene scene, Window window) {
        if (window.isResized()) {
            glViewport(0,0,window.getWidth(), window.getHeight());
            window.clearResized();
        }

        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        shader.bind();

        float aspect = (float) window.getWidth() / window.getHeight();
        shader.setUniform("uProjection", projection.setPerspective(FOV, aspect, 0.01f, 1000f));
        shader.setUniform("uView", scene.getCamera().getView());
        shader.setUniform("uTexture", 0);

        shader.setUniform("uLightPos", scene.lightPos);
        shader.setUniform("uLightColor", scene.lightColor);
        shader.setUniform("uCameraPos", scene.getCamera().position);

        for (Entity entity : scene.getEntities()) {
            entity.getTexture().bind(0);
            shader.setUniform("uModel", entity.getModelMatrix());
            entity.getMesh().draw();
        }
    }

    public void cleanup() {
        shader.cleanup();
    }
}