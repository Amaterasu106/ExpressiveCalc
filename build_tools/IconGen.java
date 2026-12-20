import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Generates a crisp 512x512 PNG matching the Material 3 Expressive adaptive launcher icon. */
public class IconGen {
    public static void main(String[] args) throws Exception {
        int size = 512;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Clip to rounded square (modern app store icon)
        Shape clip = new RoundRectangle2D.Float(0, 0, size, size, 118, 118);
        g.setClip(clip);

        // Background #6750A4
        g.setColor(new Color(0x6750A4));
        g.fillRect(0, 0, size, size);

        // Decorative tonal circles matching ic_launcher_bg.xml (scaled from 108dp viewport)
        float s = size / 108f;
        g.setColor(new Color(0x7B62BF));
        g.fill(new Ellipse2D.Float((84 - 30) * s, (24 - 30) * s, 60 * s, 60 * s));

        g.setColor(new Color(0x4F378B));
        g.fill(new Ellipse2D.Float((24 - 28) * s, (84 - 28) * s, 56 * s, 56 * s));

        // Re-scale inner glyph slightly so it sits gracefully inside 512x512
        g.translate(size * 0.5, size * 0.5);
        g.scale(1.18, 1.18);
        g.translate(-size * 0.5, -size * 0.5);

        // Top-left rounded square tile (+)
        g.setColor(new Color(0xEADDFF));
        g.fill(new RoundRectangle2D.Float(24 * s, 24 * s, 30 * s, 30 * s, 20 * s, 20 * s));
        g.setColor(new Color(0x21005D));
        g.fill(new RoundRectangle2D.Float(37.5f * s, 31 * s, 3 * s, 16 * s, 1.4f * s, 1.4f * s));
        g.fill(new RoundRectangle2D.Float(31 * s, 37.5f * s, 16 * s, 3 * s, 1.4f * s, 1.4f * s));

        // Top-right circle tile (-)
        g.setColor(new Color(0xE8DEF8));
        g.fill(new Ellipse2D.Float(56 * s, 24 * s, 30 * s, 30 * s));
        g.setColor(new Color(0x1D192B));
        g.fill(new RoundRectangle2D.Float(63 * s, 37.5f * s, 16 * s, 3 * s, 1.4f * s, 1.4f * s));

        // Bottom-left circle tile (x)
        g.setColor(new Color(0xE8DEF8));
        g.fill(new Ellipse2D.Float(24 * s, 56 * s, 30 * s, 30 * s));
        g.setColor(new Color(0x1D192B));
        Graphics2D gx = (Graphics2D) g.create();
        gx.translate(39 * s, 71 * s);
        gx.rotate(Math.toRadians(45));
        gx.fill(new RoundRectangle2D.Float(-8 * s, -1.5f * s, 16 * s, 3 * s, 1.4f * s, 1.4f * s));
        gx.fill(new RoundRectangle2D.Float(-1.5f * s, -8 * s, 3 * s, 16 * s, 1.4f * s, 1.4f * s));
        gx.dispose();

        // Bottom-right hero rounded square tile (=)
        g.setColor(new Color(0xFFD8E4));
        g.fill(new RoundRectangle2D.Float(56 * s, 56 * s, 30 * s, 30 * s, 20 * s, 20 * s));
        g.setColor(new Color(0x31111D));
        g.fill(new RoundRectangle2D.Float(63 * s, 66 * s, 16 * s, 3.2f * s, 1.4f * s, 1.4f * s));
        g.fill(new RoundRectangle2D.Float(63 * s, 73 * s, 16 * s, 3.2f * s, 1.4f * s, 1.4f * s));

        g.dispose();
        File out = new File(args[0]);
        out.getParentFile().mkdirs();
        ImageIO.write(img, "PNG", out);
        System.out.println("Wrote " + out.getAbsolutePath() + " (" + out.length() + " bytes)");
    }
}
