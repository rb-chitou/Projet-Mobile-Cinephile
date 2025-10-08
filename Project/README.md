# Project *Cinephile* - Movie Exploration, Quiz and Recommendation

## Objective

Develop an app that uses the Tmdb (The Movie DataBase) API to allow users to:

- Search for movies
- Give a rating to movies between 0.5 and 5 stars
- Mark movies as favorite
- Manage watchlists
- Create and play quiz based on  watchlists
- Obtain personnalized recommandations based on the rated movies and the favorite movies of the user

## Submission guidelines

- This project must be completed in pairs
- You can develop your project in the `Project` folder of your `mobile-application-development` git repository
- Don't forget to commit and push your final project 
- Fill this shared document and indicate your pair composition and the link to your repository: 

   https://docs.google.com/spreadsheets/d/1HbTrgBWY8-53fcP5GtN0TQsmmDUWrpjo09ZOncKiOyw/edit?gid=0#gid=0

- Project deadline: **28th November 10:00PM**. Any commits made after this deadline will not be considered
- Projects demonstrations will be held the **1st December**. A schedule with your presentation time will be provided.

## Report and video

* A report must be provided in a `README.md` file and should include the three following sections:

   - A first section summarizing the functionalities of your app and including some illustrative screenshots.

   - A second, more technical section describing your app architecture using a diagram and explaining the implementation choices made.

   - A third section outlining the technical problems that are remain unsolved.

   - A screenshot of your git commit history (showing author names) including a
   brief commentary on 2-3 significant commits (e.g. improving a feature, fixing a bug, refactoring code, etc.)

   **Each team member must write their own paragraph** (150-200 words) describing:

   - Your specific contributions to the codebase (with file/class names)
   - One feature you're particularly proud of and why
   - One thing you struggled with and how your partner helped (or didn't)
   - What you learned about Android development that surprised you
   - Estimated percentage of contribution to the project

* A video file of maximum 2 minutes that includes:

   - a live screen recording of your app in action, presenting its main features
   - your voice explaining the demonstrated features
    
## Demonstration (December 1st)

During your presentation, you will be asked to:
- Explain specific lines of code chosen randomly from your project
- Modify a small feature live (e.g., change the color of a button, add a new field to a data class, etc.)

Be prepared to answer questions about your code and the design choices you made.


## Specifications

The app is composed of a **single activity** and **multiple fragments**. Each screen of the app is hosted by a dedicated fragment.
The navigation between the screens is based on a **bottom navigation bar**. 

The app is composed of the following elements:

### Search screen

The search screen enables the user to search for movies.
It is composed of:

  - a search bar
  - a filtering system enabling to search by title, by year, by movie director, by genre, by actors etc.
  - a button to launch the search

The results are displayed in a `RecyclerView` under the search button. The items should be displayed as a **scrollable grid**. 

Items should display:
- the movie poster as an image
- the movie title
- the movie director
- the release date.

When an item is clicked, the details of the item are displayed in the "Details screen"

When an item is long clicked, the item is added to the **current watchlist**.


### Details screen

This screen shows detailed informations regarding a specific movie.
This screen should include:
- movie poster, title, synopsis, release date, director, cast, etc.
- a rating system (`RatingBar`) allowing users to rate the movie from 0.5 to 5 stars (by 0.5 increments)
- a button to mark/unmark the movie as favorite
- a button to add/remove the movie to/from the current watchlist

### Watchlist screen

This screen manages the watchlists of the user.
It should display the list of the existing watchlists, including the current watchlist.
At each time, there is always a current watchlist (eventually empty if this is the first time the app is launched).
You should implement a mechanism enabling the user to change the current watchlist.
Each watchlist has a name that is generated automatically, but that can be changed by the user.

When a watchlist is clicked, the list of its movies is displayed in the "Watchlist details screen"

### Watchlist details screen

This screen displays the list of the movies of a watchlist.
A movie can be removed from the watchlist by clicking on a delete icon.
When an item is clicked, the details of the item are displayed in the "Details screen".

### Quiz screen

The screen allows the user to list, create, manage the local quiz.
A quiz is associated to a watchlist.

When the user clicks on a quiz, it displays a dedicated screen with all the informations on a specific quiz:

- Name of the quiz
- Name of the watchlist associated to the quiz
- A button to launch the quiz

The questions are generated automatically:
- each question refer to a movie of the associated watchlist (for example: "what is the release date of "Rambo" movie?", "what is the main actress of "Titanic" movie?", "what is the main director of "Alien" movie?, ...)
- your are free to implement your own strategy to generate  questions.

### Recommandation screen

This screen displays a list of recommended movies based on the favorite movies and the rated movies of the user.
The recommandation must not be based on the Tmdb API recommandation system, but on your **own algorithm**.
It's up to you to define the algorithm used to provide recommandations.

### Local database

The watchlists and quiz are stored in a local app database (you can use Room).

## Implementation choices 

Some screens are not described in detail: it’s up to you to propose implementation options.

## Mandatory features

Your project must:

- be developed for Android using native code (Kotlin)
- be robust to configuration changes
- contain at least one RecyclerView 
- contain at least one ViewModel
- use fragments for navigation between screens
- contain a local SQLite database
- use Retrofit to access the Tmdb API
- be based on a MVVM architecture
- propose a quiz generation algorithm
- propose a recommandation algorithm based on the favorite movies of the user


## Optional Advanced Features

### Quiz
- A scoring system
- A history of played quiz with the corresponding scores
- A timer for each question, and a scoring system based on the time taken to answer
- Different types of questions (multiple choice, open-ended questions, ...)
- Different levels of difficulty for the questions
- Different game modes (timed quiz, survival mode, ...)

### Offline mode

   - Cache recent searches or playlists for offline access.  

