# ENGIJAR

A small 3D engine written from scratch in Java, using LWJGL (OpenGL 3.3) and JOML. It's still in early development, so expect bugs and missing features.

## Features

- Window, OpenGL context and game loop with a fixed 60 Hz update step
- Textured meshes, a built-in cube primitive and a Wavefront `.obj` loader
- Blinn-Phong lighting with one moving point light
- First-person fly camera with keyboard and mouse input
- Simple scene of entities, each with a position, rotation and scale
- Published as a library through JitPack

## Try the demo

**Windows:** download `ENGIJAR-Demo-windows.zip` from the [latest release](https://github.com/majcek210/engijar/releases/latest), extract it and run `ENGIJAR-Demo.exe`. Java comes bundled, so you don't need to install it.

**From source** (any OS, needs JDK 21):

```
git clone https://github.com/majcek210/engijar
cd engijar
./gradlew :demo:run
```

The demo shows a 10x10 grid of wooden cubes, some spinning, a monkey model and a light circling the scene.

| Key | Action |
|---|---|
| W A S D | Move |
| Mouse | Look around |
| Space / Left Shift | Up / down |
| Esc | Quit |

## Use it in your own project

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.majcek210.engijar:engine:v0.1.0'
    // plus LWJGL natives for your OS, see DOCS.md
}
```

Then implement `GameLogic` and pass it to `Engine`:

```java
new Engine("My game", 1280, 720, new MyGame()).run();
```

Installation details, the full API reference and the known limitations are in [DOCS.md](DOCS.md).

## Project structure

```
engine/   the engine library (published to JitPack)
demo/     example game that uses the engine
```

## Note for reviewers

The comments in the code are there to help me understand it, not signs of AI-written code (:

## AI usage

AI was not used to write the engine code. I used it to make a plan, because I didn't know much about 3D before starting. I also used it to write DOCS.md and to help set up the build and release workflows.