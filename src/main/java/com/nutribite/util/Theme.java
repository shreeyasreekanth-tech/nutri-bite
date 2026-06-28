package com.nutribite.util;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;

/**
 * Central Theme and Design System for NutriBite Redesign.
 * Defines premium dark palette, fonts, and custom modern Swing components.
 */
public class Theme {

    // ── Colors ────────────────────────────────────────────────────────────────
    public static final Color BG           = new Color(18, 18, 18);      // Dark Charcoal
    public static final Color SIDEBAR_BG   = new Color(12, 12, 12);      // Deep Blackish Gray
    public static final Color CARD_BG      = new Color(30, 30, 30);      // Solid Card Gray
    public static final Color GLASS_BG     = new Color(30, 30, 30, 180);  // Glassmorphism Base
    public static final Color BORDER_COLOR = new Color(255, 255, 255, 18); // Subtle white border (10% alpha)
    
    // Accents
    public static final Color ORANGE       = new Color(255, 107, 53);    // #FF6B35 (Swiggy/Zomato style)
    public static final Color ORANGE_HOVER = new Color(255, 128, 80);
    public static final Color ORANGE_PRESS = new Color(230, 90, 35);
    
    public static final Color TEAL         = new Color(46, 196, 182);    // #2EC4B6 (Fresh/Healthy)
    public static final Color TEAL_HOVER   = new Color(60, 210, 196);
    
    // Text
    public static final Color TEXT         = new Color(245, 245, 245);   // Crisp White
    public static final Color MUTED        = new Color(160, 160, 160);   // Silver Gray
    public static final Color HIGHLIGHT    = new Color(255, 255, 255);
    
    // Status
    public static final Color DANGER       = new Color(244, 67, 54);
    
    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY_BOLD= new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD= new Font("Segoe UI", Font.BOLD, 11);

    // ── Helpers ───────────────────────────────────────────────────────────────
    
    /** Loads an SVG icon with currentColor matching. */
    public static FlatSVGIcon getIcon(String name, int w, int h) {
        try {
            FlatSVGIcon icon = new FlatSVGIcon("icons/" + name, w, h);
            return icon;
        } catch (Exception e) {
            return null;
        }
    }

