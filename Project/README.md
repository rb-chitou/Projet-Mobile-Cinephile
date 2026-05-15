# Cinéphile - Exploration de films, Quiz et Recommandations

## 1. Fonctionnalités

### Recherche
<!-- Capture d'écran -->

### Détails d'un film
<!-- Capture d'écran -->

### Watchlist

L'écran Watchlist permet à l'utilisateur de créer et gérer ses listes de films. Il peut créer une nouvelle watchlist via le bouton +, la renommer ou la supprimer. En cliquant sur une watchlist, il accède à la liste de ses films.

![Watchlist](screenshots/watchlist.png)

### Détails d'une Watchlist

Cet écran affiche tous les films d'une watchlist. Chaque film est présenté avec son affiche et son année de sortie. L'utilisateur peut supprimer un film de la liste ou cliquer dessus pour voir ses détails complets.

![Watchlist Details](screenshots/watchlist_details.png)

### Quiz
<!-- Capture d'écran -->

### Recommandations

L'écran Recommandations propose une liste de films personnalisée basée sur les films favoris et notés par l'utilisateur. L'algorithme récupère les films similaires à chaque film aimé via l'API TMDB, les classe par fréquence d'apparition, et affiche les 20 meilleurs résultats. En cliquant sur un film, l'utilisateur accède à sa page de détails.

![Recommendations](screenshots/recommendations.png)

---

## 2. Architecture

### Diagramme

<!-- Ajouter le diagramme d'architecture ici -->

### Choix d'implémentation

L'application suit une architecture **MVVM** (Model-View-ViewModel) :

- **Model** : base de données Room (watchlists, films, quiz) + API TMDB via Retrofit
- **View** : Fragments (un par écran) + layouts XML
- **ViewModel** : un ViewModel par fragment, gère l'état de l'interface et la logique métier

La **navigation** est gérée par le Navigation Component avec une `BottomNavigationView`.

La **base de données locale** utilise Room avec les tables suivantes :
- `movies` — films sauvegardés par l'utilisateur (favoris, notés)
- `watchlists` — watchlists créées par l'utilisateur
- `watchlist_movie_cross_ref` — relation many-to-many entre watchlists et films
- `quiz` — quiz associés aux watchlists

Le **chargement des images** est géré par Glide.

---

## 3. Problèmes non résolus

<!-- Lister les problèmes restants ici -->

---

## 4. Historique Git

![Commits 1](screenshots/commits1.png)
![Commits 2](screenshots/commits2.png)

### Commits significatifs

- **"Implement recommendation screen with custom algorithm based on favorites and ratings"** — implémentation d'un algorithme de recommandation personnalisé basé sur les films favoris et notés, utilisant les films similaires de l'API TMDB.

<!--  ajoute ici un commentaire sur 1 ou 2 de tes commits significatifs -->

---

## 5. Contributions

### Rofick Chitou

J'ai principalement travaillé sur la gestion des watchlists et les recommandations. Mes contributions incluent les classes `WatchlistFragment`, `WatchlistAdapter`, `WatchlistViewModel`, `WatchlistDetailsFragment`, `WatchlistDetailsAdapter`, `WatchlistDetailsViewModel`, `RecommendationFragment`, `RecommendationAdapter` et `RecommendationViewModel`. J'ai également contribué au thème visuel de l'application.

La fonctionnalité dont je suis le plus fier est le thème sombre rouge inspiré de Netflix, qui donne à l'application une identité visuelle cohérente et soignée.

La partie la plus difficile a été la navigation entre les fragments, notamment le passage d'arguments (comme l'identifiant de la watchlist) entre les écrans via le Navigation Component. J'ai dû bien comprendre le fonctionnement du `nav_graph.xml` et des `bundleOf` pour faire communiquer les fragments correctement.

Ce projet m'a permis de mieux comprendre la programmation mobile Android, notamment l'architecture MVVM et le cycle de vie des fragments, ce qui m'a surpris par sa complexité comparé au développement web.

Ma contribution estimée est de 50%.

### Ecris ta contribution Ici

