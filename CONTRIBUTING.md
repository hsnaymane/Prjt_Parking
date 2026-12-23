# 🤝 Guide complet de travail sur GitHub (Branche unique `main`)

Pour garder les choses simples, **toute l'équipe travaille directement sur la branche `main`** (pas de création de branches ni de Pull Requests).  
En contrepartie, **tout le monde doit suivre les étapes ci-dessous à la lettre** pour éviter les erreurs de Push/Pull et ne jamais écraser le code d'une camarade.

---

## 🛡️ 1. Règles d'organisation anti-conflits (TRÈS IMPORTANT)

### Règle n°1 — Chacune ne modifie QUE ses propres fichiers
| Ordre | Qui | Fichier(s) autorisé(s) | Quand commencer ? |
|---|---|---|---|
| **1** | **Chef de projet** | `model/*`, `exception/*` | Déjà fait ✅ |
| **2** | **Nada** | `src/parking/service/Parking.java` | Dès maintenant |
| **3** | **Manar** | `src/parking/stats/ParkingStatistiques.java` | Après le push de **Nada** |
| **4** | **Nawal** | `src/parking/concurrent/VehiculeTask.java` et `SimulationParking.java` | Après le push de **Nada** |
| **5** | **Sophia** | `src/parking/service/Parking.java` (synchronisation) | Après les pushs de **Nada** et **Nawal** |
| **6** | **Chef de projet** | `src/parking/Main.java` (menu final) | Après tout le monde |

> ⚠️ **Ne modifiez pas `Main.java` (ou remettez-le comme avant avant de committer)** si vous l'utilisez juste pour tester votre code : si deux personnes modifient `Main.java` en même temps, Git bloquera le Push avec un conflit ! *(Astuce : pour tester votre partie sans conflit, remettez `Main.java` propre avant de committer, ou testez puis ne cochez PAS `Main.java` au moment du Commit).*

### Règle n°2 — Le protocole du groupe WhatsApp (« Jeton de Push »)
1. **Avant de commencer à coder :** fais **TOUJOURS un `Pull`** pour récupérer la dernière version.
2. **Ne jamais coder à deux en même temps sur le même fichier** (`Parking.java` : Nada finit et pousse tout son travail **avant** que Sophia ne commence).
3. **Si Manar et Nawal codent le même jour :** comme vos fichiers sont différents (`stats/` vs `concurrent/`), vous pouvez coder chacune sur votre PC, **MAIS ne poussez pas à la même minute** :
   - Avant de pousser, envoie sur WhatsApp : *« Je vais faire un push »*.
   - La deuxième attend le message *« Push terminé ✅ »*, fait **Commit → Pull → Push**, et tout se fusionne automatiquement sans erreur !
4. **Interdiction de pousser du code avec une croix rouge (erreur de compilation)** : vérifie toujours que `Main.java` se lance avant de pousser.

---

## 🟣 2. Guide clic par clic pour ECLIPSE

### A. Première configuration (une seule fois)
1. **Activer UTF-8 (pour éviter les accents cassés `Ã©`) :**
   - Menu du haut : **Window → Preferences**
   - Ouvrir **General → Workspace**
   - En bas dans *Text file encoding*, cocher **Other : `UTF-8`** → cliquer sur **Apply and Close**.
2. **Créer ton Token GitHub (obligatoire, le mot de passe GitHub ne marche pas dans Eclipse) :**
   - Sur https://github.com : clique sur ta photo en haut à droite → **Settings**.
   - Tout en bas du menu de gauche : **Developer settings → Personal access tokens → Tokens (classic)**.
   - Clique sur **Generate new token → Generate new token (classic)**.
   - Mets un nom (ex. `Eclipse`), coche la case **`repo`**, puis clique en bas sur **Generate token**.
   - **Copie le code `ghp_...`** et garde-le dans un bloc-notes ( ce sera ton *Password* dans Eclipse).
