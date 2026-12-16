package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupAnswerForm;
import com.makers.spintheglobe.model.group.GroupResponse;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.group.GroupResponseRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupAnswerServiceTest {

    @Mock GroupResponseRepository responseRepository;
    @InjectMocks GroupAnswerService answerService;

    private GroupAnswerForm validForm() {
        GroupAnswerForm f = new GroupAnswerForm();
        f.setBudget("£500 to £999");
        f.setWeather("Hot");
        f.setTravelHours(8);
        f.setMonth(7);
        return f;   // ratings default to 3
    }

    // ----- validation -----

    @Test
    void aValidFormHasNoErrors() {
        assertThat(answerService.validate(validForm())).isNull();
    }

    @Test
    void unknownBudgetIsRejected() {
        GroupAnswerForm f = validForm();
        f.setBudget("A million pounds");
        assertThat(answerService.validate(f)).isEqualTo("Choose a budget.");
    }

    @Test
    void travelHoursOutsideOneToTwentyFourAreRejected() {
        GroupAnswerForm f = validForm();
        f.setTravelHours(0);
        assertThat(answerService.validate(f)).contains("travel time");
        f.setTravelHours(25);
        assertThat(answerService.validate(f)).contains("travel time");
    }

    @Test
    void invalidMonthIsRejected() {
        GroupAnswerForm f = validForm();
        f.setMonth(13);
        assertThat(answerService.validate(f)).isEqualTo("Choose a month.");
    }

    @Test
    void ratingsOutsideOneToFiveAreRejected() {
        GroupAnswerForm f = validForm();
        f.setBeach(6);
        assertThat(answerService.validate(f)).contains("Rate each preference");
    }

    // ----- loading the form -----

    @Test
    void someoneWhoHasNotAnsweredGetsTheDefaults() {
        TripGroup trip = new TripGroup();
        User sam = new User("sam@example.com", true);
        when(responseRepository.findByGroupAndUser(trip, sam)).thenReturn(Optional.empty());

        GroupAnswerForm form = answerService.getForm(trip, sam);

        assertThat(form.getWeather()).isEqualTo("Any");
        assertThat(form.getBeach()).isEqualTo(3);
        assertThat(form.getBudget()).isNull();
    }

    @Test
    void someoneWhoHasAnsweredGetsTheirPreviousAnswers() {
        TripGroup trip = new TripGroup();
        User sam = new User("sam@example.com", true);
        GroupResponse previous = new GroupResponse();
        previous.setBudget("Under £500");
        previous.setBeach(5);
        previous.setTravelMonth(8);
        when(responseRepository.findByGroupAndUser(trip, sam)).thenReturn(Optional.of(previous));

        GroupAnswerForm form = answerService.getForm(trip, sam);

        assertThat(form.getBudget()).isEqualTo("Under £500");
        assertThat(form.getBeach()).isEqualTo(5);
        assertThat(form.getMonth()).isEqualTo(8);
    }

    // ----- saving -----

    @Test
    void savingAgainUpdatesTheSameRowInsteadOfAddingANewOne() {
        TripGroup trip = new TripGroup();
        User sam = new User("sam@example.com", true);
        GroupResponse existing = new GroupResponse();
        when(responseRepository.findByGroupAndUser(trip, sam)).thenReturn(Optional.of(existing));

        GroupAnswerForm f = validForm();
        f.setCity(5);
        answerService.saveAnswers(trip, sam, f);

        verify(responseRepository).save(existing);
        assertThat(existing.getCity()).isEqualTo(5);
        assertThat(existing.getUpdatedAt()).isNotNull();
    }

    @Test
    void answeredUserIdsListsEveryoneWhoHasAnswered() {
        TripGroup trip = new TripGroup();
        User sam = new User("sam@example.com", true);
        sam.setId(1L);
        User alex = new User("alex@example.com", true);
        alex.setId(2L);
        GroupResponse r1 = new GroupResponse();
        r1.setUser(sam);
        GroupResponse r2 = new GroupResponse();
        r2.setUser(alex);
        when(responseRepository.findByGroup(trip)).thenReturn(List.of(r1, r2));

        assertThat(answerService.getAnsweredUserIds(trip)).containsExactlyInAnyOrder(1L, 2L);
    }
}