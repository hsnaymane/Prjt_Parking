# 📊 Rapport de Revue de Code, d'Intégration Finale & Guide du Menu (`Main.java`)

Ce document récapitule le travail réalisé par toute l'équipe, la **revue d'intégration menée par le chef de projet (Étape 6)** pour harmoniser les modules en environnement multi-threads, ainsi que le **fonctionnement détaillé du menu console final** en vue de notre réunion et de la soutenance.

---

## 🌟 1. Bilan du travail de l'équipe

L'assemblage des différentes parties montre une excellente maîtrise des concepts du module **Programmation Avancée** : toutes les briques s'emboîtent proprement, respectent les contrats définis à l'étape 1 et passent les tests de charge concurrente sans aucune collision.

- **Aymane (Chef de projet — Étapes 1 & 6) :** Conception de l'architecture en couches (`model`, `exception`, `service`, `stats`, `concurrent`), modélisation POO polymorphe (`Vehicule`, `Place`, `Ticket`, exceptions métier), coordination Git, revue de code transversale, harmonisation inter-modules et développement du menu interactif final (`Main.java`).
- **Nada (Étape 2 — Logique métier `Parking`) :** Implémentation claire et structurée du cycle de vie complet d'un stationnement (`entrer`, `sortir`, `calculerTarif`), contrôle des doublons d'immatriculation et déclenchement précis des exceptions métier (`ParkingPleinException`, `VehiculeIntrouvableException`).
- **Manar (Étape 3 — API Streams `ParkingStatistiques`) :** Réalisation 100 % fonctionnelle (zéro boucle `for`/`while`) couvrant filtres, agrégations numériques (`mapToDouble().sum()`), regroupements avancés (`Collectors.groupingBy` avec `counting` et `summingDouble`), recherche d'extremum (`max` + `Optional`) et gestion propre du cas d'un parking vide.
- **Nawal (Étape 4 — Threads & Simulation `VehiculeTask`, `SimulationParking`) :** Mise en œuvre complète du parallélisme avec `Runnable`, gestion d'un pool `ExecutorService`, arrêt contrôlé (`shutdown` / `awaitTermination`), générateur de flotte variée, et excellente initiative avec `lancerAvecRecette` utilisant `Callable<Double>` et `Future<Double>`.
- **Sophia (Étape 5 — Synchronisation `Parking`) :** Sécurisation multi-threads de très bon niveau grâce à un `ReentrantLock(true)` équitable (FIFO), file d'attente sur `Condition` (`entrerAvecAttente` avec boucle `while` contre les réveils intempestifs et `awaitNanos`), réveil par `signalAll()`, et copies défensives sur `getPlaces()` / `getTickets()`.

> [!NOTE]
> Lors des tests d'intégration sur une vague concurrente de 12 véhicules lancés sur 8 threads pour seulement 4 places, **aucune double attribution ne s'est produite**, et la recette remontée par les `Future<Double>` de Nawal tombe exactement au centime près sur la recette calculée par les `Streams` de Manar (**140.0 DH**).

---

## 🛠️ 2. Revue de code & Optimisations d'intégration (Chef de projet)

Lorsque plusieurs modules développés séparément sont réunis dans une application **multi-threads interactive**, le rôle du chef de projet est de vérifier les **zones de contact entre les modules** et les **cas limites d'utilisation**.  
Sans dénaturer le code de chacune, quatre ajustements ciblés de robustesse ont été appliqués lors de l'intégration :

