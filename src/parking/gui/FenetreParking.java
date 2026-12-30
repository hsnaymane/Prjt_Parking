package parking.gui;

import parking.concurrent.SimulationParking;
import parking.exception.ParkingException;
import parking.exception.ParkingPleinException;
import parking.model.Camion;
import parking.model.Moto;
import parking.model.Place;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;
import parking.model.Voiture;
import parking.service.Parking;
import parking.stats.ParkingStatistiques;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Interface graphique du parking (Swing).
 *
 * <p>Règle importante : Swing a UN seul thread pour l'affichage. Une attente dans ce
 * thread bloquerait la fenêtre. Les véhicules qui peuvent patienter tournent donc
 * dans d'autres threads ({@code pool}), et l'écran se met à jour avec un {@link Timer}.
 */
public class FenetreParking extends JFrame {

    private static final Color FOND = new Color(243, 244, 246);
    private static final Color TEXTE = new Color(31, 36, 44);
    private static final Color GRIS = new Color(95, 103, 115);
    private static final int COLONNES = 4;
    private static final int MAX_AFFICHES = 7;
    private static final int RAFRAICHISSEMENT_MS = 150;
    private static final long ATTENTE_MANUELLE_MS = 30_000;
    private static final long ATTENTE_SIMULATION_MS = 60_000;
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Parking parking;
    private final ParkingStatistiques stats;
    private final SimulationParking simulation;

    /** Véhicules à la barrière. Cette liste peut être lue et modifiée par plusieurs threads. */
    private final List<Vehicule> enAttente = new CopyOnWriteArrayList<>();

    /** Un thread par véhicule. "Daemon" : ils s'arrêtent quand on ferme la fenêtre. */
    private final ExecutorService pool = Executors.newCachedThreadPool(tache -> {
        Thread t = new Thread(tache);
        t.setDaemon(true);
        return t;
    });

    private final List<PlacePanel> panneaux = new ArrayList<>();
    private final JPanel grille = new JPanel(new GridLayout(0, COLONNES, 0, 14));
    private final JLabel libres = new JLabel();
    private final JLabel occupation = new JLabel();
    private final JLabel recette = new JLabel();
    private final JLabel nbAttente = new JLabel();
    private final JLabel fileAttente = new JLabel();
    private final JTextArea journal = new JTextArea(8, 20);

    private final JComboBox<TypeVehicule> typeEntree = new JComboBox<>(TypeVehicule.values());
    private final JTextField immatriculation = new JTextField();
    private final JCheckBox attendre = new JCheckBox("Attendre si c'est plein (30 s)", true);
    private final JSpinner nbVehicules = new JSpinner(new SpinnerNumberModel(20, 1, 60, 1));
    private final JButton boutonSimulation = new JButton("Lancer la simulation");
    private final JComboBox<TypeVehicule> typePlace = new JComboBox<>(TypeVehicule.values());
    private final JSpinner nbPlaces = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

