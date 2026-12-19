# 🅿️ Système de gestion de parking intelligent

Projet du module **Programmation Avancée (Java)**, EMSI, 4ᵉ année.

Simulation d'un parking où plusieurs véhicules entrent et sortent en même temps.
Le projet met en pratique :

| Notion | Utilisation dans le projet |
|---|---|
| **Streams** | Rechercher les places libres, calculer les recettes, filtrer les véhicules |
| **Threads** | Plusieurs véhicules entrent et sortent simultanément |
| **Synchronisation** | Empêcher l'attribution d'une place déjà occupée |

## 👥 Équipe et répartition

| Étape | Membre | Partie | Fichiers |
|---|---|---|---|
| 1 | _Chef de projet_ | Modèle et exceptions | `model/*`, `exception/*` ✅ |
| 2 | Nada | Logique métier | `service/Parking.java` |
| 3 | Nawal | Streams | `stats/ParkingStatistiques.java` |
| 4 | Manar | Threads | `concurrent/*` |
| 5 | Sophia | Synchronisation | `service/Parking.java` (thread-safe) |
| 6 | _Chef de projet_ | Intégration, menu et démo | `Main.java` |

Les étapes 3 et 4 peuvent se faire **en parallèle** une fois l'étape 2 terminée.

## 📁 Structure

```
src/parking/
├── Main.java
├── model/         Vehicule, Voiture, Moto, Camion, Place, Ticket, TypeVehicule
├── exception/     ParkingException, ParkingPleinException, PlaceOccupeeException, VehiculeIntrouvableException
├── service/       Parking
├── stats/         ParkingStatistiques
└── concurrent/    VehiculeTask, SimulationParking
```

Chaque méthode à compléter contient un commentaire `// TODO (Prénom)` qui explique ce qu'il faut faire.

## ▶️ Lancer le projet

**IntelliJ IDEA :** *File → Open* → choisir le dossier `Prjt_Parking`.
- Si `src` n'est pas en bleu : clic droit sur `src` → *Mark Directory as → Sources Root*.
- *File → Project Structure → SDK* : choisir un JDK 8 ou plus récent.
- Lancer `parking.Main`.

**En ligne de commande :**
```bash
javac -d out src/parking/*.java src/parking/*/*.java
java -cp out parking.Main
```

## 🤝 Travailler ensemble

Voir [CONTRIBUTING.md](CONTRIBUTING.md).
