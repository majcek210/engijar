package engine.graphics;


public class Primitives {
    private Primitives() {};

    public static Mesh cube() {

        //got these from IDK where
        float[][][] faces = {
                //  normal N        axis U          axis V
                { { 0, 0,  1}, { 1, 0,  0}, {0, 1,  0} },   // front
                { { 0, 0, -1}, {-1, 0,  0}, {0, 1,  0} },   // back
                { { 1, 0,  0}, { 0, 0, -1}, {0, 1,  0} },   // right
                { {-1, 0,  0}, { 0, 0,  1}, {0, 1,  0} },   // left
                { { 0, 1,  0}, { 1, 0,  0}, {0, 0, -1} },   // top
                { { 0,-1,  0}, { 1, 0,  0}, {0, 0,  1} },   // bottom
        };

        float[][] corners = { {-1, -1}, {1, -1}, {1, 1}, {-1, 1} };

        float[] vertices = new float[ 6 * 4 * 8];
        int[] indices = new int[6 * 6];
        int v = 0, i = 0;

        for (int f = 0; f < 6; f++) {
            float[] n = faces[f][0], u = faces[f][1], w = faces[f][2];

            for (float[] c : corners) {
                for (int k = 0; k < 3; k++) vertices[v++] = 0.5f * (n[k] + c[0] * u[k] + c[1] * w[k]);

                vertices[v++] = (c[0] + 1) / 2;
                vertices[v++] = (c[1] + 1) / 2;

                for (int k = 0; k < 3; k++) vertices[v++] = n[k];

            }

            int base = f * 4;
            indices[i++] = base;     indices[i++] = base + 1; indices[i++] = base + 2;
            indices[i++] = base + 2; indices[i++] = base + 3; indices[i++] = base;
        }

        return new Mesh(vertices, indices);

    }
}
