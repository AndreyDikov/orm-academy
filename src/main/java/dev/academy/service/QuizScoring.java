package dev.academy.service;

import dev.academy.dto.Requests.*;
import dev.academy.entity.*;
import java.util.*;
import static dev.academy.service.DomainException.invalid;

final class QuizScoring {
    private QuizScoring() {}

    static void validate(Item item) {
        long count = item.options().stream().filter(Option::correct).count();
        if (count == 0 || (item.type() == QuestionType.SINGLE_CHOICE && count != 1)) {
            throw invalid("Число правильных вариантов не соответствует типу вопроса");
        }
        long unique = item.options().stream().map(o -> o.text().strip().toLowerCase(Locale.ROOT)).distinct().count();
        if (unique != item.options().size()) throw invalid("Варианты ответа не должны повторяться");
    }

    static int score(List<Question> questions, List<Answer> answers) {
        Map<Long, Set<Long>> selected = new HashMap<>();
        for (Answer answer : answers) {
            if (selected.put(answer.questionId(), answer.optionIds()) != null) {
                throw invalid("На один вопрос получено несколько ответов");
            }
        }
        if (questions.isEmpty() || selected.size() != questions.size()) {
            throw invalid("Ответьте на все вопросы теста");
        }
        int correct = 0;
        for (Question question : questions) {
            Set<Long> ids = selected.get(question.getId());
            if (ids == null || ids.isEmpty()) throw invalid("Вопрос пропущен или не входит в тест");
            if (question.getType() == QuestionType.SINGLE_CHOICE && ids.size() != 1) {
                throw invalid("Выберите один вариант");
            }
            Set<Long> allowed = new HashSet<>();
            Set<Long> expected = new HashSet<>();
            for (AnswerOption option : question.getOptions()) {
                allowed.add(option.getId());
                if (option.isCorrect()) expected.add(option.getId());
            }
            if (!allowed.containsAll(ids)) throw invalid("Вариант не относится к вопросу");
            if (ids.equals(expected)) correct++;
        }
        return (int) Math.round(100.0 * correct / questions.size());
    }
}
