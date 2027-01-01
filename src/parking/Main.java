package parking;

import parking.gui.FenetreParking;
import parking.model.TypeVehicule;
import parking.service.Parking;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Point d'entrée de l'application : lance directement l'interface graphique. */
public class Main {

    public static void main(String[] args) {
        // Swing doit toujours être créé et manipulé dans son thread dédié (EDT)
        SwingUtilities.invokeLater(() -> {
            // 1. Applique le thème visuel Nimbus (rendu uniforme sur Windows et Mac)
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // Si Nimbus n'est pas disponible, Java garde le thème par défaut
            }

            // 2. Crée le parking et sa capacité initiale (2 motos, 5 voitures, 1 camion)
            Parking parking = new Parking("Parking Intelligent EMSI");
            parking.ajouterPlaces(TypeVehicule.MOTO, 2);
            parking.ajouterPlaces(TypeVehicule.VOITURE, 5);
            parking.ajouterPlaces(TypeVehicule.CAMION, 1);

            // 3. Ouvre la fenêtre principale reliée à ce parking
            new FenetreParking(parking).setVisible(true);
        });
    }
}
