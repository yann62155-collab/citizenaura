# Citizen Aura (citizenaura) — NeoForge 21.1.215 / MC 1.21.1 / Java 21

## Installation
- **Serveur** : `citizenaura`, `particlestorm` et `ars_nouveau` dans le dossier `mods`.
- **Joueurs PC** : les mêmes trois mods (via le launcher). Ils voient les effets lumineux ParticleStorm (format Bedrock, textures Ars Nouveau).
- **Joueurs console (Xbox via Geyser)** et PC sans ParticleStorm : rien à installer, ils voient la version en particules vanilla.

Sans ParticleStorm sur le serveur, tout le monde voit la version vanilla.

## Commandes (admin, permission niveau 2 / OP)
- `/aura donner <joueur> <couleur> [style]` — un seul joueur à la fois, ex : `/aura donner Ishawakiii or orbite`
- Deux couleurs qui alternent : `/aura donner <joueur> 5AB4FF+1E3A8A eclair` (bleu ciel + bleu foncé)
- `/aura retirer <joueur>`
- `/aura vider` — retire toutes les auras
- `/aura liste`
- `/aura couleurs`

Couleurs : rouge, bleu, vert, jaune, or, orange, violet, rose, cyan, blanc, noir, argent, arcenciel — ou hexa `ff8800`.
Styles : `orbite` (lueur + petites particules qui tournent, par défaut), `spirale`, `halo`, `eclair`, `foudre` (petits éclairs très fins qui crépitent), `foudre_calme` (un éclair fin de temps en temps).

Les effets ParticleStorm sont dans `assets/citizenaura/particle_definitions/` (un fichier par effet, modifiable avec l'éditeur de ParticleStorm).

Les auras sont sauvegardées dans le monde (`data/citizenaura.dat`) et cachées si le joueur est invisible ou en spectateur.

## Compilation
Pousser sur GitHub (ex : yann62155-collab/citizenaura) : GitHub Actions compile et publie le .jar en Release.
