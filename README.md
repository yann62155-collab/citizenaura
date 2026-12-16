# Citizen Aura — NeoForge 21.1.215 / Minecraft 1.21.1 / Java 21

Citizen Aura évolue vers un système d'auras géométriques 3D.
Le serveur conserve les affectations et les couleurs ; les clients Java qui ont installé le mod dessinent les anneaux runiques et rubans animés. Cette branche remplace le rendu par particules vanilla.

## Installation

- Le mod doit être installé sur le serveur et sur les clients Java qui doivent afficher les auras.
- Un joueur Bedrock via Geyser ne peut pas exécuter le renderer NeoForge Java. Cette branche ne lui affiche donc pas encore les auras ; une intégration Bedrock par pack de ressources sera étudiée séparément.
- Ne remplace pas encore le JAR de production : cette branche est expérimentale et doit passer une compilation et un test en jeu avant déploiement.

## Commandes administrateur (permission niveau 2 / OP)

- `/aura donner <joueur> <couleur> [style]`
- `/aura admin couleur <joueur> <HEX>` — couleur libre, par exemple `#36B9FF`
- `/aura admin reset <joueur>`
- `/aura retirer <joueur>`
- `/aura vider`
- `/aura liste`
- `/aura couleurs`

Les couleurs acceptent les noms français ou un code HEX à six caractères. Les commandes sont protégées par la permission OP de niveau 2.

## Styles

- `orbite` : anneaux géométriques, repères verticaux et sceau runique au sol.
- `spirale` : doubles rubans hélicoïdaux animés.
- `halo` : anneaux superposés et marques runiques.
- `eclair` : rubans hélicoïdaux, arcs électriques et ramifications.
- `dragon` : ailes spectrales animées, crête et queue draconique.

L'intensité et le rayon du rendu réagissent à la vitesse de déplacement.

Les affectations manuelles restent prioritaires sur les affectations automatiques via `CitizenAuraApi`, afin de préserver l'intégration CitizenFactions.

## Compilation

Minecraft 1.21.1, NeoForge 21.1.215 et Java 21. Compiler avec le wrapper Gradle du dépôt. Cette branche reste expérimentale tant que le build de la dernière révision et les tests en jeu ne sont pas validés.


### Nouveau style draconique expérimental

Le style `dragon` ajoute des ailes spectrales animées, une crête et une queue lumineuse. Exemple : `/aura donner <joueur> #168CFF dragon`. Les effets restent dessinés côté client Java ; aucun rendu équivalent Bedrock n'est inclus.


## Réglages d'apparence (administrateurs OP)

Les réglages manuels sont sauvegardés avec l'aura du joueur et synchronisés aux clients Java.
Les valeurs numériques sont bornées côté serveur et à nouveau contrôlées côté client pour éviter les paramètres extrêmes.

- `/aura admin apparence <joueur> secondaire <HEX>` — couleur secondaire.
- `/aura admin apparence <joueur> taille <valeur>` — de 0.25 à 3.
- `/aura admin apparence <joueur> intensite <valeur>` — de 0.1 à 1.5.
- `/aura admin apparence <joueur> vitesse <valeur>` — de 0.25 à 3.

Exemple : `/aura admin apparence Yann secondaire #FFFFFF`.
Les auras automatiques créées par CitizenFactions conservent les réglages par défaut ; les commandes ci-dessus ciblent les auras manuelles.
