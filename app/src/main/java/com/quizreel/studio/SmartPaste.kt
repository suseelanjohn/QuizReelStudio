package com.quizreel.studio

object SmartPaste {
    fun parse(text: String): Pair<List<Question>, List<String>> {
        val result = mutableListOf<Question>()
        val errors = mutableListOf<String>()
        val blocks = text.trim().split(Regex("(?m)(?=^\\s*(?:Q(?:uestion)?\\s*)?\\d+[.)]\\s+)"))
        for ((index, block) in blocks.filter { it.isNotBlank() }.withIndex()) {
            val lines = block.trim().lines().filter { it.isNotBlank() }
            val question = lines.first().replace(Regex("^\\s*(?:Q(?:uestion)?\\s*)?\\d+[.)]\\s+"), "")
            val options = MutableList(4) { "" }
            var answer = -1
            var explanation = ""
            for (line in lines.drop(1)) {
                val option = Regex("^\\s*([A-Da-d])[.)]\\s*(.+)$").matchEntire(line)
                val correct = Regex("(?i)^\\s*(?:correct answer|answer)\\s*:\\s*([A-D])\\s*$").matchEntire(line)
                when {
                    option != null -> options[option.groupValues[1].uppercase()[0] - 'A'] = option.groupValues[2].trim()
                    correct != null -> answer = correct.groupValues[1].uppercase()[0] - 'A'
                    line.startsWith("Explanation:", true) -> explanation = line.substringAfter(':').trim()
                }
            }
            if (question.isBlank() || options.any { it.isBlank() } || answer !in 0..3) errors.add("Question ${index+1}: incomplete question, choices or answer")
            else result.add(Question(question, options, answer, explanation))
        }
        return result to errors
    }
}
