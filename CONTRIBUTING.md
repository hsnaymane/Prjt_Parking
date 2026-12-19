# Guide de contribution (Git / GitHub)

## Première fois
1. Accepter l'invitation GitHub (reçue par e-mail).
2. IntelliJ → *File → New → Project from Version Control* → coller l'URL du dépôt.

## À chaque fois que c'est ton tour
```bash
git checkout main
git pull                              # récupérer le travail des autres
git checkout -b feature/<ta-partie>   # ex. feature/service, feature/streams, feature/threads, feature/sync
```
Code ta partie, puis :
```bash
git add .
git commit -m "Streams : recette totale et places libres"
git push -u origin feature/<ta-partie>
```
Sur GitHub, ouvre une **Pull Request** vers `main`. Une autre personne la relit, puis on la fusionne (*Merge*).
Ensuite, préviens la personne suivante sur le groupe.

(Tout ça se fait aussi dans IntelliJ, menu *Git* : *Pull*, *New Branch*, *Commit*, *Push*.)

## Règles
- ❌ Pas de push direct sur `main`.
- ✅ Le projet doit **compiler** avant chaque push.
- ✅ Ne pas modifier les signatures publiques des autres sans prévenir l'équipe.
- ✅ Des petits commits, avec des messages clairs en français.
- ✅ Ne pas committer `out/`, `.idea/` ni `*.iml` (déjà dans `.gitignore`).

## En cas de conflit
IntelliJ propose *Resolve Conflicts* : on choisit ligne par ligne ce qu'on garde.
En cas de doute, on demande à la personne concernée avant de supprimer son code.
