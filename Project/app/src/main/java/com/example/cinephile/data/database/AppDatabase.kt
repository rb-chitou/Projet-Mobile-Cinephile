package com.example.cinephile.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cinephile.data.database.dao.MovieDao
import com.example.cinephile.data.database.dao.QuizDao
import com.example.cinephile.data.database.dao.WatchlistDao
import com.example.cinephile.data.database.entities.MovieEntity
import com.example.cinephile.data.database.entities.QuizEntity
import com.example.cinephile.data.database.entities.WatchlistEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        WatchlistEntity::class,
        MovieEntity::class,
        QuizEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun watchlistDao(): WatchlistDao
    abstract fun movieDao(): MovieDao
    abstract fun quizDao(): QuizDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cinephile_database"
                )
                    .addCallback(DatabaseCallback())  // ← Callback pour pré-remplir
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Callback appelé au premier lancement
     * Pré-remplit la BDD avec une liste de films populaires
     */
    private class DatabaseCallback : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            // Pré-remplir la BDD en arrière-plan
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prepopulateDatabase(database.movieDao())
                }
            }
        }

        /**
         * Liste de films pré-enregistrés
         * Ces films seront disponibles pour TOUS les utilisateurs dès l'installation
         */
        private suspend fun prepopulateDatabase(movieDao: MovieDao) {

            // Liste de 20 films populaires classiques
            val movies = listOf(
                MovieEntity(
                    id = 550,
                    title = "Fight Club",
                    posterPath = "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg",
                    releaseDate = "1999-10-15",
                    overview = "A ticking-time-bomb insomniac and a slippery soap salesman channel primal male aggression into a shocking new form of therapy.",
                    director = "David Fincher",
                    cast = "Brad Pitt, Edward Norton, Helena Bonham Carter",
                    watchlistId = null  // Pas encore dans une watchlist
                ),
                MovieEntity(
                    id = 155,
                    title = "The Dark Knight",
                    posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
                    releaseDate = "2008-07-18",
                    overview = "Batman raises the stakes in his war on crime with the help of Lt. Jim Gordon and District Attorney Harvey Dent.",
                    director = "Christopher Nolan",
                    cast = "Christian Bale, Heath Ledger, Aaron Eckhart",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 27205,
                    title = "Inception",
                    posterPath = "/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg",
                    releaseDate = "2010-07-16",
                    overview = "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea.",
                    director = "Christopher Nolan",
                    cast = "Leonardo DiCaprio, Joseph Gordon-Levitt, Ellen Page",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 278,
                    title = "The Shawshank Redemption",
                    posterPath = "/q6y0Go1tsGEsmtFryDOJo3dEmqu.jpg",
                    releaseDate = "1994-09-23",
                    overview = "Two imprisoned men bond over a number of years, finding solace and eventual redemption through acts of common decency.",
                    director = "Frank Darabont",
                    cast = "Tim Robbins, Morgan Freeman",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 238,
                    title = "The Godfather",
                    posterPath = "/3bhkrj58Vtu7enYsRolD1fZdja1.jpg",
                    releaseDate = "1972-03-24",
                    overview = "The aging patriarch of an organized crime dynasty transfers control of his clandestine empire to his reluctant son.",
                    director = "Francis Ford Coppola",
                    cast = "Marlon Brando, Al Pacino, James Caan",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 424,
                    title = "Schindler's List",
                    posterPath = "/sF1U4EUQS8YHUYjNl3pMGNIQyr0.jpg",
                    releaseDate = "1993-12-15",
                    overview = "In German-occupied Poland during World War II, industrialist Oskar Schindler gradually becomes concerned for his Jewish workforce.",
                    director = "Steven Spielberg",
                    cast = "Liam Neeson, Ben Kingsley, Ralph Fiennes",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 240,
                    title = "The Godfather: Part II",
                    posterPath = "/hek3koDUyRQk7FIhPXsa6mT2Zc3.jpg",
                    releaseDate = "1974-12-20",
                    overview = "The early life and career of Vito Corleone in 1920s New York City is portrayed, while his son expands the family empire.",
                    director = "Francis Ford Coppola",
                    cast = "Al Pacino, Robert De Niro, Robert Duvall",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 372058,
                    title = "Your Name",
                    posterPath = "/q719jXXEzOoYaps6babgKnONONX.jpg",
                    releaseDate = "2016-08-26",
                    overview = "Two strangers find themselves linked in a bizarre way. When a connection forms, will distance be the only thing to keep them apart?",
                    director = "Makoto Shinkai",
                    cast = "Ryunosuke Kamiki, Mone Kamishiraishi",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 129,
                    title = "Spirited Away",
                    posterPath = "/39wmItIWsg5sZMyRUHLkWBcuVCM.jpg",
                    releaseDate = "2001-07-20",
                    overview = "During her family's move to the suburbs, a sullen 10-year-old girl wanders into a world ruled by gods, witches, and spirits.",
                    director = "Hayao Miyazaki",
                    cast = "Rumi Hiiragi, Miyu Irino",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 497,
                    title = "The Green Mile",
                    posterPath = "/velWPhVMQeQKcxggNEU8YmIo52R.jpg",
                    releaseDate = "1999-12-10",
                    overview = "The lives of guards on Death Row are affected by one of their charges: a black man accused of child murder and possessing supernatural powers.",
                    director = "Frank Darabont",
                    cast = "Tom Hanks, Michael Clarke Duncan, David Morse",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 13,
                    title = "Forrest Gump",
                    posterPath = "/arw2vcBveWOVZr6pxd9XTd1TdQa.jpg",
                    releaseDate = "1994-07-06",
                    overview = "The presidencies of Kennedy and Johnson, the events of Vietnam, Watergate and other historical events unfold through the perspective of an Alabama man.",
                    director = "Robert Zemeckis",
                    cast = "Tom Hanks, Robin Wright, Gary Sinise",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 680,
                    title = "Pulp Fiction",
                    posterPath = "/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg",
                    releaseDate = "1994-10-14",
                    overview = "The lives of two mob hitmen, a boxer, a gangster and his wife intertwine in four tales of violence and redemption.",
                    director = "Quentin Tarantino",
                    cast = "John Travolta, Uma Thurman, Samuel L. Jackson",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 769,
                    title = "GoodFellas",
                    posterPath = "/aKuFiU82s5ISJpGZp7YkIr3kCUd.jpg",
                    releaseDate = "1990-09-19",
                    overview = "The story of Henry Hill and his life in the mob, covering his relationship with his wife and his partners in crime.",
                    director = "Martin Scorsese",
                    cast = "Robert De Niro, Ray Liotta, Joe Pesci",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 346,
                    title = "Seven Samurai",
                    posterPath = "/8OKmBV5BUFzmozIC3pPWKHy17kx.jpg",
                    releaseDate = "1954-04-26",
                    overview = "A veteran samurai recruits six others to help defend a farming village from marauding bandits.",
                    director = "Akira Kurosawa",
                    cast = "Toshiro Mifune, Takashi Shimura",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 12477,
                    title = "Grave of the Fireflies",
                    posterPath = "/k9tv1rXZbOhH7eiCk4XZcGrfUCJ.jpg",
                    releaseDate = "1988-04-16",
                    overview = "A tragic story of a young brother and sister trying to survive during the final days of World War II.",
                    director = "Isao Takahata",
                    cast = "Tsutomu Tatsumi, Ayano Shiraishi",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 389,
                    title = "12 Angry Men",
                    posterPath = "/ow3wq89wM8qd5X7hWKxiRfsFf9C.jpg",
                    releaseDate = "1957-04-10",
                    overview = "A jury holdout attempts to prevent a miscarriage of justice by forcing his colleagues to reconsider the evidence.",
                    director = "Sidney Lumet",
                    cast = "Henry Fonda, Lee J. Cobb, Martin Balsam",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 19404,
                    title = "Dilwale Dulhania Le Jayenge",
                    posterPath = "/2CAL2433ZeIihfX1Hb2139CX0pW.jpg",
                    releaseDate = "1995-10-20",
                    overview = "A young man and woman fall in love on a European vacation but their parents want them to marry others.",
                    director = "Aditya Chopra",
                    cast = "Shah Rukh Khan, Kajol",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 122,
                    title = "The Lord of the Rings: The Return of the King",
                    posterPath = "/rCzpDGLbOoPwLjy3OAm5NUPOTrC.jpg",
                    releaseDate = "2003-12-17",
                    overview = "Gandalf and Aragorn lead the World of Men against Sauron's army to draw his gaze from Frodo and Sam.",
                    director = "Peter Jackson",
                    cast = "Elijah Wood, Viggo Mortensen, Ian McKellen",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 429,
                    title = "The Good, the Bad and the Ugly",
                    posterPath = "/bX2xnavhMYjWDoZp1VM6VnU1xwe.jpg",
                    releaseDate = "1966-12-23",
                    overview = "A bounty hunting scam joins two men in an uneasy alliance against a third in a race to find a fortune in gold.",
                    director = "Sergio Leone",
                    cast = "Clint Eastwood, Eli Wallach, Lee Van Cleef",
                    watchlistId = null
                ),
                MovieEntity(
                    id = 496243,
                    title = "Parasite",
                    posterPath = "/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg",
                    releaseDate = "2019-05-30",
                    overview = "All unemployed, the Kim family takes peculiar interest in the wealthy Park family.",
                    director = "Bong Joon-ho",
                    cast = "Song Kang-ho, Lee Sun-kyun, Cho Yeo-jeong",
                    watchlistId = null
                )
            )

            // Insérer tous les films dans la BDD
            movies.forEach { movie ->
                movieDao.insert(movie)
            }
        }
    }
}