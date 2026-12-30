package parking;

import parking.concurrent.SimulationParking;
import parking.exception.ParkingPleinException;
import parking.exception.VehiculeIntrouvableException;
import parking.model.Camion;
import parking.model.Moto;
import parking.model.Ticket;
import parking.model.TypeVehicule;
import parking.model.Vehicule;
import parking.model.Voiture;
import parking.service.Parking;
import parking.stats.ParkingStatistiques;

import java.time.Duration;
import java.util.List;
import java.util.Scanner;

/**
 * Point d'entrée principal du Système de gestion de parking intelligent.
 * Intègre toutes les parties de l'équipe :
 * Modèle & Exceptions, Service Parking (Nada), Streams (Manar),
 * Threads & Callable (Nawal) et Synchronisation ReentrantLock/Condition (Sophia).
 */
public class Main {

    public static void main(String[] args) {
        Parking parking = new Parking("Parking Intelligent EMSI");
        parking.ajouterPlaces(TypeVehicule.MOTO, 2);
        parking.ajouterPlaces(TypeVehicule.VOITURE, 5);
        parking.ajouterPlaces(TypeVehicule.CAMION, 1);

        ParkingStatistiques stats = new ParkingStatistiques(parking);
        SimulationParking simulation = new SimulationParking(parking);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean continuer = true;
            while (continuer) {
                afficherMenu(parking);
                int choix = lireEntier(scanner, "Votre choix : ", -1);
                System.out.println();

                switch (choix) {
                    case 1:
                        parking.afficherEtat();
                        System.out.println("Places libres : " + stats.placesLibres().size()
                                + " / " + parking.getPlaces().size());
                        break;
                    case 2:
                        gererEntreeManuelle(scanner, parking);
                        break;
                    case 3:
                        gererSortieManuelle(scanner, parking);
                        break;
                    case 4:
                        gererSimulationConcurrente(scanner, simulation, stats);
                        break;
                    case 5:
                        gererStatistiques(scanner, stats);
                        break;
                    case 6:
                        gererAjoutPlaces(scanner, parking);
                        break;
                    case 0:
                        continuer = false;
                        System.out.println("Fermeture du système de parking. À bientôt !");
                        break;
                    default:
                        System.out.println("Choix invalide. Veuillez entrer un numéro entre 0 et 6.");
                }
            }
        }
    }

    private static void afficherMenu(Parking parking) {
        System.out.println("\n==================================================");
        System.out.println("   " + parking.getNom() + " (" + parking.getPlaces().size() + " places)");
        System.out.println("==================================================");
        System.out.println(" 1. Afficher l'état des places du parking");
        System.out.println(" 2. Entrée manuelle d'un véhicule");
        System.out.println(" 3. Sortie manuelle d'un véhicule");
        System.out.println(" 4. Simulation multi-threads (Threads & Synchronisation)");
        System.out.println(" 5. Statistiques & filtres (API Streams)");
        System.out.println(" 6. Ajouter des places au parking");
        System.out.println(" 0. Quitter");
        System.out.println("--------------------------------------------------");
    }

    private static void gererEntreeManuelle(Scanner scanner, Parking parking) {
        TypeVehicule type = choisirTypeVehicule(scanner);
        if (type == null) {
            return;
        }
        System.out.print("Immatriculation (ex. 12345-A-6) : ");
        String immat = scanner.nextLine().trim();

        try {
            Vehicule vehicule = creerVehicule(type, immat);
            Ticket ticket = parking.entrer(vehicule);
            System.out.println("Entrée enregistrée -> " + ticket);
        } catch (ParkingPleinException e) {
            System.out.println("Parking complet : " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void gererSortieManuelle(Scanner scanner, Parking parking) {
        System.out.print("Immatriculation du véhicule qui sort : ");
        String immat = scanner.nextLine().trim();

        try {
            double montant = parking.sortir(immat);
            System.out.println("Sortie effectuée. Montant à payer : " + montant + " DH");
        } catch (VehiculeIntrouvableException | IllegalArgumentException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private static void gererSimulationConcurrente(Scanner scanner,
                                                   SimulationParking simulation,
                                                   ParkingStatistiques stats) {
        int nbVehicules = lireEntier(scanner, "Nombre de véhicules à simuler (défaut 12) : ", 12);
        int nbThreads = lireEntier(scanner, "Nombre de threads simultanés (défaut 6) : ", 6);
        if (nbVehicules <= 0 || nbThreads <= 0) {
            System.out.println("Les nombres de véhicules et de threads doivent être positifs.");
            return;
        }

        List<Vehicule> flotte = simulation.genererFlotte(nbVehicules);
        System.out.println("\n--- Démarrage de la simulation : " + nbVehicules
                + " véhicules sur " + nbThreads + " threads ---");
        try {
            double recetteSimulation = simulation.lancerAvecRecette(flotte, nbThreads);
            System.out.println("--- Simulation terminée ---");
            System.out.println("Recette de cette vague (via Callable/Future) : " + recetteSimulation + " DH");
            System.out.println("Recette cumulée du parking (via Streams)     : " + stats.recetteTotale() + " DH");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Simulation interrompue.");
        }
    }

    private static void gererStatistiques(Scanner scanner, ParkingStatistiques stats) {
        stats.afficherStatistiques();

        System.out.println("\n--- Véhicules actuellement garés par type ---");
        for (TypeVehicule type : TypeVehicule.values()) {
            System.out.println("  " + type + " : " + stats.vehiculesParType(type));
        }

        int secondes = lireEntier(scanner,
                "\nFiltrer les véhicules garés depuis plus de N secondes (Entrée = ignorer) : ", -1);
        if (secondes >= 0) {
            List<Vehicule> anciens = stats.vehiculesGaresDepuisPlusDe(Duration.ofSeconds(secondes));
            System.out.println("Garés depuis plus de " + secondes + " s : " + anciens);
        }
    }

    private static void gererAjoutPlaces(Scanner scanner, Parking parking) {
        TypeVehicule type = choisirTypeVehicule(scanner);
        if (type == null) {
            return;
        }
        int nombre = lireEntier(scanner, "Nombre de places à ajouter : ", 0);
        if (nombre <= 0) {
            System.out.println("Nombre invalide.");
            return;
        }
        parking.ajouterPlaces(type, nombre);
        System.out.println(nombre + " place(s) " + type + " ajoutée(s).");
    }

    private static TypeVehicule choisirTypeVehicule(Scanner scanner) {
        System.out.println("Type de véhicule : 1 = MOTO (5 DH/h) | 2 = VOITURE (10 DH/h) | 3 = CAMION (20 DH/h)");
        int choix = lireEntier(scanner, "Choix du type : ", -1);
        switch (choix) {
            case 1:
                return TypeVehicule.MOTO;
            case 2:
                return TypeVehicule.VOITURE;
            case 3:
                return TypeVehicule.CAMION;
            default:
                System.out.println("Type invalide.");
                return null;
        }
    }

    private static Vehicule creerVehicule(TypeVehicule type, String immatriculation) {
        switch (type) {
            case MOTO:
                return new Moto(immatriculation);
            case VOITURE:
                return new Voiture(immatriculation);
            case CAMION:
                return new Camion(immatriculation);
            default:
                throw new IllegalArgumentException("Type inconnu : " + type);
        }
    }

    private static int lireEntier(Scanner scanner, String invite, int valeurParDefaut) {
        System.out.print(invite);
        if (!scanner.hasNextLine()) {
            return 0;
        }
        String ligne = scanner.nextLine().trim();
        if (ligne.isEmpty()) {
            return valeurParDefaut;
        }
        try {
            return Integer.parseInt(ligne);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
