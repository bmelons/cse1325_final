package cse1325final;

import java.util.ArrayList;
import java.io.Serializable;

public class TestQuestion implements Serializable {
    private String question;
    private QuestionType questionType;
    private Integer answer; // the index of the right answer if multiple-choice, and numeric if numeric
    private ArrayList<String> options;

    public TestQuestion(String question, QuestionType questionType, Integer answer, ArrayList<String> options) {
        this.question = question;
        this.questionType = questionType;
        this.answer = answer;

		this.options = options != null
			? new ArrayList<>(options)
			: new ArrayList<>();
    }
    public TestQuestion(String question, QuestionType questionType, Integer answer) {
        this(question, questionType, answer, null);
    }
    
    public TestQuestion(TestQuestion question) {
        this(
            question.question,
            question.questionType,
            question.answer,
            question.options != null ? new ArrayList<>(question.options) : null
        );
    }

    // Question
    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    // Question type
    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    // Correct answer
    public Integer getAnswer() {
        return answer;
    }

    public void setAnswer(Integer answer) {
        this.answer = answer;
    }

    // Answer options
    public ArrayList<String> getOptions() {
        return new ArrayList<>(options);
    }
    
    public Integer getOptionCount() {
    	return options.size();
    }
    
    public String getOption(int i) {
    	if (getOptionCount() <= 0) return null;
        return options.get(i);
    }

    public void setOptions(ArrayList<String> options) {
        if (options == null) {
            this.options = new ArrayList<>();
        } else {
            this.options = new ArrayList<>(options);
        }
    }

    public void addOption(String option) {
        options.add(option);
    }

    public void removeOption(int index) {
        if (index >= 0 && index < options.size()) {
            options.remove(index);
        }
    }
    
    public String popOption() {
        return options.remove(options.size()-1);
    }

    // Check submitted answer
    public boolean isCorrect(int submittedAnswer) {
        return submittedAnswer == answer;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TestQuestion)) {
            return false;
        }

        TestQuestion other = (TestQuestion) obj;

        return question.equalsIgnoreCase(other.question)
                && questionType == other.questionType
                && answer == other.answer
                && options.equals(other.options);
    }
}
