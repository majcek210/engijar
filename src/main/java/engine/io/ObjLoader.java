package engine.io;

import engine.graphics.Mesh;

import javax.print.attribute.HashPrintJobAttributeSet;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjLoader {
    private ObjLoader() {}

    public static Mesh load(String path) {
        List<String> lines;

        try {
            lines = Files.readAllLines(Path.of(path));
        } catch (IOException e) {
            throw new UncheckedIOException("Model at path: " + path + " failed to load.", e);
        }

        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();


        List<Float> vData = new ArrayList<>();
        List<Integer> indicies = new ArrayList<>();
        Map<String, Integer> known = new HashMap<>();

        for (String line : lines) {
            String[] parts = line.trim().split("\\s+"); //regex

            switch (parts[0]) {
                case "v" -> positions.add(new float[]{num(parts[1]), num(parts[2]), num(parts[3])});
                case "vt" -> uvs.add(new float[]{num(parts[1]), num(parts[2])});
                case "vn" -> normals.add(new float[]{num(parts[1]), num(parts[2]), num(parts[3])});
                case "f" -> {
                    int[] face = new int[parts.length - 1];
                    for (int i = 1; i < parts.length; i++) {
                        String corner = parts[i];
                        Integer index = known.get(corner);

                        if (index == null) {
                            String[] ids = corner.split("/");

                            float[] p = positions.get(Integer.parseInt(ids[0]) - 1);
                            float[] t = (ids.length > 1 && !ids[1].isEmpty())
                                    ? uvs.get(Integer.parseInt(ids[1]) - 1)
                                    : new float[]{0, 0};
                            float[] n = (ids.length > 2)
                                    ? normals.get(Integer.parseInt(ids[2]) - 1)
                                    : new float[]{0, 1, 0};

                            for (float x : p) vData.add(x);
                            for (float x : t) vData.add(x);
                            for (float x : n) vData.add(x);

                            index = vData.size() / 8 - 1;
                            known.put(corner, index);
                        }
                        face[i - 1] = index;
                    }

                    for (int i = 1; i + 1 < face.length; i++) {
                        indicies.add(face[0]);
                        indicies.add(face[i]);
                        indicies.add(face[i + 1]);
                    }
                }

                default -> {
                }
            }
        }
        float[] verticies = new float[vData.size()];
        for (int i = 0; i < verticies.length; i++) verticies[i] = vData.get(i);
        int[] indexArray = indicies.stream().mapToInt(Integer::intValue).toArray();
        System.out.println("Loaded " + path + ": " + (verticies.length / 8) + " vertices, "
                + (indexArray.length / 3) + " triangles");
        return new Mesh(verticies, indexArray);
    }
    private static float num(String s) { return Float.parseFloat(s); }
}
