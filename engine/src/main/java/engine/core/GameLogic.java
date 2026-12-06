package engine.core;


public interface GameLogic {
    void init(Engine engine);
    void input(Input input, float dt);
    void update(float dt);
    void cleanup();
}