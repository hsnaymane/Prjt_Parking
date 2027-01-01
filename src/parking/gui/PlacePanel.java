package parking.gui;

import parking.model.Place;
import parking.model.TypeVehicule;
import parking.model.Vehicule;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Dessine une place de parking vue du dessus (vert = libre, rouge = occupée). */
public class PlacePanel extends JPanel {

    private static final Color BITUME = new Color(58, 63, 71);
    private static final Color LIGNE = new Color(236, 238, 241);
    private static final Color VERT = new Color(61, 201, 122);
    private static final Color ROUGE = new Color(240, 92, 84);
    private static final Color VITRE = new Color(32, 38, 46);

    private final Place place;
    private Vehicule affiche; // le véhicule dessiné en ce moment (null = place libre)

    public PlacePanel(Place place) {
        this.place = place;
        this.affiche = place.getVehicule();
        setPreferredSize(new Dimension(150, 190));
        actualiser();
    }

    public Place getPlace() {
        return place;
    }

    /** Relit la place et redessine seulement si le véhicule a changé. */
    public final void actualiser() {
        Vehicule actuel = place.getVehicule();
        if (actuel != affiche) {
            affiche = actuel;
            repaint();
        }
        setCursor(Cursor.getPredefinedCursor(affiche == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        setToolTipText(affiche == null ? "Place libre" : "Cliquer pour faire sortir " + affiche.getImmatriculation());
    }

    /** Dessine le fond bitumé, la signalisation et le véhicule (s'il y en a un) avec Graphics2D. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int l = getWidth();
        int h = getHeight();

        // Le sol et les lignes blanches (gauche, haut, droite)
        g2.setColor(BITUME);
        g2.fillRect(0, 0, l, h);
        g2.setColor(LIGNE);
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(2, 0, 2, h);
        g2.drawLine(l - 2, 0, l - 2, h);
        g2.drawLine(0, 2, l, 2);

        // Numéro de la place, type, et voyant
        g2.setFont(getFont().deriveFont(Font.BOLD, 18f));
        g2.drawString(String.valueOf(place.getNumero()), 14, 28);
        g2.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g2.drawString(place.getType().toString(), 40, 27);
        g2.setColor(affiche == null ? VERT : ROUGE);
        g2.fillOval(l - 28, 15, 14, 14);

        if (affiche == null) {
            g2.setFont(getFont().deriveFont(Font.BOLD, 15f));
            ecrireCentre(g2, "LIBRE", l / 2, h / 2 + 10);
        } else {
            dessinerVehicule(g2, affiche.getType(), l / 2, 38, h - 72);
            g2.setColor(LIGNE);
            g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
            ecrireCentre(g2, affiche.getImmatriculation(), l / 2, h - 12);
        }
        g2.dispose();
    }

    /** Dessine un véhicule vu du dessus selon son type (polymorphisme visuel). */
    private void dessinerVehicule(Graphics2D g2, TypeVehicule type, int x, int y, int hauteur) {
        switch (type) {
            case MOTO:
                g2.setColor(VITRE);
                g2.fillRoundRect(x - 5, y + 14, 10, hauteur - 28, 10, 10);   // roues
                g2.setColor(new Color(255, 184, 77));
                g2.fillRoundRect(x - 9, y + 38, 18, hauteur - 72, 16, 16);   // réservoir et selle
                g2.fillRoundRect(x - 22, y + 32, 44, 6, 6, 6);               // guidon
                break;
            case CAMION:
                g2.setColor(new Color(122, 162, 247));
                g2.fillRoundRect(x - 31, y, 62, 32, 12, 12);                 // cabine
                g2.setColor(VITRE);
                g2.fillRoundRect(x - 25, y + 7, 50, 10, 6, 6);               // pare-brise
                g2.setColor(new Color(214, 222, 240));
                g2.fillRect(x - 34, y + 35, 68, hauteur - 35);               // remorque
                break;
            default: // VOITURE
                g2.setColor(new Color(94, 200, 216));
                g2.fillRoundRect(x - 28, y + 6, 56, hauteur - 12, 26, 26);   // carrosserie
                g2.setColor(VITRE);
                g2.fillRoundRect(x - 21, y + 32, 42, 18, 10, 10);            // pare-brise
                g2.fillRoundRect(x - 20, y + hauteur - 36, 40, 13, 8, 8);    // vitre arrière
        }
    }

    private void ecrireCentre(Graphics2D g2, String texte, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texte, x - fm.stringWidth(texte) / 2, y);
    }
}
