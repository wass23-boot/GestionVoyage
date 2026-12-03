package Ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

public class Style {

    // ----- Couleurs fixes (boutons) -----
    public static final Color BLEU       = new Color(59, 130, 246);
    public static final Color BLEU_FONCE = new Color(30, 64, 175);
    public static final Color VERT       = new Color(22, 163, 74);
    public static final Color ORANGE     = new Color(234, 88, 12);
    public static final Color ROUGE      = new Color(220, 38, 38);
    public static final Color GRIS       = new Color(100, 116, 139);

    // ----- Couleurs qui changent selon le thème -----
    public static boolean sombre = true;   // thème au démarrage
    public static Color FOND, CARTE, TEXTE, BORDURE, LIGNE_ALT, SELECTION, ENTETE, ENTETE_TABLE;

    // ----- Polices -----
    public static final Font POLICE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font GRAS   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITRE  = new Font("Segoe UI", Font.BOLD, 22);

    static { appliquerPalette(); }

    private static void appliquerPalette() {
        if (sombre) {
            FOND = new Color(15, 23, 42);
            CARTE = new Color(30, 41, 59);
            TEXTE = new Color(226, 232, 240);
            BORDURE = new Color(71, 85, 105);
            LIGNE_ALT = new Color(36, 48, 68);
            SELECTION = new Color(51, 78, 140);
            ENTETE = new Color(30, 41, 59);
            ENTETE_TABLE = new Color(51, 65, 85);
        } else {
            FOND = new Color(241, 245, 249);
            CARTE = Color.WHITE;
            TEXTE = new Color(30, 41, 59);
            BORDURE = new Color(203, 213, 225);
            LIGNE_ALT = new Color(248, 250, 252);
            SELECTION = new Color(191, 219, 254);
            ENTETE = new Color(37, 99, 235);
            ENTETE_TABLE = new Color(30, 64, 175);
        }
    }

    public static void basculer() {
        sombre = !sombre;
        appliquerPalette();
    }

