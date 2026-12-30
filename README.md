# 🅿️ Système de gestion de parking intelligent

Projet du module **Programmation Avancée (Java)**, EMSI, 4ᵉ année.

Simulation d'un parking où plusieurs véhicules entrent et sortent en même temps.
Le projet met en pratique :

| Notion | Utilisation dans le projet |
|---|---|
| **Streams** | Rechercher les places libres, calculer les recettes, filtrer les véhicules |
| **Threads** | Plusieurs véhicules entrent et sortent simultanément |
| **Synchronisation** | Empêcher l'attribution d'une place déjà occupée |

---

## 👥 Équipe, ordre de passage et répartition

| Ordre | Membre | Partie | Fichiers autorisés (sur `main`) | Statut | Détail de la tâche |
|---|---|---|---|---|---|
| **1** | **Chef de projet** | Modèle POO & Exceptions | `model/*`, `exception/*` | ✅ Terminé | [Voir détails](#-étape-1--6--chef-de-projet-modèle--intégration-finale) |
| **2** | **Nada** | Logique métier du parking | `service/Parking.java` | ✅ Terminé | [Voir détails](#-étape-2--nada--logique-métier-parking-mono-thread) |
| **3** | **Manar** | **Streams** & Statistiques | `stats/ParkingStatistiques.java` | ✅ Terminé | [Voir détails](#-étape-3--manar--api-streams--statistiques) |
| **4** | **Nawal** | **Threads** & Simulation | `concurrent/VehiculeTask.java`, `SimulationParking.java` | ✅ Terminé | [Voir détails](#-étape-4--nawal--threads--simulation-concurrente) |
| **5** | **Sophia** | **Synchronisation** | `service/Parking.java` (sécurisation multi-thread) | ✅ Terminé | [Voir détails](#-étape-5--sophia--synchronisation--sécurité-thread-safe) |
| **6** | **Chef de projet** | Menu console & Intégration | `Main.java`, `README.md` | ✅ Terminé | [Voir détails](#-étape-1--6--chef-de-projet-modèle--intégration-finale) |

> 📊 **Rapport de revue de code, d'intégration finale et explication détaillée du menu (`Main.java`) :** consultez **[RAPPORT_INTEGRATION.md](RAPPORT_INTEGRATION.md)**.  
> **Branche unique :** Toute l'équipe travaille directement sur `main` en suivant la règle **`Pull` avant de coder → Coder uniquement ses fichiers → `Commit` → `Pull` → `Push`**.  
> 👉 **Guide clic par clic Eclipse & IntelliJ (Pull / Commit / Push sans erreur) :** cliquez sur l'onglet **Contributing** en haut (ou ouvrez [CONTRIBUTING.md](CONTRIBUTING.md)).

---

## 📁 Structure du projet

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

---

## 📋 Cahier des tâches détaillé par membre

### 👤 Étape 1 & 6 — Chef de projet (Modèle + Intégration finale)

#### Étape 1 (Déjà réalisée ✅)
- Création de l'architecture en packages, du `.gitignore` (IntelliJ + Eclipse) et des guides Git.
- **Modèle (`parking.model`) :** `TypeVehicule` (enum avec tarif horaire : Moto 5 DH, Voiture 10 DH, Camion 20 DH), `Vehicule` (classe abstraite avec `equals`/`hashCode` sur l'immatriculation), `Voiture`, `Moto`, `Camion`, `Place`, `Ticket` (identifiant `AtomicInteger`, calcul de durée).
- **Exceptions (`parking.exception`) :** `ParkingException`, `ParkingPleinException`, `PlaceOccupeeException`, `VehiculeIntrouvableException`.

#### Étape 6 (À la fin, directement sur `main` après un `Pull`)
- Construire dans `Main.java` un menu console interactif (`Scanner`) :
  1. Afficher l'état des places du parking.
  2. Entrée manuelle d'un véhicule (choix du type + immatriculation).
  3. Sortie manuelle d'un véhicule (calcul durée + affichage montant payé).
  4. Lancer la simulation multi-threads (travail de Nawal + Sophia).
  5. Afficher toutes les statistiques Streams (travail de Manar).
  0. Quitter.
- Vérifier la cohérence globale et préparer le scénario de démonstration pour le prof.

---

### 👤 Étape 2 — Nada : Logique métier `Parking` (mono-thread)

- **Ordre de passage :** Dès que l'étape 1 est sur `main` (faire `Pull` avant de commencer).
- **Fichier :** `src/parking/service/Parking.java`
- **Attention :** Ne pas modifier les signatures publiques des méthodes existantes.

#### Méthodes à implémenter
1. **`Ticket entrer(Vehicule vehicule) throws ParkingPleinException`**
   - Vérifier que `vehicule != null` (sinon `throw new IllegalArgumentException(...)`).
   - Vérifier qu'aucun ticket en cours (`estEnCours()`) n'a déjà la même immatriculation.
   - Chercher la première place de `places` telle que `place.peutAccueillir(vehicule)` vaut `true`.
   - Si aucune place n'est disponible → `throw new ParkingPleinException(vehicule.getType());`.
   - Occuper la place (`place.occuper(vehicule)`), créer `new Ticket(vehicule, place)`, l'ajouter à `tickets` et retourner le ticket.
2. **`double sortir(String immatriculation) throws VehiculeIntrouvableException`**
   - Nettoyer la chaîne (`immatriculation.trim().toUpperCase()`).
   - Chercher dans `tickets` le ticket où `ticket.estEnCours()` est vrai et où l'immatriculation correspond.
   - S'il n'existe pas → `throw new VehiculeIntrouvableException(immatriculation);`.
   - Prendre `LocalDateTime heureSortie = LocalDateTime.now();`, calculer `Duration.between(ticket.getHeureEntree(), heureSortie)`, puis `double montant = calculerTarif(duree, ticket.getVehicule().getType());`.
   - Appeler `ticket.cloturer(heureSortie, montant)` puis `ticket.getPlace().liberer()`, et retourner `montant`.
3. **`double calculerTarif(Duration duree, TypeVehicule type)`**
   - Règle : toute heure entamée est due, **minimum 1 heure**.
   - Calcul conseillé : `long heures = Math.max(1, (long) Math.ceil(duree.toMinutes() / 60.0));` puis `heures * type.getTarifHoraire()`.

#### Tests à valider avant Commit & Push
- Faire entrer 3 véhicules, afficher l'état du parking, en faire sortir un et vérifier que la place redevient libre.
- Vérifier que `ParkingPleinException` est bien levée quand un type de place est saturé, et `VehiculeIntrouvableException` lors d'une sortie invalide.

---

### 👤 Étape 3 — Manar : API Streams & Statistiques

- **Ordre de passage :** Après le push de Nada (faire `Pull` avant de commencer).
- **Fichier :** `src/parking/stats/ParkingStatistiques.java`
- **Règle d'or :** **Zéro boucle `for` / `while`** — tout doit être écrit avec l'API `Stream`, les lambdas et `Collectors`.

#### Méthodes à implémenter
1. **`List<Place> placesLibres()`**
   - Filtrer `parking.getPlaces().stream()` avec `Place::estLibre` et collecter en liste.
2. **`Map<TypeVehicule, Long> placesLibresParType()`**
   - Filtrer les places libres puis grouper : `Collectors.groupingBy(Place::getType, Collectors.counting())`.
3. **`double recetteTotale()`**
   - Sur `parking.getTickets().stream()`, filtrer les tickets terminés (`t -> !t.estEnCours()`), puis `.mapToDouble(Ticket::getMontant).sum()`.
4. **`Map<TypeVehicule, Double> recetteParType()`**
   - Sur les tickets terminés, grouper avec `Collectors.groupingBy(t -> t.getVehicule().getType(), Collectors.summingDouble(Ticket::getMontant))`.
5. **`List<Vehicule> vehiculesParType(TypeVehicule type)`**
   - Partir des tickets **en cours** (`Ticket::estEnCours`), extraire le véhicule (`map(Ticket::getVehicule)`), filtrer par `type`, collecter en liste.
6. **`List<Vehicule> vehiculesGaresDepuisPlusDe(Duration duree)`**
   - Sur les tickets en cours, filtrer `t -> t.getDuree().compareTo(duree) > 0`, transformer en `Vehicule` et collecter en liste.
7. **`Optional<Ticket> stationnementLePlusLong()`**
   - Sur tous les tickets : `.max(Comparator.comparing(Ticket::getDuree))`.
8. **`double tauxOccupation()`**
   - Retourner `0.0` si le parking n'a aucune place ; sinon compter les places non libres via `.stream().filter(p -> !p.estLibre()).count()` et calculer `(occupees * 100.0) / total`.
9. **Bonus conseillé : `void afficherStatistiques()`**
   - Méthode d'affichage formaté récapitulant tous les indicateurs pour le menu final.

#### Tests à valider avant Commit & Push
- Tester toutes les méthodes sur un parking vide (pas d'erreur ni de division par zéro) puis après plusieurs entrées/sorties de motos, voitures et camions.

---

### 👤 Étape 4 — Nawal : Threads & Simulation concurrente

- **Ordre de passage :** Après le push de Nada (faire `Pull` avant de commencer).
- **Fichiers :** `src/parking/concurrent/VehiculeTask.java` et `src/parking/concurrent/SimulationParking.java`

#### Travail à réaliser
1. **`VehiculeTask implements Runnable`**
   - Dans `run()` :
     1. Récupérer le nom du thread courant (`Thread.currentThread().getName()`).
     2. Appeler `Ticket t = parking.entrer(vehicule);` et afficher un log clair indiquant le thread, le véhicule et le numéro de place attribué.
     3. Faire dormir le thread une durée aléatoire (ex. entre `300` et `1500` ms avec `ThreadLocalRandom.current().nextInt(300, 1501)`) via `Thread.sleep(...)` pour simuler le stationnement.
     4. Appeler `double montant = parking.sortir(vehicule.getImmatriculation());` et afficher la sortie + le montant payé.
     5. Capturer `ParkingException` (afficher un message clair si le parking est plein) et `InterruptedException` (`Thread.currentThread().interrupt()`).
2. **`SimulationParking`**
   - Implémenter `lancer(List<Vehicule> vehicules, int nombreThreads)` :
     - Créer un `ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);`.
     - Soumettre une `VehiculeTask` pour chaque véhicule de la liste.
     - Appeler `pool.shutdown();` puis `pool.awaitTermination(1, TimeUnit.MINUTES);`.
   - Ajouter une méthode utilitaire `List<Vehicule> genererFlotte(int nombre)` qui crée un mélange de `Voiture`, `Moto` et `Camion` avec des immatriculations uniques.
   - *(Bonus TD)* Ajouter une démonstration avec `Callable<Double>` et `Future<Double>` (chaque tâche retourne le montant payé, et la simulation additionne les `future.get()`).

#### Tests à valider avant Commit & Push
- Lancer 15 véhicules simultanément sur un petit parking (ex. 5 places) avec 8 threads, vérifier l'exécution parallèle dans les logs et observer le comportement concurrent avant la synchronisation de Sophia.

---

### 👤 Étape 5 — Sophia : Synchronisation & Sécurité Thread-Safe

- **Ordre de passage :** Après les pushs de Nada et Nawal (faire `Pull` avant de commencer !).
- **Fichier principal :** `src/parking/service/Parking.java` (et adaptation éventuelle de `VehiculeTask`)

#### Travail à réaliser
1. **Empêcher la double attribution d'une place (section critique)**
   - Sécuriser `entrer(...)`, `sortir(...)` et `ajouterPlaces(...)` pour qu'aucune place ne puisse jamais être attribuée à deux threads en même temps.
   - Sécuriser `getPlaces()` et `getTickets()` en retournant une copie défensive (`Collections.unmodifiableList(new ArrayList<>(places))`) prise sous verrou, pour éviter toute `ConcurrentModificationException` quand Manar exécute ses Streams pendant une simulation.
2. **Mettre en place l'attente sur parking plein (`ReentrantLock` + `Condition` ou `synchronized` + `wait`/`notifyAll`)**
   - Ajouter `Ticket entrerAvecAttente(Vehicule vehicule, long timeoutMs) throws ParkingPleinException, InterruptedException` :
     - Utiliser une boucle `while` tant qu'aucune place compatible n'est libre et que le délai n'est pas dépassé → mettre le thread en attente (`wait` ou `condition.await`) en affichant qu'il patiente à la barrière.
     - Dans `sortir(...)`, réveiller les threads en attente (`notifyAll()` ou `condition.signalAll()`) dès que la place est libérée.
     - Si le temps d'attente dépasse `timeoutMs`, lever `ParkingPleinException`.
   - Astuce appréciée en soutenance : utiliser `new ReentrantLock(true)` (verrou équitable *FIFO*) pour servir les véhicules dans leur ordre d'arrivée.
3. **Vérification anti-collision**
   - Dans `Place.occuper(Vehicule)` ou dans `Parking`, vérifier que la place est bien libre avant de l'occuper (sinon lever `PlaceOccupeeException` / `IllegalStateException`) afin de prouver sur un test de 30+ threads qu'aucune double attribution n'arrive jamais.

#### Tests à valider avant Commit & Push
- Lancer 30 véhicules simultanés sur 5 places avec `entrerAvecAttente` : les véhicules patientent quand c'est plein, entrent dès qu'une place se libère, 0 exception de concurrence, et toutes les places reviennent à l'état `libre` à la fin de la simulation.

---

## ▶️ Lancer le projet

**IntelliJ IDEA :** *File → Open* → choisir le dossier `Prjt_Parking`.
- Si `src` n'est pas en bleu : clic droit sur `src` → *Mark Directory as → Sources Root*.
- *File → Project Structure → SDK* : choisir un JDK 8 ou plus récent.
- Lancer `parking.Main`.

**Eclipse** (Git est déjà intégré via EGit, rien à installer) :
1. *Window → Preferences → General → Workspace → Text file encoding* : **UTF-8** (sinon les accents s'affichent mal).
2. *File → Import → Git → Projects from Git → Clone URI* → coller l'URL du dépôt → se connecter avec un *Personal Access Token*.
3. Choisir `main`, puis **Import using the New Project wizard** → *Java Project* (décocher *Use default location*, pointer vers le dossier cloné, et **Don't Create** `module-info.java`).
4. Lancer `parking.Main` : clic droit → *Run As → Java Application*.

**En ligne de commande :**
```bash
javac -d out src/parking/*.java src/parking/*/*.java
java -cp out parking.Main
```

---

## 🤝 Guide Git / GitHub (Eclipse & IntelliJ)

Cliquez sur l'onglet **Contributing** en haut de cette page ou consultez [CONTRIBUTING.md](CONTRIBUTING.md).
