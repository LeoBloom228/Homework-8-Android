package com.example.homework7

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.homework7.databinding.FragmentFormBinding
import com.example.homework7.databinding.FragmentSecondBinding
import com.example.homework7.databinding.FragmentThirdBinding

class FormFragment : Fragment() {
    private var _binding: FragmentFormBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = requireContext().getSharedPreferences("auth", Context.MODE_PRIVATE)

        // Fill the fields with the saved values
        binding.loginInput.setText(prefs.getString("login", ""))
        binding.passwordInput.setText(prefs.getString("password", ""))

        binding.saveButton.setOnClickListener {
            prefs.edit()
                .putString("login", binding.loginInput.text.toString())
                .putString("password", binding.passwordInput.text.toString())
                .apply()
            Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.secondFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class SecondFragment : Fragment() {
    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!

    private var questions: List<Question> = emptyList()
    private var index = 0
    private var score = 0

    private val buttons
        get() = listOf(binding.option1, binding.option2, binding.option3, binding.option4)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSecondBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val db = QuizDbHelper(requireContext())
        questions = db.getAllQuestions()
        db.close()

        index = 0
        score = 0
        buttons.forEachIndexed { i, button -> button.setOnClickListener { answer(i) } }
        showQuestion()
    }

    private fun showQuestion() {
        val q = questions[index]
        binding.progressText.text = "Question ${index + 1} of ${questions.size}"
        binding.questionText.text = q.text
        buttons.forEachIndexed { i, button -> button.text = q.options[i] }
    }

    private fun answer(selected: Int) {
        if (selected == questions[index].correctIndex) score++
        index++
        if (index < questions.size) {
            showQuestion()
        } else {
            findNavController().navigate(
                R.id.thirdFragment,
                bundleOf("score" to score, "total" to questions.size)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class ThirdFragment : Fragment() {
    private var _binding: FragmentThirdBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentThirdBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val login = requireContext()
            .getSharedPreferences("auth", Context.MODE_PRIVATE)
            .getString("login", "") ?: ""
        val total = arguments?.getInt("total", 0) ?: 0
        val score = arguments?.getInt("score", 0) ?: 0

        binding.resultText.text = if (total == 0) {
            "Finish the test on the Second tab to see your result"
        } else {
            "Well done, $login!\nYour result: $score of $total"
        }
        binding.restartButton.setOnClickListener {
            findNavController().navigate(R.id.secondFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}