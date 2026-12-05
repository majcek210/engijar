package engine.core;

import static org.lwjgl.glfw.GLFW.*;


public class Input {
    private final boolean[] keys = new boolean[GLFW_KEY_LAST + 1];
    private boolean firstMouse = true;

    private double lastX, lastY;
    private double dx, dy;

    public Input(long window) {

        glfwSetKeyCallback(window, (w, key, scancode, action, mods) -> {
            if (key >= 0 && key <= GLFW_KEY_LAST) {
                keys[key] = (action != GLFW_RELEASE);
            }
        });

        glfwSetCursorPosCallback(window, (w,x,y) -> {
            if (firstMouse) {
                lastX = x;
                lastY = y;
                firstMouse = false;

            }

            dx += x - lastX;
            dy += y - lastY;

            lastX = x;
            lastY = y;
        });

        glfwSetInputMode(window, GLFW_CURSOR, GLFW_CURSOR_DISABLED);

    }

    public boolean isDown(int key) {
        return keys[key];
    }

    public float mouseDX() {
        return (float) dx;
    }

    public float mouseDY() {
        return (float) dy;
    }

    public void endFrame() {
        dx = 0;
        dy = 0;
    }
}