    public FenetreParking(Parking parking) {
        super(parking.getNom());
        this.parking = parking;
        this.stats = new ParkingStatistiques(parking);
        this.simulation = new SimulationParking(parking);

        JPanel contenu = new JPanel(new BorderLayout(18, 16));
        contenu.setBackground(FOND);
        contenu.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        contenu.add(creerEntete(), BorderLayout.NORTH);
        contenu.add(creerCentre(), BorderLayout.CENTER);
        contenu.add(creerCommandes(), BorderLayout.EAST);
        setContentPane(contenu);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 700));
        setSize(1040, 800);
        setLocationRelativeTo(null);

        actualiser();
        new Timer(RAFRAICHISSEMENT_MS, e -> actualiser()).start();
        ecrire("Parking ouvert : " + parking.getPlaces().size() + " places.");
    }

    // ---- Construction de la fenêtre ----

    private JComponent creerEntete() {
        JLabel titre = new JLabel(parking.getNom());
        titre.setForeground(TEXTE);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 24f));

        JPanel chiffres = new JPanel(new GridLayout(1, 4, 26, 0));
        chiffres.setOpaque(false);
        chiffres.add(chiffre("Places libres", libres));
        chiffres.add(chiffre("Occupation", occupation));
        chiffres.add(chiffre("En attente", nbAttente));
        chiffres.add(chiffre("Recette", recette));

        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(titre, BorderLayout.WEST);
        entete.add(chiffres, BorderLayout.EAST);
        return entete;
    }

    private JComponent chiffre(String nom, JLabel valeur) {
        JLabel etiquette = new JLabel(nom);
        etiquette.setForeground(GRIS);
        valeur.setForeground(TEXTE);
        valeur.setFont(valeur.getFont().deriveFont(Font.BOLD, 20f));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(etiquette, BorderLayout.NORTH);
        p.add(valeur, BorderLayout.CENTER);
        return p;
    }

    private JComponent creerCentre() {
        grille.setBackground(FOND);
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(FOND);
        haut.add(grille, BorderLayout.NORTH); // les places gardent leur hauteur
        JScrollPane defilement = new JScrollPane(haut);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getViewport().setBackground(FOND);
        defilement.getVerticalScrollBar().setUnitIncrement(16);

        fileAttente.setForeground(TEXTE);
        JPanel barriere = new JPanel(new BorderLayout(0, 4));
        barriere.setOpaque(false);
        barriere.add(sousTitre("À la barrière"), BorderLayout.NORTH);
        barriere.add(fileAttente, BorderLayout.CENTER);
        barriere.setPreferredSize(new Dimension(100, 62));

        journal.setEditable(false);
        journal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.setOpaque(false);
        bas.add(barriere, BorderLayout.NORTH);
        bas.add(new JScrollPane(journal), BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setOpaque(false);
        centre.add(defilement, BorderLayout.CENTER);
        centre.add(bas, BorderLayout.SOUTH);
        return centre;
    }

    private JComponent creerCommandes() {
        attendre.setOpaque(false);
        JButton entrer = new JButton("Faire entrer");
        entrer.addActionListener(e -> entreeManuelle());
        immatriculation.addActionListener(e -> entreeManuelle()); // touche Entrée
        boutonSimulation.addActionListener(e -> lancerSimulation());
        JButton ajouter = new JButton("Ajouter au parking");
        ajouter.addActionListener(e -> ajouterPlaces());

        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(250, 10));
        empiler(p, sousTitre("Faire entrer un véhicule"), new JLabel("Type"), typeEntree,
                new JLabel("Immatriculation (ex. 12345-A-6)"), immatriculation, attendre, entrer);
        p.add(Box.createVerticalStrut(22));
        empiler(p, sousTitre("Simulation"), new JLabel("Nombre de véhicules"), nbVehicules, boutonSimulation);
        p.add(Box.createVerticalStrut(22));
        empiler(p, sousTitre("Agrandir le parking"), new JLabel("Type de place"), typePlace,
                new JLabel("Nombre de places"), nbPlaces, ajouter);
        p.add(Box.createVerticalStrut(22));
        empiler(p, new JLabel("<html>Pour faire sortir un véhicule,<br>cliquez sur sa place.</html>"));
        p.add(Box.createVerticalGlue());
        return p;
    }

    private void empiler(JPanel p, JComponent... elements) {
        for (JComponent c : elements) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
            p.add(c);
            p.add(Box.createVerticalStrut(6));
        }
    }

    private JLabel sousTitre(String texte) {
        JLabel t = new JLabel(texte);
        t.setForeground(TEXTE);
        t.setFont(t.getFont().deriveFont(Font.BOLD, 15f));
        return t;
    }

    // ---- Actions des boutons ----

    private void entreeManuelle() {
        Vehicule v;
        try {
            v = creerVehicule((TypeVehicule) typeEntree.getSelectedItem(), immatriculation.getText());
        } catch (IllegalArgumentException e) {
            erreur("Écrivez une immatriculation, par exemple 12345-A-6.");
            return;
        }
        if (enAttente.contains(v)) {
            erreur(v.getImmatriculation() + " attend déjà à la barrière.");
            return;
        }
        immatriculation.setText("");

        if (attendre.isSelected()) {
            // L'attente se fait dans un autre thread, sinon la fenêtre serait bloquée
            pool.execute(() -> entrerEnPatientant(v, ATTENTE_MANUELLE_MS));
            return;
        }
        try {
            Ticket ticket = parking.entrer(v); // refus immédiat si c'est plein
            ecrire(v + " entre, place " + ticket.getPlace().getNumero());
        } catch (ParkingPleinException | IllegalStateException e) {
            ecrire(v + " refusé : " + e.getMessage());
            erreur(e.getMessage());
        }
        actualiser();
    }

    /** Appelée dans le thread du véhicule. Renvoie true si le véhicule a eu une place. */
    private boolean entrerEnPatientant(Vehicule v, long attenteMaxMs) {
        long debut = System.nanoTime();
        enAttente.add(v);
        try {
            Ticket ticket = parking.entrerAvecAttente(v, attenteMaxMs);
            double secondes = (System.nanoTime() - debut) / 1e9;
            ecrire(v + " entre, place " + ticket.getPlace().getNumero()
                    + (secondes > 0.1 ? String.format(" (après %.1f s d'attente)", secondes) : ""));
            return true;
        } catch (ParkingPleinException | IllegalStateException e) {
            ecrire(v + " refusé : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            enAttente.remove(v);
        }
        return false;
    }

    private void sortieManuelle(Place place) {
        Vehicule v = place.getVehicule();
        if (v == null) {
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this, "Faire sortir " + v + " ?",
                "Sortie", JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            faireSortir(v);
            actualiser();
        }
    }

    private void faireSortir(Vehicule v) {
        try {
            double montant = parking.sortir(v.getImmatriculation());
            ecrire(v + " sort, payé " + montant + " DH");
        } catch (ParkingException e) {
            ecrire(v + " était déjà sorti");
        }
    }

    /** Les véhicules arrivent un par un, restent garés 2 à 5 secondes, puis sortent. */
    private void lancerSimulation() {
        List<Vehicule> flotte = simulation.genererFlotte((Integer) nbVehicules.getValue());
        boutonSimulation.setEnabled(false);
        ecrire("--- Simulation : " + flotte.size() + " véhicules ---");
        CountDownLatch restants = new CountDownLatch(flotte.size());

        pool.execute(() -> {
            try {
                for (Vehicule v : flotte) {
                    pool.execute(() -> {
                        try {
                            stationner(v);
                        } finally {
                            restants.countDown();
                        }
                    });
                    Thread.sleep(250);
                }
                restants.await(); // attend que tous les véhicules aient fini
                ecrire("--- Simulation terminée ---");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                SwingUtilities.invokeLater(() -> boutonSimulation.setEnabled(true));
            }
        });
    }

    private void stationner(Vehicule v) {
        if (!entrerEnPatientant(v, ATTENTE_SIMULATION_MS)) {
            return;
        }
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(2000, 5001));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        faireSortir(v);
    }

    private void ajouterPlaces() {
        TypeVehicule type = (TypeVehicule) typePlace.getSelectedItem();
        int nombre = (Integer) nbPlaces.getValue();
        parking.ajouterPlaces(type, nombre);
        ecrire(nombre + " place(s) " + type + " ajoutée(s)");
        actualiser();
    }

    private Vehicule creerVehicule(TypeVehicule type, String immat) {
        switch (type) {
            case MOTO:
                return new Moto(immat);
            case CAMION:
                return new Camion(immat);
            default:
                return new Voiture(immat);
        }
    }

    // ---- Mise à jour de l'écran ----

    /** Relit le parking et met l'écran à jour. Toujours appelée dans le thread de Swing. */
    private void actualiser() {
        List<Place> places = parking.getPlaces();
        for (int i = panneaux.size(); i < places.size(); i++) { // nouvelles places
            PlacePanel panneau = new PlacePanel(places.get(i));
            panneau.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    sortieManuelle(panneau.getPlace());
                }
            });
            panneaux.add(panneau);
            grille.add(panneau);
            grille.revalidate();
        }
        panneaux.forEach(PlacePanel::actualiser);

        libres.setText(stats.placesLibres().size() + " / " + places.size());
        occupation.setText(String.format("%.0f %%", stats.tauxOccupation()));
        recette.setText(String.format("%.0f DH", stats.recetteTotale()));

        List<Vehicule> file = new ArrayList<>(enAttente); // copie : la vraie liste change sans arrêt
        nbAttente.setText(String.valueOf(file.size()));
        String texte = file.stream()
                .limit(MAX_AFFICHES)
                .map(v -> v.getType() + " " + v.getImmatriculation())
                .collect(Collectors.joining(" &nbsp;•&nbsp; "));
        if (file.size() > MAX_AFFICHES) {
            texte += " &nbsp;•&nbsp; et " + (file.size() - MAX_AFFICHES) + " de plus";
        }
        fileAttente.setText(file.isEmpty() ? "Personne n'attend." : "<html>" + texte + "</html>");
    }

    /** Ajoute une ligne au journal, depuis n'importe quel thread. */
    private void ecrire(String message) {
        String ligne = LocalTime.now().format(HEURE) + "  " + message + "\n";
        SwingUtilities.invokeLater(() -> {
            journal.append(ligne);
            journal.setCaretPosition(journal.getDocument().getLength());
        });
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Attention", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Même apparence sur Mac et Windows
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception e) {
                System.out.println("Apparence par défaut utilisée");
            }
            Parking parking = new Parking("Parking Intelligent EMSI");
            parking.ajouterPlaces(TypeVehicule.MOTO, 2);
            parking.ajouterPlaces(TypeVehicule.VOITURE, 5);
            parking.ajouterPlaces(TypeVehicule.CAMION, 1);
            new FenetreParking(parking).setVisible(true);
        });
    }
}
