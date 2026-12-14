package com.quizreel.studio
fun main() {
 val csv="Question,Option A,Option B,Option C,Option D,Correct Answer,Explanation\n\"What, exactly?\",a,b,c,d,C,why\nBad,a,b,c,d,Z,why"
 val (good,bad)=QuestionImport.parse(csv.toByteArray());check(good.single().answer==2);check(bad.size==1)
 val (p,e)=SmartPaste.parse("1. Question one?\nA. a\nB. b\nC. c\nD. d\nAnswer: B\n2. Question two?\nA. a\nB. b\nC. c\nD. d\nAnswer: D");check(e.isEmpty());check(p.map{it.answer}==listOf(1,3));println("Parser smoke tests passed")
}
