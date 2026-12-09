package game;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

// Loads textures/<name>.png once and caches them scaled to the size they are drawn at
public final class Textures {

    private static final Map<String, BufferedImage> originals = new HashMap<>();
    private static final Map<String, BufferedImage> scaled = new HashMap<>();

    private Textures() {}

    // Draws the texture inside the given box. Returns false when the texture
    // is not available, so the caller can draw its fallback shape instead.
    public static boolean draw(Graphics g, String name, int x, int y, int w, int h) {

        BufferedImage img = get(name, w, h);

        if (img == null) {
            return false;
        }

        g.drawImage(img, x, y, null);
        return true;
    }

    private static BufferedImage get(String name, int w, int h) {

        String key = name + ":" + w + "x" + h;
        BufferedImage cached = scaled.get(key);

        if (cached != null) {
            return cached;
        }

        BufferedImage original = load(name);

        if (original == null) {
            return null;
        }

        BufferedImage result = scale(original, w, h);
        scaled.put(key, result);
        return result;
    }

    private static BufferedImage load(String name) {

        if (originals.containsKey(name)) {
            return originals.get(name);   // may be null if it was missing before
        }

        BufferedImage img = null;
        InputStream in = Resources.open("textures/" + name + ".png");

        if (in != null) {
            try (InputStream stream = in) {
                img = ImageIO.read(stream);
            } catch (IOException e) {
                img = null;
            }
        }

        if (img == null) {
            System.err.println("[Textures] textures/" + name + ".png not found - using fallback shape");
        }

        originals.put(name, img);
        return img;
    }

    private static BufferedImage scale(BufferedImage src, int w, int h) {

        // Small pixel-art sprites stay crisp; big images are smoothed
        if (src.getWidth() <= 64 && src.getHeight() <= 64) {
            return resize(src, w, h, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        }

        BufferedImage current = src;
        int cw = src.getWidth();
        int ch = src.getHeight();

        // Halve step by step so large images don't look jagged
        while (cw / 2 >= w && ch / 2 >= h) {
            cw /= 2;
            ch /= 2;
            current = resize(current, cw, ch, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }

        return resize(current, w, h, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }

    private static BufferedImage resize(BufferedImage src, int w, int h, Object hint) {

        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, hint);
        g2.drawImage(src, 0, 0, w, h, null);
        g2.dispose();

        return out;
    }
}