    // Applique le thème courant à toute une fenêtre
    public static void rafraichir(Component c) {
        if (c instanceof RootPaneContainer) {
            ((RootPaneContainer) c).getContentPane().setBackground(FOND);
        }
        if (c instanceof JComponent) {
            JComponent j = (JComponent) c;
            Object role = j.getClientProperty("role");

            if (c instanceof JPanel) {
                j.setBackground("entete".equals(role) ? ENTETE : FOND);
            } else if (c instanceof JLabel) {
                if ("etiquette".equals(role)) j.setForeground(TEXTE);
            } else if (c instanceof JTextComponent) {
                j.setBackground(CARTE);
                j.setForeground(TEXTE);
                ((JTextComponent) c).setCaretColor(TEXTE);
                j.setBorder(BorderFactory.createCompoundBorder(
                        new BordureArrondie(BORDURE), new EmptyBorder(6, 10, 6, 10)));
            } else if (c instanceof JComboBox) {
                j.setBackground(CARTE);
                j.setForeground(TEXTE);
            } else if (c instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) c;
                sp.getViewport().setBackground(CARTE);
                sp.setBorder(new LineBorder(BORDURE));
            } else if (c instanceof JTable) {
                j.setBackground(CARTE);
                j.setForeground(TEXTE);
            }
        }
        if (c instanceof Container) {
            for (Component f : ((Container) c).getComponents()) rafraichir(f);
        }
        c.repaint();
    }

    // ----- Bouton arrondi avec effet au survol -----
    static class Bouton extends JButton {
        private final Color base;
        private boolean survol = false;

        Bouton(String texte, Color couleur) {
            super(texte);
            this.base = couleur;
            setFont(GRAS);
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { survol = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { survol = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(survol ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ----- Champ de texte arrondi -----
    static class Champ extends JTextField {
        Champ() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ----- Bordure arrondie -----
    static class BordureArrondie extends AbstractBorder {
        private final Color couleur;
        BordureArrondie(Color c) { this.couleur = c; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(couleur);
            g2.drawRoundRect(x, y, w - 1, h - 1, 16, 16);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
    }

    // ----- Fabriques utilisées par les fenêtres -----
    public static JButton bouton(String texte, Color couleur) {
        return new Bouton(texte, couleur);
    }

    public static JTextField champ() {
        JTextField t = new Champ();
        t.setFont(POLICE);
        return t;
    }

    public static JLabel etiquette(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(GRAS);
        l.putClientProperty("role", "etiquette");
        return l;
    }

    // =====================================================================
    //  EN-TÊTE MODERNE : dégradé + liseré lumineux + logo net (sans fond)
    // =====================================================================
    private static java.awt.image.BufferedImage logoSource;   // chargé une seule fois

    private static java.awt.image.BufferedImage chargerLogo() {
        if (logoSource == null) {
            try {
                java.net.URL url = Style.class.getResource("/images/logo.png");
                if (url != null) logoSource = javax.imageio.ImageIO.read(url);
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }
        return logoSource;
    }

    // Une étape de redimensionnement de qualité
    private static java.awt.image.BufferedImage etape(java.awt.image.BufferedImage img, int w, int h) {
        java.awt.image.BufferedImage r = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = r.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return r;
    }

    // Réduction moitié par moitié : c'est ce qui donne une image nette (pas floue)
    private static java.awt.image.BufferedImage reduire(java.awt.image.BufferedImage img, int hCible) {
        int wCible = Math.max(1, img.getWidth() * hCible / img.getHeight());
        int w = img.getWidth(), h = img.getHeight();
        while (h > hCible * 2) {
            w /= 2;
            h /= 2;
            img = etape(img, w, h);
        }
        return etape(img, wCible, hCible);
    }

    // Composant qui dessine le logo à la taille exacte de l'écran
    private static class LogoComposant extends JComponent {
        private final java.awt.image.BufferedImage source;
        private final int hauteur;
        private java.awt.image.BufferedImage cache;
        private int cacheH = -1;

        LogoComposant(java.awt.image.BufferedImage source, int hauteur) {
            this.source = source;
            this.hauteur = hauteur;
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(source.getWidth() * hauteur / source.getHeight(), hauteur);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            double echelle = g2.getDeviceConfiguration().getDefaultTransform().getScaleY();
            int hPixels = (int) Math.round(hauteur * echelle);
            if (cache == null || cacheH != hPixels) {
                cache = reduire(source, hPixels);
                cacheH = hPixels;
            }
            g2.scale(1 / echelle, 1 / echelle);           // 1 pixel image = 1 pixel écran
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(cache, 0, 0, null);
            g2.dispose();
        }
    }

    // L'en-tête : dégradé bleu nuit + logo + titres
    private static class Entete extends JPanel {
        private final JPanel textes = new JPanel(new GridLayout(2, 1));
        private final boolean avecLogo;

        Entete(String titre, String sousTitre) {
            super(new BorderLayout(20, 0));
            putClientProperty("role", "entete");
            setBorder(new EmptyBorder(12, 24, 12, 24));

            JLabel t = new JLabel(titre);
            t.setFont(TITRE);
            t.setForeground(Color.WHITE);
            JLabel s = new JLabel(sousTitre);
            s.setFont(POLICE);
            s.setForeground(new Color(186, 210, 240));
            textes.setOpaque(false);
            textes.add(t);
            textes.add(s);
            add(textes, BorderLayout.CENTER);

            java.awt.image.BufferedImage logo = chargerLogo();
            avecLogo = (logo != null);
            if (avecLogo) add(new LogoComposant(logo, 64), BorderLayout.WEST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            // fond dégradé (même ambiance que le logo, quel que soit le thème)
            g2.setPaint(new GradientPaint(0, 0, new Color(6, 16, 38), w, h, new Color(12, 56, 128)));
            g2.fillRect(0, 0, w, h);
            // liseré lumineux en bas
            g2.setPaint(new GradientPaint(0, 0, new Color(33, 150, 243), w * 0.7f, 0, new Color(33, 150, 243, 0)));
            g2.fillRect(0, h - 2, w, 2);
            // fine séparation entre le logo et les titres
            if (avecLogo) {
                int x = textes.getX() - 10;
                g2.setColor(new Color(255, 255, 255, 45));
                g2.drawLine(x, 16, x, h - 16);
            }
            g2.dispose();
        }
    }

    public static JPanel entete(String titre, String sousTitre) {
        return new Entete(titre, sousTitre);
    }

    // Tableau : lignes alternées, en-tête coloré, pas de quadrillage
    public static void table(JTable t) {
        t.setFont(POLICE);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tb, val, sel, false, row, col);
                setForeground(TEXTE);
                setBackground(sel ? SELECTION : (row % 2 == 0 ? CARTE : LIGNE_ALT));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });

        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tb, val, sel, false, row, col);
                setBackground(ENTETE_TABLE);
                setForeground(Color.WHITE);
                setFont(GRAS);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        t.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }
}