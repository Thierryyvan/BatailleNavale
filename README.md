# Bataille Navale

A Java implementation of the classic Battleship game, featuring a Swing graphical interface, a text-based player, and computer-controlled opponents.

## 🇫🇷 Présentation

**Bataille Navale** est une adaptation du jeu classique de bataille navale développée en Java. Le projet permet de configurer une partie en choisissant la taille de la grille, les noms des joueurs et le type de chaque joueur.

L'application propose une interface graphique avec deux grilles (attaque et défense), ainsi que des joueurs contrôlés depuis le terminal ou par l'ordinateur.

### Fonctionnalités

- Configuration de la taille de la grille (de 3 à 25 dans l'interface de lancement).
- Choix du nom et du type de chaque joueur.
- Joueur graphique avec sélection des tirs par clic.
- Joueur texte avec saisie des coordonnées dans le terminal (ex. : `B7`).
- Joueur automatique avec tirs aléatoires.
- IA de niveau moyen qui tente d'explorer les cases voisines après avoir touché un navire.
- Placement automatique des navires.
- Détection des tirs à l'eau, des navires touchés et des navires coulés.
- Affichage des résultats et détection de la fin de partie.

### Technologies

- **Java** (projet Eclipse configuré avec JavaSE-14)
- **Java Swing** et **AWT** pour l'interface graphique
- **Programmation orientée objet** : joueurs, navires, coordonnées et grilles

### Organisation du code

| Classe | Rôle |
| --- | --- |
| `BatailleNavale` | Fenêtre de configuration et lancement d'une partie. |
| `Joueur` | Classe abstraite définissant le déroulement d'une partie et le comportement commun des joueurs. |
| `JoueurGraphique`, `JoueurTexte`, `JoueurAuto` | Différents types de joueurs. |
| `JoueurAutoNiveau2` | IA qui examine des cases voisines après un tir réussi. |
| `GrilleNavale` | Gestion des navires, des tirs et de l'état de la grille. |
| `GrilleGraphique`, `GrilleNavaleGraphique` | Représentation graphique des grilles. |
| `Navire` | Position, taille et état d'un navire. |
| `Coordonnee` | Représentation et validation des coordonnées. |

Les ressources graphiques et sonores sont placées dans le package `batailleNavale`, à côté des fichiers Java.

### Prérequis

- JDK 14 (version configurée dans le projet Eclipse).
- Eclipse IDE avec le support Java.

### Lancer le jeu avec Eclipse

1. Cloner le dépôt :

   ```bash
   git clone https://github.com/Thierryyvan/BatailleNavale.git
   ```

2. Dans Eclipse, choisir **File → Import → Existing Projects into Workspace**.
3. Sélectionner le dossier du dépôt cloné et importer le projet.
4. Vérifier que le projet utilise un JDK compatible avec la configuration JavaSE-14.
5. Ouvrir `src/batailleNavale/BatailleNavale.java`.
6. Exécuter la méthode `main` avec **Run As → Java Application**.

La fenêtre de configuration permet ensuite de choisir la taille de la grille et le type de chaque joueur avant de lancer la partie.

---

## 🇬🇧 English

**Bataille Navale** is a Java implementation of the classic Battleship game. Players can configure the board size, choose player names, and select human or computer-controlled opponents.

### Features

- Configurable board size (3 to 25 in the launch window).
- Graphical player using mouse clicks to select shots.
- Text-based player using coordinates entered in the terminal (e.g. `B7`).
- Random computer opponent.
- Medium-level AI that explores neighboring cells after a successful hit.
- Automatic ship placement.
- Hit, miss, and sunk-ship detection.
- Game-over detection and result notifications.

### Tech stack

- **Java** (Eclipse project configured for JavaSE-14)
- **Java Swing** and **AWT**
- Object-oriented design

### Project structure

- `BatailleNavale`: game setup window and game launch.
- `Joueur`: abstract player and turn-management logic.
- `JoueurGraphique`, `JoueurTexte`, `JoueurAuto`: player implementations.
- `JoueurAutoNiveau2`: medium-level computer opponent.
- `GrilleNavale` and graphical grid classes: board and shot management.
- `Navire` and `Coordonnee`: ship and coordinate models.

### Run the project

Import the cloned repository into Eclipse as an existing Java project, make sure a JDK compatible with JavaSE-14 is selected, then run `batailleNavale.BatailleNavale` as a Java Application.

## Project status

This repository is an academic Java project. The README documents the current implementation; build automation and automated tests can be added as future improvements.