3. **Importer le projet si ce n'est pas encore fait :**
   - **File → Import… → Git → Projects from Git → Next → Clone URI → Next**.
   - Dans **URI**, colle : `https://github.com/hsnaymane/Prjt_Parking.git`
   - Dans *Authentication* : **User** = ton pseudo GitHub, **Password** = ton token `ghp_...`, coche *Store in Secure Store* → **Next**.
   - Vérifie que `main` est coché → **Next** → note le dossier *Directory* (ex. `C:\Users\...\git\Prjt_Parking`) → **Next**.
   - Choisis **Import using the New Project wizard** → **Finish**.
   - Choisis **Java → Java Project → Next** :
     - *Project name* : `Prjt_Parking`
     - **Décoche** *Use default location*, clique sur **Browse…** et choisis le dossier cloné (`...\git\Prjt_Parking`).
     - **Décoche** *Create module-info.java file* en bas.
     - Clique sur **Finish**.
   - *(Si Eclipse affiche une erreur "Connecting Git team provider failed")* : ferme la fenêtre, puis dans *Package Explorer* fais **clic droit sur `Prjt_Parking` → Team → Share Project… → Git → Next → coche "Use or create repository in parent folder of project" → sélectionne `.git` → Finish**.
   - Vérifie qu'il est bien écrit **`Prjt_Parking [Prjt_Parking main]`** dans *Package Explorer*.

---

### B. Quoi cliquer à chaque séance de travail sur ECLIPSE

#### Étape 1 — Récupérer le travail des autres AVANT de toucher au code (`Pull`)
1. Dans *Package Explorer* (à gauche), fais **clic droit sur le dossier du projet `Prjt_Parking`**.
2. Clique sur **Team → Pull** *(celui sans les trois petits points)*.
3. Une fenêtre s'affiche avec le résumé → clique sur **Close** (ou **OK**).

#### Étape 2 — Coder et tester ta partie
1. Ouvre uniquement ton fichier (ex. `Parking.java` pour Nada) et complète tes `// TODO`.
2. Enregistre (`Ctrl + S`). Vérifie qu'il n'y a **aucune icône rouge** dans le projet.
3. Teste en faisant **clic droit sur `src/parking/Main.java` → Run As → Java Application**.

