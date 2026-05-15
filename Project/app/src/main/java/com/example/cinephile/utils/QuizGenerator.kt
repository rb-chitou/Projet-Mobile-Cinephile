package com.example.cinephile.utils

import com.example.cinephile.data.database.entities.MovieEntity

/**
 * Générateur automatique de questions de quiz
 */
object QuizGenerator {

    data class Question(
        val questionText: String,
        val correctAnswer: String,
        val wrongAnswers: List<String>,
        val movieTitle: String
    )

    /**
     * Générer des questions à partir d'une liste de films
     * 3 types de questions : Année, Réalisateur, Acteurs
     */
    fun generateQuestions(movies: List<MovieEntity>): List<Question> {
        if (movies.isEmpty()) return emptyList()

        val questions = mutableListOf<Question>()

        movies.forEach { movie ->
            // Question 1: Année de sortie
            if (movie.releaseDate != null && movie.releaseDate.length >= 4) {
                val year = movie.releaseDate.take(4)
                questions.add(
                    Question(
                        questionText = "En quelle année est sorti \"${movie.title}\" ?",
                        correctAnswer = year,
                        wrongAnswers = generateWrongYears(year, movies),
                        movieTitle = movie.title
                    )
                )
            }

            // Question 2: Réalisateur
            if (!movie.director.isNullOrBlank()) {
                questions.add(
                    Question(
                        questionText = "Qui a réalisé \"${movie.title}\" ?",
                        correctAnswer = movie.director,
                        wrongAnswers = generateWrongDirectors(movie.director, movies),
                        movieTitle = movie.title
                    )
                )
            }

            // Question 3: Acteurs
            if (!movie.cast.isNullOrBlank()) {
                val firstActor = movie.cast.split(",").firstOrNull()?.trim()
                if (firstActor != null) {
                    questions.add(
                        Question(
                            questionText = "Qui joue dans \"${movie.title}\" ?",
                            correctAnswer = firstActor,
                            wrongAnswers = generateWrongActors(firstActor, movies),
                            movieTitle = movie.title
                        )
                    )
                }
            }
        }

        return questions.shuffled() // Mélanger les questions
    }

    /**
     * Générer 3 mauvaises années
     */
    private fun generateWrongYears(correctYear: String, allMovies: List<MovieEntity>): List<String> {
        val wrongYears = mutableSetOf<String>()
        val year = correctYear.toIntOrNull() ?: 2000

        // Années proches
        wrongYears.add((year - 2).toString())
        wrongYears.add((year + 3).toString())
        wrongYears.add((year - 5).toString())

        return wrongYears.take(3)
    }

    /**
     * Générer 3 mauvais réalisateurs depuis d'autres films
     */
    private fun generateWrongDirectors(correctDirector: String, allMovies: List<MovieEntity>): List<String> {
        val wrongDirectors = allMovies
            .mapNotNull { it.director }
            .filter { it != correctDirector && it.isNotBlank() }
            .distinct()
            .shuffled()
            .take(3)

        // Si pas assez, ajouter des réalisateurs génériques
        return if (wrongDirectors.size < 3) {
            (wrongDirectors + listOf("Steven Spielberg", "Christopher Nolan", "Quentin Tarantino"))
                .distinct()
                .take(3)
        } else {
            wrongDirectors
        }
    }

    /**
     * Générer 3 mauvais acteurs depuis d'autres films
     */
    private fun generateWrongActors(correctActor: String, allMovies: List<MovieEntity>): List<String> {
        val wrongActors = allMovies
            .mapNotNull { it.cast }
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it != correctActor && it.isNotBlank() }
            .distinct()
            .shuffled()
            .take(3)

        // Si pas assez, ajouter des acteurs génériques
        return if (wrongActors.size < 3) {
            (wrongActors + listOf("Tom Hanks", "Leonardo DiCaprio", "Scarlett Johansson"))
                .distinct()
                .take(3)
        } else {
            wrongActors
        }
    }
}