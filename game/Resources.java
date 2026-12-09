package game;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

// Finds asset files (textures, audio) on the classpath or in a "res" folder
final class Resources {

    private Resources() {}

    // path example: "textures/dirt.png". Returns null when the file is not found.
    static InputStream open(String path) {

        InputStream in = Resources.class.getResourceAsStream("/" + path);
        if (in != null) {
            return in;
        }

        in = Resources.class.getResourceAsStream("/res/" + path);
        if (in != null) {
            return in;
        }

        String[] folders = { "res/", "" };

        for (String folder : folders) {
            File file = new File(folder + path);
            if (file.isFile()) {
                try {
                    return new FileInputStream(file);
                } catch (IOException e) {
                    // try the next location
                }
            }
        }

        return null;
    }
}