#### Étape 3 — Envoyer ton travail sur GitHub (`Commit` puis `Pull` puis `Push`)
1. **Clic droit sur le projet `Prjt_Parking` → Team → Commit…**
   *(L'onglet **Git Staging** s'ouvre en bas de l'écran).*
2. Dans la case **Unstaged Changes** (en haut à gauche de *Git Staging*) :
   - Sélectionne **uniquement tes fichiers modifiés** (ex. `Parking.java`) et clique sur l'icône **`+`** verte (ou glisse-les vers **Staged Changes** juste en dessous).
   - ⚠️ *Ne mets PAS `Main.java` dans Staged Changes si tu as juste fait un petit test brouillon dedans (fais clic droit dessus → Replace With → HEAD Revision pour annuler ton brouillon).*
3. Dans la case **Commit Message** (à droite), écris une phrase claire décrivant ce que tu as fait :
   - Exemple : `Nada : implémentation de entrer, sortir et calculerTarif`
4. Clique d'abord sur le bouton **Commit** *(pas encore Commit and Push !)*.
5. Par sécurité, refais **clic droit sur le projet `Prjt_Parking` → Team → Pull** (au cas où une camarade aurait poussé pendant que tu codais).
6. Maintenant, envoie sur GitHub : **clic droit sur le projet `Prjt_Parking` → Team → Push to origin**.
   - Si Eclipse demande les identifiants : **User** = ton pseudo GitHub, **Password** = ton token `ghp_...`.
   - Vérifie que la fenêtre finale affiche bien **`main -> main`** (et pas *rejected*), puis clique sur **Close**.
7. Va sur https://github.com/hsnaymane/Prjt_Parking, actualise la page (`F5`) pour voir ton message de commit, puis envoie sur WhatsApp : *« Push terminé ✅ »*.

---

## 🟠 3. Guide clic par clic pour INTELLIJ IDEA

### A. Première configuration (une seule fois)
1. Ouvre IntelliJ IDEA.
2. Sur l'écran d'accueil, clique sur **Get from VCS** *(ou dans le menu : **File → New → Project from Version Control…**)*.
3. Dans **URL**, colle : `https://github.com/hsnaymane/Prjt_Parking.git` → clique sur **Clone**.
4. Si IntelliJ demande de se connecter à GitHub, clique sur **Log In via GitHub…** et autorise dans le navigateur.
5. Une fois le projet ouvert :
   - Vérifie en bas à droite (ou en haut à gauche) que la branche active est **`main`**.
   - Si le dossier `src` n'est pas bleu : **clic droit sur `src` → Mark Directory as → Sources Root**.
   - Si un bandeau jaune dit *No SDK* : clique sur **Setup SDK** en haut à droite et choisis ton JDK (ex. Java 17 ou 21).

---

### B. Quoi cliquer à chaque séance de travail sur INTELLIJ IDEA

#### Étape 1 — Récupérer le travail des autres AVANT de toucher au code (`Pull`)
1. Dans la barre de menu tout en haut, clique sur **Git → Update Project…** *(ou la flèche bleue vers le bas en haut à droite, ou `Ctrl + T`)*.
2. Garde **Merge incoming changes into the current branch** coché → clique sur **OK**.

#### Étape 2 — Coder et tester ta partie
1. Modifie uniquement le(s) fichier(s) de ta tâche.
2. Ouvre `src/parking/Main.java` et clique sur le triangle vert **▶** à côté de `public static void main` → **Run 'Main.main()'** pour vérifier que tout compile.

#### Étape 3 — Envoyer ton travail sur GitHub (`Commit` → `Update` → `Push`)
1. Ouvre l'onglet **Commit** tout à gauche d'IntelliJ *(ou menu **Git → Commit…** / `Ctrl + K`)*.
2. Dans la liste **Changes** :
   - **Coche uniquement tes fichiers** (ex. `ParkingStatistiques.java`).
   - *(Si tu as touché à `Main.java` juste pour tester, clic droit sur `Main.java` → **Rollback…** pour le remettre propre).*
3. Dans la zone de texte en bas, écris ton message :
   - Exemple : `Manar : statistiques avec l'API Stream`
4. Clique sur le bouton bleu **Commit**.
5. Par sécurité, fais **Git → Update Project… → OK** (`Ctrl + T`) pour vérifier que personne n'a poussé entre-temps.
6. Fais **Git → Push…** *(ou `Ctrl + Shift + K`)* → vérifie qu'on voit `main -> origin : main` → clique sur **Push**.
7. Vérifie sur https://github.com/hsnaymane/Prjt_Parking que ton commit apparaît, puis préviens le groupe WhatsApp : *« Push terminé ✅ »*.

---

## 🚑 4. Que faire en cas d'erreur ?

| Message d'erreur | Cause | Solution exacte |
|---|---|---|
| **`rejected - non-fast-forward`** | Une camarade a poussé sur GitHub avant toi, ton PC est en retard. | 1. Assure-toi d'avoir fait **Commit** de ton travail.<br>2. Fais **Team → Pull** (Eclipse) ou **Git → Update Project** (IntelliJ).<br>3. Refais **Push to origin** / **Git → Push**. |
| **`not authorized` / `Authentication failed`** | Invitation GitHub non acceptée, ou mot de passe utilisé au lieu du Token. | 1. Accepte l'invitation sur https://github.com/hsnaymane/Prjt_Parking/invitations.<br>2. Dans Eclipse : *Window → Preferences → General → Security → Secure Storage → Contents → GIT → supprimer github.com*, puis utilise ton token `ghp_...`. |
| **`Checkout conflict` / `Dirty worktree`** lors d'un Pull | Tu as modifié un fichier localement sans le committer, et le même fichier a changé sur GitHub. | Soit fais d'abord **Commit** de ton fichier puis **Pull** ; soit si ta modif était juste un test inutile, fais **Clic droit sur le fichier → Replace With → HEAD Revision** (Eclipse) / **Rollback** (IntelliJ), puis refais **Pull**. |
| **Je ne vois rien sur GitHub après mon Push** | Tu as fait *Push* sans avoir fait **Commit** avant (ou tes fichiers étaient restés dans *Unstaged Changes*). | Regarde s'il y a un `>` devant ton fichier dans Eclipse : ouvre **Team → Commit…**, déplace le fichier dans **Staged Changes** (`+`), écris un message et clique sur **Commit and Push**. |
