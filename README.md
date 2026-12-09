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

- **Java 14** (version cible de compilation).
- **Java Swing** et **AWT** pour l'interface graphique.
- **Maven** pour la gestion des dépendances et la construction.
- **JUnit 5** pour les tests automatisés.
- **JaCoCo** pour mesurer la couverture des tests.
- **GitHub Actions** pour l'intégration continue.

### Prérequis

Pour lancer la version distribuée :
- Java 14 ou une version ultérieure.

Pour compiler le projet depuis les sources :
- JDK 14 ou une version ultérieure.
- Maven 3.6 ou une version ultérieure.

Aucun IDE n'est nécessaire pour lancer le fichier JAR.

### Télécharger et lancer le jeu

1. Ouvrir la section [Releases](https://github.com/Thierryyvan/BatailleNavale/releases) du dépôt.
2. Télécharger le fichier `bataille-navale-1.0.0.jar) associé à la version publiée.
3. Ouvrir un terminal dans le dossier contenant le fichier.
4. Exécuter :

   ```bash
   java -jar bataille-navale-1.0.0.jar
   ```

La fenêtre de configuration permet ensuite de choisir la taille de la grille, les noms et les types des joueurs.

### Compiler et lancer depuis les sources

Cloner le dépôt :

```bash
git clone https://github.com/Thierryyvan/BatailleNavale.git
cd BatailleNavale
```

Construire le projet et exécuter les tests :

```bash
mvn clean verify
```

Le JAR autonome est généré dans le dossier `target`. Pour le lancer :

```bash
java -jar target/bataille-navale-1.0.0.jar
```

### Lancer avec Eclipse (facultatif)

Importer le dépôt comme projet Maven existant dans Eclipse, puis exécuter la classe `batailleNavale.BatailleNavale).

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

Les ressources graphiques et sonores sont placées dans le package `batailleNavale), à côté des fichiers Java.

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

- **Java 14** (compilation target).
- **Java Swing** and **AWT**.
- **Maven** for dependency management and builds.
- **JUnit 5** for automated tests.
- **JaCoCo** for test coverage reports.
- **GitHub Actions** for continuous integration.

### Requirements

To run the packaged application:
- Java 14 or later.

To build from source:
- JDK 14 or later.
- Maven 3.6 or later.

No IDE is required to run the JAR.

### Download and run

1. Visit the repository's [Releases](https://github.com/Thierryyvan/BatailleNavale/releases) page.
2. Download `bataille-navale-1.0.0.jar) from the published release.
3. Open a terminal in the folder containing the downloaded file.
4. Run:

   ```bash
   java -jar bataille-navale-1.0.0.jar
   ```

### Build from source

```bash
git clone https://github.com/Thierryyvan/BatailleNavale.git
cd BatailleNavale
mvn clean verify
java -jar target/bataille-navale-1.0.0.jar
```

The standalone JAR is generated in the `target` directory.

### Project structure

- `BatailleNavale`: game setup window and game launch.
- `Joueur`: abstract player and turn-management logic.
- `JoueurGraphique`, `JoueurTexte`, `JoueurAuto`: player implementations.
- `JoueurAutoNiveau2`: medium-level computer opponent.
- `GrilleNavale` and graphical grid classes: board and shot management.
- `Navire` and `Coordonnee`: ship and coordinate models.
