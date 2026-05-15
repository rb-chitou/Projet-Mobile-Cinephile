package com.example.cinephile.ui.quiz

import com.example.cinephile.ui.quiz.QuizPlayViewModel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.cinephile.R
import kotlinx.coroutines.launch

class QuizPlayFragment : Fragment() {

    private val viewModel: QuizPlayViewModel by viewModels()

    private lateinit var questionTv: TextView
    private lateinit var option1Btn: Button
    private lateinit var option2Btn: Button
    private lateinit var option3Btn: Button
    private lateinit var option4Btn: Button
    private lateinit var scoreTv: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_quiz_play, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val quizId = arguments?.getInt("quizId") ?: return

        questionTv = view.findViewById(R.id.question_tv)
        option1Btn = view.findViewById(R.id.option1_btn)
        option2Btn = view.findViewById(R.id.option2_btn)
        option3Btn = view.findViewById(R.id.option3_btn)
        option4Btn = view.findViewById(R.id.option4_btn)
        scoreTv = view.findViewById(R.id.score_tv)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loadQuiz(quizId)
        }

        // Observer la question actuelle
        viewModel.currentQuestion.observe(viewLifecycleOwner) { question ->
            if (question != null) {
                displayQuestion(question)
            } else {
                showResults()
            }
        }

        // Observer le score
        viewModel.score.observe(viewLifecycleOwner) { score ->
            scoreTv.text = "Score: $score/${viewModel.totalQuestions}"
        }

        // Boutons réponses
        option1Btn.setOnClickListener { checkAnswer(option1Btn.text.toString()) }
        option2Btn.setOnClickListener { checkAnswer(option2Btn.text.toString()) }
        option3Btn.setOnClickListener { checkAnswer(option3Btn.text.toString()) }
        option4Btn.setOnClickListener { checkAnswer(option4Btn.text.toString()) }
    }

    private fun displayQuestion(question: com.example.cinephile.utils.QuizGenerator.Question) {
        questionTv.text = question.questionText

        val allOptions = (listOf(question.correctAnswer) + question.wrongAnswers).shuffled()
        option1Btn.text = allOptions.getOrNull(0) ?: ""
        option2Btn.text = allOptions.getOrNull(1) ?: ""
        option3Btn.text = allOptions.getOrNull(2) ?: ""
        option4Btn.text = allOptions.getOrNull(3) ?: ""

        // Réactiver les boutons
        enableButtons(true)
    }

    private fun checkAnswer(selectedAnswer: String) {
        val isCorrect = viewModel.checkAnswer(selectedAnswer)

        // Désactiver les boutons temporairement
        enableButtons(false)

        // Afficher feedback
        if (isCorrect) {
            AlertDialog.Builder(requireContext())
                .setTitle("Correct! ✅")
                .setMessage("Good job!")
                .setPositiveButton("Next") { _, _ ->
                    viewModel.nextQuestion()
                }
                .setCancelable(false)
                .show()
        } else {
            val correctAnswer = viewModel.currentQuestion.value?.correctAnswer
            AlertDialog.Builder(requireContext())
                .setTitle("Wrong ❌")
                .setMessage("The correct answer was: $correctAnswer")
                .setPositiveButton("Next") { _, _ ->
                    viewModel.nextQuestion()
                }
                .setCancelable(false)
                .show()
        }
    }

    private fun enableButtons(enabled: Boolean) {
        option1Btn.isEnabled = enabled
        option2Btn.isEnabled = enabled
        option3Btn.isEnabled = enabled
        option4Btn.isEnabled = enabled
    }

    private fun showResults() {
        val score = viewModel.score.value ?: 0
        val total = viewModel.totalQuestions

        AlertDialog.Builder(requireContext())
            .setTitle("Quiz Finished! 🎉")
            .setMessage("Your score: $score/$total")
            .setPositiveButton("Back to Quizzes") { _, _ ->
                findNavController().navigateUp()
            }
            .setCancelable(false)
            .show()
    }
}