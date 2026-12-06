package game;

import engine.core.Engine;

public class Main {
    public static void main(String[] args) {
        Engine engine = new Engine("Demo game for engine", 1280, 720, new MyGame());
        engine.run();
    }
}