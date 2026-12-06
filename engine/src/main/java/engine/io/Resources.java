package engine.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Resources {
    public static String readText(String path) {
        try(InputStream in = Resources.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new RuntimeException("Error for path: " + path + ", error: ");
            }

            byte[] bytes = in.readAllBytes();

            return new String(bytes, StandardCharsets.UTF_8);


        } catch(IOException e) {
            throw new IllegalArgumentException(e);
        }


    };
}