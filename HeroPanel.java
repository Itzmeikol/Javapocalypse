import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * The big banner on the home screen: a dark navy panel with a curved edge and a headline on the left,
 * and a picture on the right. If a file named hero.jpg (or hero.png) sits next to the program, it is used as the
 * picture; otherwise a drawn illustration of the appointment queue is shown.
 */
public class HeroPanel extends JPanel {
    private static final int PAD = 52;
    private final JButton cta = new JButton("Book an Appointment");
    private final BufferedImage photo;

    public HeroPanel(Runnable onBook) {
        setLayout(null);
        setPreferredSize(new Dimension(1000, 310));
        cta.putClientProperty("style", "light");
        cta.addActionListener(e -> onBook.run());
        add(cta);
        photo = loadPhoto();
    }

    private static BufferedImage loadPhoto() {
        for (String name : new String[]{"hero.jpg", "hero.jpeg", "hero.png"}) {
            try {
                File f = new File(name);
                if (f.exists()) return ImageIO.read(f);
            } catch (Exception ignored) { }
        }
        return null;
    }

    private int leftWidth() { return (int) (getWidth() * 0.44); }

    @Override
    public void doLayout() {
        Dimension d = cta.getPreferredSize();
        cta.setBounds(PAD, getHeight() - d.height - 30, d.width, d.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        int w = getWidth(), h = getHeight(), lw = leftWidth();

        if (photo != null) paintPhoto(g2, w, h);
        else paintIllustration(g2, w, h, lw);

        paintLeftPanel(g2, h, lw);
        paintBadge(g2, lw + 66, h / 2.0 + 4);
        g2.dispose();
    }

    // ---------- left: dark panel with curved top-right corner ----------
    private void paintLeftPanel(Graphics2D g2, int h, int lw) {
        double rx = lw * 0.42, ry = h * 0.62;
        Path2D shape = new Path2D.Double();
        shape.moveTo(0, 0);
        shape.lineTo(lw - rx, 0);
        shape.curveTo(lw - rx * 0.45, 0, lw, ry * 0.45, lw, ry);
        shape.lineTo(lw, h);
        shape.lineTo(0, h);
        shape.closePath();
        g2.setColor(Theme.DEEP);
        g2.fill(shape);

        // small accent line above the headline
        g2.setColor(Theme.PRIMARY);
        g2.fillRect(PAD, 32, 38, 4);

        // headline: shrink the font until the longest line fits inside the dark panel
        String[] lines = {"Skip the wait.", "Book your visit", "in minutes."};
        int maxW = lw - PAD - 28;
        float size = 40f;
        Font f;
        FontMetrics fm;
        do {
            f = Theme.font(Font.BOLD, size);
            fm = g2.getFontMetrics(f);
            int widest = 0;
            for (String s : lines) widest = Math.max(widest, fm.stringWidth(s));
            if (widest <= maxW) break;
            size -= 1f;
        } while (size > 20f);
        g2.setFont(f);
        g2.setColor(Color.WHITE);
        int y = 52 + fm.getAscent();
        int step = fm.getHeight();
        for (String s : lines) {
            g2.drawString(s, PAD, y);
            y += step;
        }

        g2.setFont(Theme.font(Font.PLAIN, 13f));
        g2.setColor(new Color(0xD6E8F7));
        g2.drawString("Clinic Q keeps every appointment organized.", PAD, y - step + 28);
    }

    // ---------- hexagon badge ----------
    private void paintBadge(Graphics2D g2, double cx, double cy) {
        double r = 54;
        Path2D hex = hexagon(cx, cy, r);
        for (int i = 9; i >= 1; i--) {      // soft shadow in the shape of the hexagon
            g2.setColor(new Color(11, 60, 93, 7));
            g2.fill(hexagon(cx, cy + 5, r + i));
        }
        g2.setPaint(new GradientPaint(0, (float) (cy - r), new Color(0x3A9BE6), 0, (float) (cy + r), Theme.DEEP));
        g2.fill(hex);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(hex);
        g2.setColor(new Color(255, 255, 255, 90));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(hexagon(cx, cy, r - 7));

        center(g2, "CLINIC Q", Theme.font(Font.BOLD, 8f), Theme.MINT, cx, cy - 22);
        center(g2, "ZERO", Theme.font(Font.BOLD, 12f), Color.WHITE, cx, cy - 6);
        center(g2, "DOUBLE", Theme.font(Font.BOLD, 17f), Color.WHITE, cx, cy + 12);
        center(g2, "BOOKINGS", Theme.font(Font.BOLD, 10f), Color.WHITE, cx, cy + 27);
    }

    private static Path2D hexagon(double cx, double cy, double r) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(-90 + i * 60);
            double px = cx + r * Math.cos(a), py = cy + r * Math.sin(a);
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }

