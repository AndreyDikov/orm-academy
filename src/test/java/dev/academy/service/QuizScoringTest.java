package dev.academy.service;

import dev.academy.dto.Requests.*;
import dev.academy.entity.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static dev.academy.entity.QuestionType.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuizScoringTest {
    private final Option yes = new Option("A", true);
    private final Option no = new Option("B", false);

    @Test
    void singleChoiceRequiresExactlyOneKey() {
        var item = new Item("Question", SINGLE_CHOICE, List.of(yes, new Option("B", true)));
        assertThatThrownBy(() -> QuizScoring.validate(item)).isInstanceOf(DomainException.class);
    }

    @Test
    void questionWithoutKeyIsInvalid() {
        var item = new Item("Question", MULTIPLE_CHOICE, List.of(no, new Option("C", false)));
        assertThatThrownBy(() -> QuizScoring.validate(item)).isInstanceOf(DomainException.class);
    }

    @Test
    void equivalentTextsAreDuplicates() {
        var item = new Item("Question", SINGLE_CHOICE, List.of(yes, new Option(" a ", false)));
        assertThatThrownBy(() -> QuizScoring.validate(item)).isInstanceOf(DomainException.class);
    }

    @Test
    void partialMultipleChoiceGetsNoCredit() {
        Question question = question(1L, MULTIPLE_CHOICE);
        int score = QuizScoring.score(List.of(question), List.of(new Answer(1L, Set.of(11L))));
        assertThat(score).isZero();
    }

    @Test
    void percentageIsRoundedToNearestInteger() {
        var questions = List.of(question(1L, SINGLE_CHOICE), question(2L, SINGLE_CHOICE), question(3L, SINGLE_CHOICE));
        var answers = List.of(new Answer(2L, Set.of(21L)), new Answer(3L, Set.of(32L)), new Answer(1L, Set.of(11L)));
        assertThat(QuizScoring.score(questions, answers)).isEqualTo(67);
    }

    @Test
    void duplicateQuestionIsRejected() {
        var answer = new Answer(1L, Set.of(11L));
        var questions = List.of(question(1L, SINGLE_CHOICE));
        assertThatThrownBy(() -> QuizScoring.score(questions, List.of(answer, answer))).isInstanceOf(DomainException.class);
    }

    @Test
    void cannotSelectTwoAnswersForSingleChoice() {
        var questions = List.of(question(1L, SINGLE_CHOICE));
        var answers = List.of(new Answer(1L, Set.of(11L, 12L)));
        assertThatThrownBy(() -> QuizScoring.score(questions, answers)).isInstanceOf(DomainException.class);
    }

    private Question question(long id, QuestionType type) {
        Question q = mock(Question.class);
        when(q.getId()).thenReturn(id);
        when(q.getType()).thenReturn(type);
        var options = List.of(option(id * 10 + 1, true), option(id * 10 + 2, type == MULTIPLE_CHOICE));
        when(q.getOptions()).thenReturn(options);
        return q;
    }

    private AnswerOption option(long id, boolean correct) {
        AnswerOption o = mock(AnswerOption.class);
        when(o.getId()).thenReturn(id);
        when(o.isCorrect()).thenReturn(correct);
        return o;
    }
}
