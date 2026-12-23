# Citizen Aura (citizenaura) — NeoForge 21.1.215 / MC 1.21.1 / Java 21

Mod **serveur uniquement** : à mettre dans le dossier `mods` du serveur BoxToPlay, rien à installer chez les joueurs.
Particules vanilla envoyées par le serveur → visibles par les joueurs PC **et** console (Xbox via Geyser).

## Commandes (admin, permission niveau 2 / OP)
- `/aura donner <joueur> <couleur> [style]` — un seul joueur à la fois, ex : `/aura donner Ishawakiii or orbite`
- Deux couleurs qui alternent : `/aura donner <joueur> 5AB4FF+1E3A8A eclair` (bleu ciel + bleu foncé)
- `/aura retirer <joueur>`
- `/aura vider` — retire toutes les auras
- `/aura liste`
- `/aura couleurs`

Couleurs : rouge, bleu, vert, jaune, or, orange, violet, rose, cyan, blanc, noir, argent, arcenciel — ou hexa `ff8800`.
Styles : `orbite` (lueur + petites particules qui tournent, par défaut), `spirale`, `halo`, `eclair`, `foudre` (petits éclairs très fins qui crépitent), `foudre_calme` (un éclair fin de temps en temps).

Les auras sont sauvegardées dans le monde (`data/citizenaura.dat`) et cachées si le joueur est invisible ou en spectateur.

## Compilation
Pousser sur GitHub (ex : yann62155-collab/citizenaura) : GitHub Actions compile et publie le .jar en Release.
