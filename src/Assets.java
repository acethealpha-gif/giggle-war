import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Loads your PNGs from the "assets" folder. Everything is OPTIONAL: if a file is missing
 * the game draws a placeholder, so you can drop your sprites in one by one.
 *
 *   assets/stage.png                      the battlefield
 *   assets/heroes/<id>_idle.png           id = kyou, porca, domiia, tomacat, khunoo
 *   assets/heroes/<id>_select.png         (optional picture for the hero-select screen, falls back to idle)
 *   assets/heroes/<id>_hurt.png
 *   assets/heroes/<id>_ko.png
 *   assets/heroes/khunoo_attack.png       (optional attack pose)
 *   assets/heroes/kyou_levitate.png       (kyou's ultimate pose)
 *   assets/fx/whale.png, kyou_sword.png, holy_sword.png, tomato.png, spear.png   (optional effects)
 */
public final class Assets {
    private Assets() {}

    private static final Map<String, BufferedImage> cache = new HashMap<>();
    private static final Map<BufferedImage, BufferedImage> whites = new IdentityHashMap<>();
    private static final File root = findRoot();

    private static File findRoot() {
        String[] candidates = {"assets", "../assets", "giggle-war/assets"};
        for (String c : candidates) {
            File f = new File(c);
            if (f.isDirectory()) return f;
        }
        return new File("assets");
    }

    public static File root() { return root; }

    /** name without extension, e.g. "heroes/porca_idle". Returns null if the file does not exist. */
    public static BufferedImage get(String name) {
        if (cache.containsKey(name)) return cache.get(name);
        BufferedImage img = null;
        for (String ext : new String[]{".png", ".PNG", ".jpg", ".jpeg", ".gif"}) {
            File f = new File(root, name + ext);
            if (f.isFile()) {
                try { img = ImageIO.read(f); } catch (Exception ex) { System.out.println("Could not read " + f + ": " + ex); }
                if (img != null) break;
            }
        }
        if (img != null) img = prepare(img);
        cache.put(name, img);
        return img;
    }

    public static BufferedImage hero(String id, String pose) { return get("heroes/" + id + "_" + pose); }
    public static BufferedImage fx(String name) { return get("fx/" + name); }
    public static BufferedImage stage() { return get("stage"); }

    /** Trim transparent edges (so feet touch the ground line) and shrink huge images. */
    private static BufferedImage prepare(BufferedImage src) {
        BufferedImage img = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        int w = img.getWidth(), h = img.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if ((img.getRGB(x, y) >>> 24) > 24) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
        if (maxX >= minX && maxY >= minY && (maxX - minX + 1 < w || maxY - minY + 1 < h))
            img = img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
        return shrink(img, 800);
    }

    private static BufferedImage shrink(BufferedImage img, int maxSide) {
        while (Math.max(img.getWidth(), img.getHeight()) > maxSide * 2) img = scale(img, img.getWidth() / 2, img.getHeight() / 2);
        int big = Math.max(img.getWidth(), img.getHeight());
        if (big > maxSide) {
            double k = (double) maxSide / big;
            img = scale(img, Math.max(1, (int) (img.getWidth() * k)), Math.max(1, (int) (img.getHeight() * k)));
        }
        return img;
    }

    private static BufferedImage scale(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    /** All-white copy with the same shape (used for the hit flash). */
    public static BufferedImage white(BufferedImage img) {
        BufferedImage w = whites.get(img);
        if (w != null) return w;
        w = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++) {
                int a = img.getRGB(x, y) >>> 24;
                w.setRGB(x, y, (a << 24) | 0xFFFFFF);
            }
        whites.put(img, w);
        return w;
    }
}
