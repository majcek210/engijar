# ENGIJAR Documentation

This document describes how the engine is structured and how to build a game on top of it. For setup and project info, see `README.md`.

This documentation is temporary and may be moved in the future. Contents of this file were written by AI.

## Contents

1. [Requirements](#requirements)
2. [Installation](#installation)
3. [Project layout](#project-layout)
4. [Quick start](#quick-start)
5. [Game loop](#game-loop)
6. [API reference](#api-reference)
   - [engine.core](#enginecore)
   - [engine.scene](#enginescene)
   - [engine.graphics](#enginegraphics)
   - [engine.io](#engineio)
7. [Rendering and shaders](#rendering-and-shaders)
8. [Coordinate system and conventions](#coordinate-system-and-conventions)
9. [Assets and paths](#assets-and-paths)
10. [Known limitations](#known-limitations)

---

## Requirements

| Dependency | Version | Notes |
|---|---|---|
| Java | 21 | Set through the Gradle toolchain. `Math.clamp` in `Camera` needs 21+. |
| LWJGL | 3.4.3 | Modules: core, GLFW, OpenGL, STB |
| JOML | 1.10.8 | Vectors, matrices, quaternions |
| OpenGL | 3.3 core profile | Requested with forward compatibility enabled |

## Installation

ENGIJAR is published through [JitPack](https://jitpack.io/#majcek210/engijar).

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

def natives = 'natives-windows' // or natives-linux, natives-macos, natives-macos-arm64

dependencies {
    implementation 'com.github.majcek210.engijar:engine:v0.1.0'

    implementation platform('org.lwjgl:lwjgl-bom:3.4.3')
    runtimeOnly "org.lwjgl:lwjgl::$natives"
    runtimeOnly "org.lwjgl:lwjgl-glfw::$natives"
    runtimeOnly "org.lwjgl:lwjgl-opengl::$natives"
    runtimeOnly "org.lwjgl:lwjgl-stb::$natives"
}

java { toolchain { languageVersion = JavaLanguageVersion.of(21) } }
```

Replace `v0.1.0` with the release tag you want. LWJGL and JOML come with the engine. Only the native libraries have to be added, because they depend on your OS. On macOS, also run with the JVM flag `-XstartOnFirstThread`.

To try the demo instead, clone the repo and run:

```
./gradlew :demo:run
```

## Project layout

```
engine/                     The library, published to JitPack
  src/main/java/engine/
    core/                   Engine, Window, Input, GameLogic
    graphics/               Renderer, ShaderProgram, Mesh, Texture, Camera, Primitives
    scene/                  Scene, Entity
    io/                     ObjLoader, Resources
  src/main/resources/
    shaders/                scene.vert, scene.frag
demo/                       Example game, not published
  src/main/java/game/       Main, MyGame
  assets/
    textures/               wood.png
    models/                 monkey.obj
```

The `engine` module is the engine. The `demo` module is an example game that depends on it and picks the right natives for the OS it runs on.

## Quick start

A game is a class that implements `GameLogic`. Pass it to an `Engine` and call `run()`.

```java
public class Main {
    public static void main(String[] args) {
        new Engine("My game", 1280, 720, new MyGame()).run();
    }
}
```

A minimal game that shows one textured cube:

```java
public class MyGame implements GameLogic {
    private Mesh cube;
    private Texture wood;

    @Override
    public void init(Engine engine) {
        cube = Primitives.cube();
        wood = new Texture("assets/textures/wood.png");

        Entity box = new Entity(cube, wood);
        box.pos.set(0, 0, -2);
        engine.getScene().add(box);
    }

    @Override
    public void input(Input input, float dt) { }

    @Override
    public void update(float dt) { }

    @Override
    public void cleanup() {
        cube.cleanup();
        wood.cleanup();
    }
}
```

`init` runs after the OpenGL context exists, so this is the earliest point where meshes, textures and shaders can be created. Creating them in the game's constructor will fail.

## Game loop

`Engine.run()` does the following:

1. Creates the window and the OpenGL context (`Window.init`).
2. Creates `Input` (this also captures the mouse cursor) and `Renderer` (this compiles the scene shaders).
3. Calls `game.init(engine)`.
4. Loops until the window should close:
   - Measures frame time, capped at 0.25 s so a long stall does not cause a burst of updates.
   - Calls `game.input(input, frameTime)` once per frame, then resets mouse deltas.
   - Calls `game.update(1/60)` zero or more times, using a fixed timestep accumulator.
   - Renders the scene and swaps buffers. VSync is on.
5. Calls `game.cleanup()`, then cleans up the renderer and window.

### Variable vs fixed time

| Callback | How often | `dt` |
|---|---|---|
| `input` | Once per rendered frame | Real frame time (variable) |
| `update` | 60 times per second on average | Always `1/60` |

Put camera movement and anything tied to mouse input in `input`, since mouse deltas are collected per frame. Put game logic, animation and physics in `update` so they behave the same at any frame rate.

Rendering does not interpolate between updates. At frame rates far above 60 Hz, objects moved in `update` advance in 60 Hz steps.

---

## API reference

### engine.core

#### `Engine`

Owns the window, the main loop and the scene.

| Member | Description |
|---|---|
| `Engine(String title, int width, int height, GameLogic game)` | Stores settings. The window is not created until `run()`. |
| `void run()` | Starts the engine and blocks until the window closes. |
| `void stop()` | Asks the window to close. The current frame finishes, then cleanup runs. |
| `Scene getScene()` | The single scene that gets rendered. |
| `Window getWindow()` | The window. |

#### `GameLogic`

Interface your game implements.

| Method | Description |
|---|---|
| `void init(Engine engine)` | Called once after the GL context is ready. Load assets and build the scene here. |
| `void input(Input input, float dt)` | Called once per frame with the real frame time. |
| `void update(float dt)` | Called at a fixed 60 Hz with `dt = 1/60`. |
| `void cleanup()` | Called once before shutdown. Free meshes and textures you created. |

#### `Input`

Keyboard and mouse state. The cursor is hidden and locked to the window (`GLFW_CURSOR_DISABLED`) as soon as `Input` is created.

| Member | Description |
|---|---|
| `boolean isDown(int key)` | `true` while the key is held. Use GLFW key constants, for example `GLFW_KEY_W`. Key repeat counts as held. |
| `float mouseDX()` | Horizontal mouse movement since the last frame, in pixels. Positive is right. |
| `float mouseDY()` | Vertical mouse movement since the last frame, in pixels. Positive is down. |
| `void endFrame()` | Resets mouse deltas. The engine calls this after `input`; you do not need to. |

There is no "pressed this frame" helper. To act once per key press, track the previous state yourself:

```java
private boolean wasDown;

public void input(Input input, float dt) {
    boolean down = input.isDown(GLFW_KEY_F);
    if (down && !wasDown) toggleSomething();
    wasDown = down;
}
```

Mouse buttons and scroll are not handled.

#### `Window`

GLFW window wrapper. Usually you only need the getters.

| Member | Description |
|---|---|
| `int getWidth()`, `int getHeight()` | Current framebuffer size, updated on resize. |
| `boolean isResized()` | `true` after a resize until the renderer updates the viewport. |
| `void clearResized()` | Clears the resize flag. Called by the renderer. |
| `long getHandle()` | Raw GLFW handle, for calling GLFW functions directly. |

`init`, `update`, `shouldClose` and `cleanup` are called by `Engine`.

### engine.scene

#### `Scene`

Holds what gets drawn: entities, one camera and one light.

| Member | Description |
|---|---|
| `void add(Entity entity)` | Adds an entity. Entities are drawn in the order they were added. |
| `List<Entity> getEntities()` | The live entity list. Removing from it removes the entity from rendering. |
| `Camera getCamera()` | The scene camera. |
| `Vector3f lightPos` | World position of the point light. Default `(5, 5, 5)`. |
| `Vector3f lightColor` | Light color, RGB from 0 to 1. Default white. |

Remove an entity with `scene.getEntities().remove(entity)`. Do not do this while iterating the list.

#### `Entity`

A mesh with a texture and a transform. Several entities can share one `Mesh` and one `Texture`, which is how the demo draws 100 cubes from a single mesh.

| Member | Description |
|---|---|
| `Entity(Mesh mesh, Texture texture)` | Both are required. A `null` texture crashes the renderer. |
| `Vector3f pos` | World position. |
| `Quaternionf rotation` | Orientation. Use JOML methods such as `rotateY(angle)` or `rotationXYZ(x, y, z)`. Angles are radians. |
| `float scale` | Uniform scale. Default `1`. |
| `Matrix4f getModelMatrix()` | Builds translate, rotate, scale into a reused matrix. |
| `Mesh getMesh()`, `Texture getTexture()` | Getters. |

Examples:

```java
entity.pos.set(1, 0, -3);
entity.rotation.rotateY(dt);                 // spin around Y, relative
entity.rotation.rotationXYZ(0, (float) Math.PI, 0); // set absolute rotation
entity.scale = 0.5f;
```

### engine.graphics

#### `Camera`

First-person camera. Yaw and pitch are in radians.

| Member | Description |
|---|---|
| `Vector3f position` | World position. Default `(0, 0, 3)`. |
| `float yaw` | Rotation around the Y axis. |
| `float pitch` | Up/down rotation, clamped to plus or minus 89 degrees by `rotate`. |
| `void move(float forward, float right, float up)` | Moves relative to yaw. Forward and right stay on the horizontal plane, so looking up or down does not change height. `up` is world Y. |
| `void rotate(float dYaw, float dPitch)` | Adds to yaw and pitch and clamps pitch. |
| `Matrix4f getView()` | View matrix used by the renderer. |

Setting `pitch` directly skips the clamp.

Typical fly camera, as used in the demo:

```java
float speed = 4f * dt;
camera.move(fwd * speed, right * speed, up * speed);
camera.rotate(input.mouseDX() * 0.002f, input.mouseDY() * 0.002f);
```

#### `Mesh`

GPU geometry: one VAO, one vertex buffer, one index buffer.

| Member | Description |
|---|---|
| `Mesh(float[] vertices, int[] indices)` | Uploads the data. Must be called after the GL context exists. |
| `void draw()` | Draws indexed triangles. |
| `void cleanup()` | Deletes the GL buffers. |

Vertex layout is fixed at 8 floats per vertex:

| Attribute location | Data | Floats | Offset |
|---|---|---|---|
| 0 | Position (x, y, z) | 3 | 0 |
| 1 | UV (u, v) | 2 | 3 |
| 2 | Normal (x, y, z) | 3 | 5 |

Indices are triangles, three per face. Triangles must be wound counter-clockwise when seen from the front, because back-face culling is on.

Building a mesh by hand, a single quad facing +Z:

```java
float[] v = {
    // x     y     z     u  v    nx ny nz
    -0.5f, -0.5f, 0f,   0, 0,   0, 0, 1,
     0.5f, -0.5f, 0f,   1, 0,   0, 0, 1,
     0.5f,  0.5f, 0f,   1, 1,   0, 0, 1,
    -0.5f,  0.5f, 0f,   0, 1,   0, 0, 1,
};
int[] i = { 0, 1, 2,  2, 3, 0 };
Mesh quad = new Mesh(v, i);
```

#### `Primitives`

| Method | Description |
|---|---|
| `static Mesh cube()` | A 1x1x1 cube centered on the origin. 24 vertices (4 per face, so each face has flat normals) and 12 triangles. Each face maps the full texture, UV 0 to 1. |

Each call creates a new mesh on the GPU. Create one cube and share it between entities.

#### `Texture`

2D texture loaded with STB.

| Member | Description |
|---|---|
| `Texture(String path)` | Loads an image from a file path (see [Assets and paths](#assets-and-paths)). Supports formats STB reads, such as PNG, JPG, BMP, TGA. |
| `void bind(int unit)` | Binds to texture unit `unit`. |
| `void cleanup()` | Deletes the texture. |

Details:

- Images are converted to RGBA8 and flipped vertically on load, so UV `(0, 0)` is the bottom-left of the image, matching OBJ files.
- Mipmaps are generated. Filtering is trilinear when minified and linear when magnified.
- Wrap mode is the OpenGL default, `GL_REPEAT`, so UVs above 1 tile the texture.
- A failed load throws `RuntimeException` with the path.

#### `ShaderProgram`

Compiles and links a vertex and fragment shader.

| Member | Description |
|---|---|
| `ShaderProgram(String vertexPath, String fragmentPath)` | Paths are classpath resources, for example `/shaders/scene.vert`. Compile or link errors throw with the GL info log. |
| `void bind()`, `void unbind()` | Use or stop using the program. |
| `setUniform(String, Matrix4f)` | `mat4` |
| `setUniform(String, Vector3f)` | `vec3` |
| `setUniform(String, float, float, float)` | `vec3` from components |
| `setUniform(String, float)` | `float` |
| `setUniform(String, int)` | `int` or `sampler2D` unit |
| `void cleanup()` | Deletes the program. |

Uniform locations are cached after the first lookup. If a uniform name is not found (a typo, or the GLSL compiler removed it because it was unused), a warning prints to stderr once and the call does nothing.

#### `Renderer`

Created by the engine. Draws the scene each frame. You do not call it directly. See [Rendering and shaders](#rendering-and-shaders).

### engine.io

#### `ObjLoader`

| Method | Description |
|---|---|
| `static Mesh load(String path)` | Loads a Wavefront `.obj` file from a file path and returns a mesh. Prints vertex and triangle counts to stdout. |

Supported:

- `v`, `vt`, `vn` lines.
- `f` lines in the forms `v`, `v/vt`, `v//vn` and `v/vt/vn`.
- Faces with more than three corners, split into a triangle fan. This is correct for convex polygons only.
- Shared corners are deduplicated, so identical `v/vt/vn` combinations reuse one vertex.

Defaults when data is missing: UV `(0, 0)`, normal `(0, 1, 0)`. A model without normals will be lit as if every surface faces up, so export with normals.

Ignored: `mtllib`, `usemtl`, `o`, `g`, `s` and comments. Materials are not loaded; assign a texture through `Entity`.

Not supported: negative (relative) indices. They throw an exception.

Exporting from Blender: enable UVs and normals, and enable "Triangulated Mesh" if the model has concave faces.

#### `Resources`

| Method | Description |
|---|---|
| `static String readText(String path)` | Reads a classpath resource as UTF-8 text. Throws `RuntimeException` if not found. |

---

## Rendering and shaders

Each frame the renderer:

1. Updates the viewport if the window was resized.
2. Clears color and depth. Clear color is `(0.1, 0.12, 0.15)`.
3. Binds the scene shader and sets the per-frame uniforms.
4. For each entity, binds its texture to unit 0, sets `uModel` and draws its mesh.

GL state: depth test on, back-face culling on.

Projection: perspective, 70 degree vertical FOV, near plane 0.01, far plane 1000, aspect from the current window size.

### Uniforms

| Uniform | Type | Set from |
|---|---|---|
| `uProjection` | `mat4` | Renderer projection |
| `uView` | `mat4` | `Camera.getView()` |
| `uModel` | `mat4` | `Entity.getModelMatrix()` |
| `uTexture` | `sampler2D` | Unit 0 |
| `uLightPos` | `vec3` | `Scene.lightPos` |
| `uLightColor` | `vec3` | `Scene.lightColor` |
| `uCameraPos` | `vec3` | `Camera.position` |

### Lighting model

`scene.frag` uses Blinn-Phong with one point light:

```
color = (ambient + diffuse) * textureColor * lightColor
      + specular * 0.4 * lightColor
```

| Term | Value |
|---|---|
| Ambient | Constant `0.12` |
| Diffuse | `max(dot(N, L), 0)` |
| Specular | `pow(max(dot(N, H), 0), 32)` with the half vector `H` |

There is no distance falloff, so the light is equally bright at any range. There are no shadows. Normals are transformed with the inverse transpose of the model matrix, so non-uniform scaling would still light correctly if it is added later.

### Editing the shaders

The shaders live in `engine/src/main/resources/shaders/` and are read from the classpath when the renderer starts, so changes need a rebuild (`./gradlew :demo:run` does this). If you add a uniform, set it in `Renderer.render` with `shader.setUniform`. If you change the vertex inputs, also change the attribute setup in `Mesh`.

---

## Coordinate system and conventions

- Right-handed coordinates, as in OpenGL: +X right, +Y up, -Z forward.
- With `yaw = 0` the camera looks down -Z. Positive yaw turns right, positive pitch looks down.
- All angles are radians. Use `Math.toRadians` to convert.
- Units are arbitrary. The default cube is 1 unit wide, and the demo moves the camera at 4 units per second.

## Assets and paths

The engine reads two kinds of path, and they are not resolved the same way.

| Used by | Path type | Resolved from |
|---|---|---|
| `ShaderProgram`, `Resources` | Classpath, starts with `/` | `src/main/resources`, or inside the engine jar |
| `Texture`, `ObjLoader` | File system | The process working directory |

The engine's shaders ship inside the engine jar, so library users get them automatically.

Your game's textures and models are loaded from the working directory. `./gradlew :demo:run` starts in `demo/`, so `"assets/textures/wood.png"` works there. Gradle's `run` task in your own project starts in that project's folder, so keeping an `assets/` folder next to your `build.gradle` works the same way. If you run a built jar from somewhere else, put your assets folder next to where you start it, or pass absolute paths.

## Known limitations

- One scene, one camera, one point light, one shader for everything.
- One texture per entity. No materials, normal maps or per-entity color.
- No transparency or sorting. Entities draw in insertion order.
- No frustum culling. Every entity is drawn every frame.
- Each entity is a separate draw call. Thousands of entities will be slow.
- Uniform scale only on `Entity`.
- The engine does not track GPU resources. Meshes and textures you create must be freed in `GameLogic.cleanup`.
- `Input.isDown` does not check bounds. Passing a negative value such as `GLFW_KEY_UNKNOWN` (-1) throws.
- Only keyboard and mouse movement are handled. No mouse buttons, scroll or gamepads, and there is no way to release the cursor without calling GLFW on `window.getHandle()`.
- Natives are not included in the engine dependency and must be added per OS (see [Installation](#installation)).