    private static void center(Graphics2D g2, String s, Font f, Color c, double cx, double baseline) {
        g2.setFont(f);
        g2.setColor(c);
        g2.drawString(s, (float) (cx - g2.getFontMetrics().stringWidth(s) / 2.0), (float) baseline);
    }

    // ---------- right side: optional photo ----------
    private void paintPhoto(Graphics2D g2, int w, int h) {
        double scale = Math.max((double) w / photo.getWidth(), (double) h / photo.getHeight());
        int dw = (int) (photo.getWidth() * scale), dh = (int) (photo.getHeight() * scale);
        g2.drawImage(photo, w - dw, (h - dh) / 2, dw, dh, null);
        paintSwoosh(g2, w, h);
    }

    // ---------- right side: drawn illustration ----------
    private void paintIllustration(Graphics2D g2, int w, int h, int lw) {
        g2.setPaint(new GradientPaint(0, 0, new Color(0xF0F7FD), w, h, new Color(0xCDE2F5)));
        g2.fillRect(0, 0, w, h);
        // soft shapes, like a blurred clinic window
        g2.setColor(new Color(255, 255, 255, 120));
        g2.fill(new RoundRectangle2D.Double(w * 0.60, 18, w * 0.18, h * 0.55, 26, 26));
        g2.fill(new RoundRectangle2D.Double(w * 0.80, 40, w * 0.12, h * 0.40, 26, 26));
        g2.setColor(new Color(255, 255, 255, 90));
        g2.fill(new Ellipse2D.Double(w * 0.72, h * 0.55, 200, 200));

        paintSwoosh(g2, w, h);

        // appointment queue card
        int cardW = Math.min(310, w - lw - 190);
        int cardX = lw + 128;
        int cardY = 46, cardH = 214;
        if (cardW < 220) return;
        Theme.shadow(g2, cardX, cardY, cardW, cardH, 24);
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 24, 24));
        Area header = new Area(new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 24, 24));
        header.intersect(new Area(new Rectangle2D.Double(cardX, cardY, cardW, 44)));
        g2.setColor(Theme.PRIMARY);
        g2.fill(header);
        g2.setFont(Theme.font(Font.BOLD, 14f));
        g2.setColor(Color.WHITE);
        g2.drawString("Today's Queue", cardX + 20, cardY + 28);

        for (int i = 0; i < 3; i++) {
            int ry = cardY + 62 + i * 49;
            g2.setColor(i == 0 ? Theme.PRIMARY : new Color(0xB7D3EC));
            g2.fill(new Ellipse2D.Double(cardX + 18, ry, 30, 30));
            g2.setFont(Theme.font(Font.BOLD, 13f));
            g2.setColor(Color.WHITE);
            String n = String.valueOf(i + 1);
            g2.drawString(n, cardX + 33 - g2.getFontMetrics().stringWidth(n) / 2, ry + 20);
            g2.setColor(new Color(0xC8D9EA));
            g2.fill(new RoundRectangle2D.Double(cardX + 62, ry + 5, 96 - i * 12, 8, 8, 8));
            g2.setColor(new Color(0xE2ECF6));
            g2.fill(new RoundRectangle2D.Double(cardX + 62, ry + 18, 62, 6, 6, 6));
            // status pill
            g2.setColor(i == 0 ? Theme.SKY : new Color(0xF0F5FA));
            g2.fill(new RoundRectangle2D.Double(cardX + cardW - 76, ry + 4, 58, 22, 22, 22));
            g2.setFont(Theme.font(Font.BOLD, 11f));
            g2.setColor(i == 0 ? Theme.PRIMARY_DARK : Theme.MUTED);
            String s = i == 0 ? "Next" : "Waiting";
            g2.drawString(s, cardX + cardW - 47 - g2.getFontMetrics().stringWidth(s) / 2, ry + 19);
        }
    }

    /** The two curved blue and green bands in the lower right corner. */
    private void paintSwoosh(Graphics2D g2, int w, int h) {
        Shape oldClip = g2.getClip();
        g2.clipRect(0, 0, w, h);
        double cx = w + 30, cy = h + 70;
        for (double[] band : new double[][]{{176, 15}, {142, 7}}) {
            Ellipse2D arc = new Ellipse2D.Double(cx - band[0], cy - band[0], band[0] * 2, band[0] * 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke((float) band[1] + 8, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            g2.draw(arc);
            g2.setColor(band[1] > 10 ? new Color(0x2A86D6) : Theme.GREEN);
            g2.setStroke(new BasicStroke((float) band[1], BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            g2.draw(arc);
        }
        g2.setClip(oldClip);
    }
}
