import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Simple vector icons drawn with Java2D on a 32 x 32 grid, so no image files are needed. */
public final class Icons {
    private Icons() { }

    private abstract static class Base implements Icon {
        final int size;
        final Color color;

        Base(int size, Color color) { this.size = size; this.color = color; }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(size / 32.0, size / 32.0);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2);
            g2.dispose();
        }

        abstract void draw(Graphics2D g2);
    }

    /** Head and shoulders. */
    private static void person(Graphics2D g2, double dx, double scale) {
        AffineTransform old = g2.getTransform();
        g2.translate(dx, 0);
        g2.scale(scale, scale);
        g2.fill(new Ellipse2D.Double(9.5, 3, 13, 13));
        Shape clip = g2.getClip();
        g2.clip(new Rectangle2D.Double(0, 0, 32, 29));
        g2.fill(new RoundRectangle2D.Double(3, 18, 26, 18, 18, 18));
        g2.setClip(clip);
        g2.setTransform(old);
    }

    /** Registered patient: person with a small plus badge. */
    public static Icon userPlus(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                person(g2, 0, 0.9);
                g2.setColor(Color.WHITE);
                g2.fill(new Ellipse2D.Double(17, 1, 15, 15));
                g2.setColor(color);
                g2.fill(new Ellipse2D.Double(19, 3, 11, 11));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(24.5, 5.8, 24.5, 11.2));
                g2.draw(new Line2D.Double(21.8, 8.5, 27.2, 8.5));
            }
        };
    }

    /** Doctor: person with a white cross on the chest. */
    public static Icon doctor(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                person(g2, 0, 1);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(16, 20.5, 16, 26.5));
                g2.draw(new Line2D.Double(13, 23.5, 19, 23.5));
            }
        };
    }

    /** Clinic staff: person with a badge line. */
    public static Icon staff(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                person(g2, 0, 1);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(12, 24, 20, 24));
            }
        };
    }

    public static Icon calendar(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                g2.draw(new RoundRectangle2D.Double(4, 6, 24, 22, 6, 6));
                Shape clip = g2.getClip();
                g2.clip(new RoundRectangle2D.Double(4, 6, 24, 22, 6, 6));
                g2.fill(new Rectangle2D.Double(4, 6, 24, 7));
                g2.setClip(clip);
                g2.draw(new Line2D.Double(11, 3, 11, 9));
                g2.draw(new Line2D.Double(21, 3, 21, 9));
                g2.draw(new Path2D.Double() {{
                    moveTo(10.5, 20); lineTo(14.5, 24); lineTo(21.5, 16.5);
                }});
            }
        };
    }

    public static Icon clipboard(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                g2.draw(new RoundRectangle2D.Double(6, 6, 20, 23, 5, 5));
                g2.fill(new RoundRectangle2D.Double(11, 2.5, 10, 7, 4, 4));
                g2.draw(new Line2D.Double(11, 16, 21, 16));
                g2.draw(new Line2D.Double(11, 21, 21, 21));
                g2.draw(new Line2D.Double(11, 26, 16, 26));
            }
        };
    }

    /** Trash can: lid, handle, body and two lines. */
    public static Icon trash(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                g2.draw(new Line2D.Double(5, 8, 27, 8));
                g2.draw(new Line2D.Double(12, 8, 12, 5));
                g2.draw(new Line2D.Double(12, 5, 20, 5));
                g2.draw(new Line2D.Double(20, 5, 20, 8));
                Path2D body = new Path2D.Double();
                body.moveTo(8, 8); body.lineTo(9.5, 26); body.quadTo(9.7, 28, 12, 28);
                body.lineTo(20, 28); body.quadTo(22.3, 28, 22.5, 26); body.lineTo(24, 8);
                g2.draw(body);
                g2.draw(new Line2D.Double(13.5, 13, 13.5, 23));
                g2.draw(new Line2D.Double(18.5, 13, 18.5, 23));
            }
        };
    }

    public static Icon search(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Ellipse2D.Double(5, 5, 16, 16));
                g2.draw(new Line2D.Double(19, 19, 27, 27));
            }
        };
    }

    public static Icon chevronDown(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) {
                g2.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D p = new Path2D.Double();
                p.moveTo(7, 12); p.lineTo(16, 21); p.lineTo(25, 12);
                g2.draw(p);
            }
        };
    }

    /** A round colored badge with one white character, used for dialog boxes (info, error, ...). */
    public static Icon badge(Color color, String glyph, int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fill(new Ellipse2D.Double(x, y, size, size));
                g2.setColor(Color.WHITE);
                g2.setFont(Theme.font(Font.BOLD, size * 0.62f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(glyph, x + (size - fm.stringWidth(glyph)) / 2f,
                        y + (size - fm.getHeight()) / 2f + fm.getAscent());
                g2.dispose();
            }
        };
    }

    /** Plain head and shoulders (a patient who has not registered). */
    public static Icon user(int size, Color color) {
        return new Base(size, color) {
            @Override void draw(Graphics2D g2) { person(g2, 0, 1); }
        };
    }

    /**
     * The Clinic Q logo mark. A blue gradient tile holding a white "Q" ring: the medical cross sits inside
     * the ring, and the Q's tail is a green "pulse" tick, so it reads as Q for queue, cross for clinic.
     */
    public static Icon logo(int size) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.scale(size / 32.0, size / 32.0);

                RoundRectangle2D tile = new RoundRectangle2D.Double(0, 0, 32, 32, 10, 10);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x4DAEF5), 32, 32, new Color(0x0E4C8C)));
                g2.fill(tile);

                Shape old = g2.getClip();                               // soft shine across the top
                g2.clip(tile);
                g2.setColor(new Color(255, 255, 255, 36));
                g2.fill(new Ellipse2D.Double(-10, -22, 52, 36));
                g2.setClip(old);

                Color bright = new Color(0x5BE3A8);
                // The Q: a thick white ring whose tail is the same white and the same weight (so it reads as a Q,
                // not as a magnifying glass), cut with a small gap so the tail looks like a flick of the pen.
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new java.awt.geom.Arc2D.Double(5.5, 4.5, 19, 19, -22, 314, java.awt.geom.Arc2D.OPEN));
                Path2D tail = new Path2D.Double();
                tail.moveTo(19.6, 18.6);
                tail.lineTo(26, 25);
                g2.draw(tail);

                g2.setColor(bright);                                    // medical cross inside the ring
                g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(14.9, 9.9, 14.9, 18.1));
                g2.draw(new Line2D.Double(10.8, 14, 19, 14));
                g2.dispose();
            }
        };
    }
}