    /** Loads and scales an image safely. Returns placeholder if missing. */
    public static ImageIcon loadImage(String path, int width, int height) {
        if (path == null || path.isBlank()) {
            return createPlaceholderIcon(width, height, "NutriBite");
        }
        try {
            URL imgUrl = Theme.class.getResource("/" + path);
            if (imgUrl != null) {
                ImageIcon icon = new ImageIcon(imgUrl);
                Image img = icon.getImage();
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        } catch (Exception e) {
            // Fallback
        }
        return createPlaceholderIcon(width, height, path);
    }

    private static ImageIcon createPlaceholderIcon(int w, int h, String name) {
        return new ImageIcon(new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB) {
            {
                Graphics2D g2 = createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(45, 45, 45), w, h, new Color(25, 25, 25));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 16, 16);
                g2.setColor(ORANGE);
                g2.setFont(FONT_SUBTITLE);
                FontMetrics fm = g2.getFontMetrics();
                String text = name.contains("/") ? name.substring(name.lastIndexOf("/") + 1) : name;
                if (text.length() > 6) text = text.substring(0, 5) + "..";
                int tx = (w - fm.stringWidth(text)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(text, tx, ty);
                g2.dispose();
            }
        });
    }

    // ── Custom Swing Components ───────────────────────────────────────────────

    /**
     * A modern card panel featuring rounded corners, glassmorphism background,
     * and subtle glowing border. Supports hover lift animation.
     */
    public static class CardPanel extends JPanel {
        private int arc = 16;
        private boolean isHovered = false;
        private boolean hoverAnimationEnabled = false;
        private int liftOffset = 0;
        private Color customBorderColor = BORDER_COLOR;

        public CardPanel() {
            setOpaque(false);
            setBackground(GLASS_BG);
        }

        public CardPanel(int arc, boolean hoverAnimationEnabled) {
            this();
            this.arc = arc;
            this.hoverAnimationEnabled = hoverAnimationEnabled;
            if (hoverAnimationEnabled) {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isHovered = true;
                        liftOffset = -3; // Lift up by 3 pixels
                        customBorderColor = new Color(ORANGE.getRed(), ORANGE.getGreen(), ORANGE.getBlue(), 60);
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        isHovered = false;
                        liftOffset = 0;
                        customBorderColor = BORDER_COLOR;
                        repaint();
                    }
                });
            }
        }

        public void setCustomBorderColor(Color color) {
            this.customBorderColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = 0;
            int y = hoverAnimationEnabled ? 3 + liftOffset : 0;
            int w = getWidth();
            int h = getHeight() - (hoverAnimationEnabled ? 3 : 0);

            // Background
            g2.setColor(getBackground());
            g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));

            // Inner Shadow / Border glow when hovered
            if (isHovered && hoverAnimationEnabled) {
                g2.setColor(new Color(ORANGE.getRed(), ORANGE.getGreen(), ORANGE.getBlue(), 15));
                g2.fill(new RoundRectangle2D.Double(x, y, w, h, arc, arc));
            }

            // Border
            g2.setColor(customBorderColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(x + 0.6, y + 0.6, w - 1.2, h - 1.2, arc, arc));

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A premium rounded button with custom styling, hover glow, and SVG icon support.
     */
    public static class ModernButton extends JButton {
        private int arc = 12;
        private Color normalBg = ORANGE;
        private Color hoverBg = ORANGE_HOVER;
        private Color pressBg = ORANGE_PRESS;
        private boolean outline = false;

        public ModernButton(String text) {
            super(text);
            init();
        }

        public ModernButton(String text, boolean outline) {
            super(text);
            this.outline = outline;
            init();
        }

        public ModernButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.normalBg = baseColor;
            this.hoverBg = hoverColor;
            this.pressBg = baseColor.darker();
            init();
        }

        private void init() {
            setFont(FONT_BODY_BOLD);
            setForeground(outline ? normalBg : Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            
            // Padding
            setBorder(new EmptyBorder(10, 16, 10, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        repaint();
                    }
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    if (isEnabled()) {
                        repaint();
                    }
                }
            });
        }

        public void setArc(int arc) {
            this.arc = arc;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (!isVisible()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            ButtonModel model = getModel();
            Color bg = normalBg;
            if (!isEnabled()) {
                bg = new Color(60, 60, 60);
                setForeground(MUTED);
            } else if (model.isPressed()) {
                bg = pressBg;
            } else if (model.isRollover()) {
                bg = hoverBg;
            }

            if (outline) {
                g2.setColor(BG);
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, arc, arc));
                g2.setColor(model.isRollover() ? hoverBg : normalBg);
                g2.setStroke(new BasicStroke(1.8f));
                g2.draw(new RoundRectangle2D.Double(1, 1, w - 2, h - 2, arc, arc));
                setForeground(model.isRollover() ? hoverBg : normalBg);
            } else {
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));
                setForeground(Color.WHITE);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A panel that displays a food image clipped with rounded corners.
     */
    public static class ImagePanel extends JPanel {
        private Image image;
        private int arc = 16;

        public ImagePanel(Image image, int arc) {
            this.image = image;
            this.arc = arc;
            setOpaque(false);
        }

        public void setImage(Image image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (image == null) {
                super.paintComponent(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Create clip
            RoundRectangle2D.Double clip = new RoundRectangle2D.Double(0, 0, w, h, arc, arc);
            g2.clip(clip);

            // Draw image scaled
            g2.drawImage(image, 0, 0, w, h, null);
            g2.dispose();
        }
    }
}
