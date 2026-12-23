package parking;

import parking.model.Camion;
import parking.model.Moto;
import parking.model.Place;
import parking.model.TypeVehicule;
import parking.model.Vehicule;
import parking.model.Voiture;
import parking.service.Parking;

import java.util.Arrays;
import java.util.List;

/**
 * Point d'entrée du programme.
 * Pour l'instant : démonstration du modèle (étape 1).
 * Étape finale : menu console (simulation, statistiques, état du parking).
 */
public class Main {

    public static void main(String[] args) {
        Parking parking = new Parking("Parking EMSI");
        parking.ajouterPlaces(TypeVehicule.MOTO, 2);
        parking.ajouterPlaces(TypeVehicule.VOITURE, 5);
        parking.ajouterPlaces(TypeVehicule.CAMION, 1);

        List<Vehicule> vehicules = Arrays.asList(
                new Voiture("12345-A-6"),
                new Moto("777-B-1"),
                new Camion("9999-C-3")
        );

        // Test manuel du modèle (sans la logique de Nada)
        Place p = parking.getPlaces().get(2); // une place VOITURE
        System.out.println("Peut accueillir " + vehicules.get(0) + " ? " + p.peutAccueillir(vehicules.get(0)));
        System.out.println("Peut accueillir " + vehicules.get(1) + " ? " + p.peutAccueillir(vehicules.get(1)));

        parking.afficherEtat();

        // TODO (étapes suivantes) :
        //  - Nada   : parking.entrer(...) / parking.sortir(...)
        //  - Manar  : new ParkingStatistiques(parking)...
        //  - Nawal  : new SimulationParking(parking).lancer(vehicules, 4)
        //  - Sophia : sécurisation thread-safe et attente sur parking plein
        //  - Moi    : menu console final
        
        // ===== Test de la partie de Nada =====
        /*
        try {
            parking.entrer(vehicules.get(0));
            parking.entrer(vehicules.get(1));
            parking.entrer(vehicules.get(2));
            parking.afficherEtat();

            System.out.println("Montant : " + parking.sortir("777-B-1") + " DH");
            parking.afficherEtat();

            parking.sortir("0000"); // véhicule introuvable
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        */
    }
}
