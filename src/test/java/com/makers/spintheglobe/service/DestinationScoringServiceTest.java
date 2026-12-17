package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.MatchExplanation;
import com.makers.spintheglobe.model.Recommendation;
import com.makers.spintheglobe.model.Preferences;
import com.makers.spintheglobe.repository.DestinationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DestinationScoringServiceTest {

    @Mock DestinationRepository destinationRepository;
    @InjectMocks DestinationScoringService scoringService;

    // Hot, beach 4, city 4, outdoors 3, culture 5, wellness 3, £800, 3 hours
    private final Destination lisbon = destination("Lisbon", "Hot", 4, 4, 3, 5, 3, 800, 3);
    // Cold, beach 1, city 3, outdoors 5, culture 3, wellness 4, £1,500, 4 hours
    private final Destination reykjavik = destination("Reykjavik", "Cold", 1, 3, 5, 3, 4, 1500, 4);

    private Preferences prefs(String budget, String weather, int hours,
                              int beach, int city, int outdoors, int culture, int wellness) {
        return new Preferences(budget, weather, hours, 6, beach, city, outdoors, culture, wellness);
    }

    // ---------- score ----------

    @Test
    void perfectMatchScores100() {
        Preferences p = prefs("£500 to £999", "Any", 4, 4, 4, 3, 5, 3);
        assertThat(scoringService.score(lisbon, p)).isEqualTo(100);
    }

    @Test
    void partialMatchAddsUpEachPart() {
        // activities: beach off by 3 -> (20-3)/20*60 = 51
        // budget: £800 is one band above "Under £500" -> 10
        // travel: 2 hours over -> 20 - 10 = 10
        Preferences p = prefs("Under £500", "Any", 1, 1, 4, 3, 5, 3);
        assertThat(scoringService.score(lisbon, p)).isEqualTo(71);
    }

    @Test
    void twoBudgetBandsOverAndLongFlightScoreZeroForThoseParts() {
        // Reykjavik £1,500 is two bands above "Under £500" -> 0
        // 4 hours vs 1 allowed -> 3 over -> 20 - 15 = 5
        // activities identical -> 60
        Preferences p = prefs("Under £500", "Any", 1, 1, 3, 5, 3, 4);
        assertThat(scoringService.score(reykjavik, p)).isEqualTo(65);
    }

    @Test
    void unknownBudgetThrows() {
        Preferences p = prefs("Loads", "Any", 4, 3, 3, 3, 3, 3);
        assertThatThrownBy(() -> scoringService.score(lisbon, p))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ---------- rank ----------

    @Test
    void ranksBestMatchFirst() {
        when(destinationRepository.findAll()).thenReturn(List.of(reykjavik, lisbon));
        Preferences p = prefs("£500 to £999", "Any", 4, 4, 4, 3, 5, 3);

        List<Recommendation> ranked = scoringService.rank(p);

        assertThat(ranked).extracting(r -> r.getDestination().getName())
                .containsExactly("Lisbon", "Reykjavik");
        assertThat(ranked.getFirst().getMatchPercentage()).isEqualTo(100);
    }

    @Test
    void filtersOutTheWrongWeather() {
        when(destinationRepository.findAll()).thenReturn(List.of(reykjavik, lisbon));
        Preferences p = prefs("£2,000 or more", "Cold", 10, 3, 3, 3, 3, 3);

        assertThat(scoringService.rank(p)).extracting(r -> r.getDestination().getName())
                .containsExactly("Reykjavik");
    }

    @Test
    void emptyWhenNothingFits() {
        when(destinationRepository.findAll()).thenReturn(List.of(lisbon));
        Preferences p = prefs("£2,000 or more", "Cold", 10, 3, 3, 3, 3, 3);

        assertThat(scoringService.rank(p)).isEmpty();
    }

    // ---------- explain ----------

    @Test
    void explainsAGoodMatch() {
        Preferences p = prefs("£500 to £999", "Any", 4, 4, 4, 3, 5, 3);

        MatchExplanation e = scoringService.explain(lisbon, p);

        assertThat(e.reasons()).containsExactly(
                "Lisbon is a hot destination",
                "Lisbon fits within your budget.",
                "Lisbon fits within your travel time",
                "Lisbon is a great destination for beaches.",
                "Lisbon is a great destination for city life.",
                "Lisbon is a great destination for culture.");
        assertThat(e.negatives()).isEmpty();
    }

    @Test
    void explainsTheDownsides() {
        // over budget by one band, 2 hours too far, loves beaches (Reykjavik beach = 1),
        // dislikes outdoors (Reykjavik outdoors = 5)
        Preferences p = prefs("£500 to £999", "Any", 2, 5, 3, 1, 3, 3);

        MatchExplanation e = scoringService.explain(reykjavik, p);

        assertThat(e.reasons()).containsExactly("Reykjavik is a cold destination");
        assertThat(e.negatives()).containsExactly(
                "Reykjavik is slightly above your budget.",
                "The travel time for Reykjavik is 2 hours above your travel time",
                "Reykjavik may not be the best destination for beaches.",
                "Reykjavik is known for outdoor activities, which isn't one of your preferred activities.");
    }

    // ---------- helper ----------

    private static Destination destination(String name, String weather, int beach, int city,
                                           int outdoors, int culture, int wellness,
                                           int cost, int hours) {
        Destination d = new Destination();
        d.setName(name);
        d.setWeather(weather);
        d.setBeach(beach);
        d.setCity(city);
        d.setOutdoors(outdoors);
        d.setCulture(culture);
        d.setWellness(wellness);
        d.setEstimatedCost(cost);
        d.setTravelHours(hours);
        return d;
    }

    @Test
    void validAnswersPassValidation() {
        assertThat(scoringService.validate(prefs("£500 to £999", "Any", 4, 3, 3, 3, 3, 3))).isNull();
    }

    @Test
    void unknownBudgetIsAnErrorNotACrash() {
        assertThat(scoringService.validate(prefs("Loads", "Any", 4, 3, 3, 3, 3, 3)))
                .isEqualTo("Please choose a budget from the list.");
    }

    @Test
    void outOfRangeTravelTimeIsAnError() {
        assertThat(scoringService.validate(prefs("£500 to £999", "Any", 30, 3, 3, 3, 3, 3)))
                .isEqualTo("Travel time must be between 1 and 24 hours.");
    }
}