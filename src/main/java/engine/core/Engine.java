package engine.core;

import engine.graphics.Renderer;
import engine.scene.Scene;

import static org.lwjgl.glfw.GLFW.*;

public class Engine {
    private static final float STEP = 1f / 60f;

    private final Window window;
    private final GameLogic game;
    private final Scene scene = new Scene();
    private Input input;
    private Renderer renderer;


    public Engine(String title, int width, int height, GameLogic game) {
        this.window = new Window(title, width, height);
        this.game = game;
    }

    public void run() {
        window.init();
        input = new Input(window.getHandle());
        renderer = new Renderer();
        game.init(this);

        double last = glfwGetTime();
        double accumulator = 0;

        while (!window.shouldClose()) {
            double now = glfwGetTime();
            double frame = Math.min(now - last, 0.25);
            last = now;
            accumulator += frame;

            game.input(input, (float) frame);
            input.endFrame();

            while (accumulator >= STEP) {
                game.update(STEP);
                accumulator -= STEP;
            }

            renderer.render(scene, window);
            window.update();
        }

        game.cleanup();
        renderer.cleanup();
        window.cleanup();

    }

    public void stop() {
        glfwSetWindowShouldClose(window.getHandle(), true);
    }
    public Scene getScene() {
        return scene;
    }
    public Window getWindow() {
        return window;
    }
}