### Ajustement 1 — Validation défensive à la sortie et précision horaire à la seconde
- **Fichier concerné :** [`src/parking/service/Parking.java`](src/parking/service/Parking.java#L153-L191)
- **Constat lors de la revue :**
  1. Dans `sortir(String immatriculation)`, l'appel direct à `immatriculation.trim()` pouvait provoquer un `NullPointerException` si une entrée `null` arrivait, et une saisie vide dans le menu console verrouillait inutilement le parking pour parcourir les tickets.
  2. Dans `calculerTarif(Duration duree, TypeVehicule type)`, `duree.toMinutes()` tronquait les secondes : un stationnement de **1 h 00 min 30 s** était converti en `60 minutes` (`60 / 60.0 = 1.0`), facturant **1 heure au lieu de 2**, alors que la règle métier stipule que *toute heure entamée est due*.
- **Solution appliquée :** Ajout d'un garde-fou immédiat (`IllegalArgumentException`) avant l'acquisition du verrou, et calcul du plafond horaire à la seconde près via `duree.toSeconds() / 3600.0`.

```java
// AVANT
public double sortir(String immatriculation) throws VehiculeIntrouvableException {
    String immat = immatriculation.trim().toUpperCase();
    verrou.lock();
    // ...
}

public double calculerTarif(Duration duree, TypeVehicule type) {
    long heures = Math.max(1, (long) Math.ceil(duree.toMinutes() / 60.0));
    return heures * type.getTarifHoraire();
}
```

```java
// APRÈS (harmonisation intégration)
public double sortir(String immatriculation) throws VehiculeIntrouvableException {
    if (immatriculation == null || immatriculation.trim().isEmpty()) {
        throw new IllegalArgumentException("Immatriculation obligatoire");
    }
    String immat = immatriculation.trim().toUpperCase();
    verrou.lock();
    // ...
}

public double calculerTarif(Duration duree, TypeVehicule type) {
    long heures = Math.max(1, (long) Math.ceil(duree.toSeconds() / 3600.0));
    return heures * type.getTarifHoraire();
}
```

---

### Ajustement 2 — Cohérence d'instantané (*snapshot*) et formatage des statistiques
- **Fichier concerné :** [`src/parking/stats/ParkingStatistiques.java`](src/parking/stats/ParkingStatistiques.java#L89-L116)
- **Constat lors de la revue :**
  1. `tauxOccupation()` appelait `parking.getPlaces()` **deux fois** (une fois pour `size()`, une seconde fois pour `.stream()`). En contexte concurrent, chaque appel crée une nouvelle copie sous verrou : si la capacité change entre les deux lignes, le numérateur et le dénominateur ne correspondent plus au même instantané.
  2. L'affichage brut d'un `double` pouvait produire `33.333333333333336 %` dans le menu.
- **Solution appliquée :** Capture d'une seule référence locale `List<Place> places = parking.getPlaces();` (un seul verrouillage, cohérence garantie) et formatage propre à une décimale (`%.1f %%`).

```java
// AVANT
public double tauxOccupation() {
    int total = parking.getPlaces().size();
    if (total == 0) return 0.0;
    long occupees = parking.getPlaces().stream().filter(p -> !p.estLibre()).count();
    return (occupees * 100.0) / total;
}
```

```java
// APRÈS (harmonisation intégration)
public double tauxOccupation() {
    List<Place> places = parking.getPlaces(); // Instantané unique
    int total = places.size();
    if (total == 0) return 0.0;
    long occupees = places.stream().filter(p -> !p.estLibre()).count();
    return (occupees * 100.0) / total;
}
```

---

### Ajustement 3 — Garantie de fermeture du pool de threads (`try / finally`)
- **Fichier concerné :** [`src/parking/concurrent/SimulationParking.java`](src/parking/concurrent/SimulationParking.java#L37-L71)
- **Constat lors de la revue :** Dans `lancer(...)` et `lancerAvecRecette(...)`, `fermer(pool)` était appelé en fin de méthode sans bloc `finally` (avec un petit import dupliqué en en-tête). Si une interruption (`InterruptedException`) survenait pendant l'attente d'un `Future.get()`, le thread quittait la méthode sans appeler `pool.shutdown()`, laissant les threads du pool actifs en mémoire et bloquant l'arrêt de la JVM.
- **Solution appliquée :** Encapsulation systématique dans un bloc `try { ... } finally { fermer(pool); }` (en cohérence avec le `try / finally` utilisé par Sophia pour `ReentrantLock`) et nettoyage des imports.

```java
// APRÈS (harmonisation intégration)
ExecutorService pool = Executors.newFixedThreadPool(nombreThreads);
List<Future<Double>> resultats = new ArrayList<>();
try {
    for (Vehicule v : vehicules) {
        VehiculeTask task = new VehiculeTask(parking, v);
        Callable<Double> callable = () -> task.stationner();
        resultats.add(pool.submit(callable));
    }
    // ... récupération des résultats ...
    return total;
} finally {
    fermer(pool); // Exécuté dans 100 % des cas, même si interruption
}
```

---

### Ajustement 4 — Visibilité mémoire inter-threads (`volatile`) entre Synchronisation et Streams
- **Fichiers concernés :** [`src/parking/model/Place.java`](src/parking/model/Place.java#L13) et [`src/parking/model/Ticket.java`](src/parking/model/Ticket.java#L19-L20)
- **Constat lors de la revue (jonction Sophia ↔ Manar) :** `getPlaces()` et `getTickets()` renvoient une copie défensive de la liste sous verrou (ce qui évite parfaitement `ConcurrentModificationException`), puis les Streams de Manar lisent les champs `Place.vehicule`, `Ticket.heureSortie` et `Ticket.montant` en dehors du verrou. En Java multi-threads, sans `volatile`, un cœur processeur peut lire une valeur restée dans son cache local.
- **Solution appliquée :** Déclaration en `volatile` des champs modifiés dynamiquement (`vehicule`, `heureSortie`, `montant`), garantissant que toute mise à jour par un thread de simulation est immédiatement visible par les Streams de statistiques.

> [!IMPORTANT]
> **Point technique à connaître pour la soutenance (ordre d'affichage console) :**  
> En simulation multi-threads, il est possible d'apercevoir dans la console `[thread-7] entre, place 3` une ligne juste avant `[thread-4] sort, payé 10.0 DH`. **Il ne s'agit pas d'une collision :** dans `Parking.sortir()`, `thread-4` a bien libéré la place 3 et appelé `signalAll()` avant de relâcher le `ReentrantLock`. `thread-7` a alors acquis le verrou légitimement et exécuté son `System.out.println` (situé hors du verrou dans `VehiculeTask`) une fraction de milliseconde avant celui de `thread-4`. Savoir expliquer ce détail au professeur montrera une vraie compréhension de la concurrence !

---

## 🖥️ 3. Fonctionnement détaillé du Menu Console (`Main.java`)

La classe [`src/parking/Main.java`](src/parking/Main.java) constitue la couche de présentation et d'orchestration finale : elle relie tous les packages autour d'une boucle interactive robuste.

### Architecture d'exécution

```mermaid
flowchart TD
    Init["Initialisation : Parking EMSI (2 Motos, 5 Voitures, 1 Camion) + Stats + Simulation"] --> Loop["Boucle principale : afficherMenu() + lireEntier()"]
    Loop -->|"Choix 1"| Opt1["État des places : parking.afficherEtat() + stats.placesLibres()"]
    Loop -->|"Choix 2"| Opt2["Entrée manuelle : creerVehicule() -> parking.entrer()"]
    Loop -->|"Choix 3"| Opt3["Sortie manuelle : parking.sortir() -> affichage tarif"]
    Loop -->|"Choix 4"| Opt4["Simulation multi-threads : genererFlotte() -> lancerAvecRecette()"]
    Loop -->|"Choix 5"| Opt5["Tableau de bord Streams : afficherStatistiques() + filtres"]
    Loop -->|"Choix 6"| Opt6["Extension capacité : parking.ajouterPlaces()"]
    Loop -->|"Choix 0"| Quit["Arrêt propre & fermeture du Scanner (try-with-resources)"]
    Opt1 --> Loop
    Opt2 --> Loop
    Opt3 --> Loop
    Opt4 --> Loop
    Opt5 --> Loop
    Opt6 --> Loop
```

### Choix de conception du menu
1. **Instance partagée unique ([`Main.java` L27-L34](src/parking/Main.java#L27-L34)) :** `Parking`, `ParkingStatistiques` et `SimulationParking` partagent la même référence de parking (configurée par défaut avec `2 MOTO`, `5 VOITURE`, `1 CAMION`). Toute action manuelle ou simulée se reflète immédiatement dans les statistiques.
2. **Saisie clavier anti-crash `lireEntier(...)` ([`Main.java` L202-L217](src/parking/Main.java#L202-L217)) :** Au lieu de `scanner.nextInt()` (qui fait planter le programme avec `InputMismatchException` si l'on tape une lettre), toutes les saisies passent par `scanner.nextLine().trim()` avec conversion protégée et **valeurs par défaut** (appuyer sur *Entrée* dans la simulation lance directement `12` véhicules sur `6` threads).
3. **Couverture à 100 % des fonctionnalités de l'équipe :**
   - **Options 1, 2, 3 & 6 :** démontrent le modèle POO, le polymorphisme (`Moto`, `Voiture`, `Camion`), la tarification et les exceptions personnalisées (**Aymane & Nada**).
   - **Option 4 (Simulation multi-threads) :** lance simultanément la flotte concurrente via `ExecutorService` + `Callable`/`Future` (**Nawal**), déclenche la mise en attente équitable à la barrière via `ReentrantLock` / `Condition` (**Sophia**), puis compare la recette retournée par les `Future` avec la recette cumulée calculée par les `Streams` (**Manar**).
   - **Option 5 (Statistiques & filtres) :** appelle `afficherStatistiques()` ainsi que les filtres interactifs `vehiculesParType(...)` et `vehiculesGaresDepuisPlusDe(...)`, exposant **chacune des 8 méthodes Streams de Manar**.

---

## 🎯 4. Scénario de démonstration recommandé (Réunion & Soutenance — 3 min)

> [!TIP]
> Suivre cet ordre précis permet de démontrer chaque exigence du sujet en moins de 3 minutes :

1. **Option `2` (Entrée manuelle)** → Type `3` (`CAMION`), immatriculation `9999-C-1` : l'unique place camion (place 8) est attribuée.
2. **Option `2` une seconde fois** → Type `3` (`CAMION`), immatriculation `8888-C-2` : démonstration en direct de `ParkingPleinException` (*« Aucune place libre pour le type CAMION »*).
3. **Option `5` (Statistiques Streams)** → Filtre durée `0` seconde : affiche `12,5 %` d'occupation et retrouve le camion garé grâce aux Streams.
4. **Option `3` (Sortie manuelle)** → Immatriculation `9999-C-1` : libération de la place 8 et facturation de **20.0 DH**.
5. **Option `4` (Simulation multi-threads)** → Appuyer deux fois sur **Entrée** (`12` véhicules, `6` threads) : plusieurs véhicules entrent et sortent en parallèle, les camions excédentaires patientent à la barrière puis passent dès qu'une place se libère, et les deux calculs de recette (`Callable/Future` = `140.0 DH`, `Streams cumulé` = `160.0 DH`) concordent parfaitement.
6. **Option `5` (Statistiques finales)** → Montre le retour à `0,0 %` d'occupation, la recette ventilée par type (`groupingBy`) et le plus long stationnement (`Optional`).
