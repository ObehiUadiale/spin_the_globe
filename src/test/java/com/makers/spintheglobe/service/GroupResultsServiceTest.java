package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.*;
import com.makers.spintheglobe.repository.DestinationRepository;
import com.makers.spintheglobe.repository.group.GroupResponseRepository;
import com.makers.spintheglobe.service.group.GroupResultsService;
import com.makers.spintheglobe.service.group.GroupService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GroupResultsServiceTest {

    @Mock GroupResponseRepository responseRepository;
    @Mock DestinationRepository destinationRepository;
    @Mock GroupService groupService;

    private GroupResultsService resultsService;

    private User sam;
    private User jo;
    private TripGroup summerFun;

    private final Destination lisbon = destination("Lisbon", "Hot", 4, 4, 3, 5, 3, 800, 3);
    private final Destination reykjavik = destination("Reykjavik", "Cold", 1, 3, 5, 3, 4, 1500, 4);

    @BeforeEach
    void setUp() {
        // Real scoring service, so these tests use the real maths
        DestinationScoringService scoringService = new DestinationScoringService(destinationRepository);
        resultsService = new GroupResultsService(responseRepository, destinationRepository, scoringService, groupService);

        sam = new User("sam@example.com", true);
        sam.setId(1L);
        jo = new User("jo@example.com", true);
        jo.setId(2L);
        summerFun = new TripGroup();
        summerFun.setId(10L);
    }

    // ---------- combine ----------

    @Test
    void everyoneAgreesGivesTheSameScore() {
        assertThat(GroupResultsService.combine(List.of(80, 80))).isEqualTo(80);
    }

    @Test
    void combinesAverageAndLowestScore() {
        // average 80, lowest 60 -> 0.7*80 + 0.3*60 = 74
        assertThat(GroupResultsService.combine(List.of(100, 60))).isEqualTo(74);
    }

    @Test
    void fairnessPrefersAPlaceEveryoneLikes() {
        // Same average (70), but one person would hate the first option
        int oneUnhappy = GroupResultsService.combine(List.of(100, 40));   // 49 + 12 = 61
        int bothHappy = GroupResultsService.combine(List.of(70, 70));     // 70
        assertThat(bothHappy).isGreaterThan(oneUnhappy);
    }

    // ---------- rank ----------

    @Test
    void placeEveryoneLovesComesFirst() {
        when(destinationRepository.findAll()).thenReturn(List.of(reykjavik, lisbon));
        List<GroupResponse> responses = List.of(
                response(sam, "£500 to £999", "Any", 4, 4, 4, 3, 5, 3),
                response(jo, "£500 to £999", "Any", 4, 4, 4, 3, 5, 3));

        List<GroupRecommendation> results = resultsService.rank(responses);

        assertThat(results.getFirst().destination().getName()).isEqualTo("Lisbon");
        assertThat(results.getFirst().groupScore()).isEqualTo(100);
        assertThat(results.getFirst().memberScores())
                .extracting(MemberScore::score).containsExactly(100, 100);
    }

    @Test
    void wrongWeatherHalvesThatPersonsScore() {
        when(destinationRepository.findAll()).thenReturn(List.of(lisbon));
        List<GroupResponse> responses = List.of(
                response(sam, "£500 to £999", "Hot", 4, 4, 4, 3, 5, 3),    // perfect for Lisbon
                response(jo, "£500 to £999", "Cold", 4, 4, 4, 3, 5, 3));   // same, but wants cold

        GroupRecommendation lisbonResult = resultsService.rank(responses).getFirst();

        assertThat(lisbonResult.memberScores())
                .extracting(MemberScore::score).containsExactly(100, 50);
        assertThat(lisbonResult.memberScores())
                .extracting(MemberScore::weatherMatches).containsExactly(true, false);
        // average 75, lowest 50 -> 0.7*75 + 0.3*50 = 67.5 -> 68
        assertThat(lisbonResult.groupScore()).isEqualTo(68);
    }

    @Test
    void onlyReturnsTheTopFive() {
        List<Destination> six = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            six.add(destination("Place " + i, "Hot", 3, 3, 3, 3, 3, 500, 3));
        }
        when(destinationRepository.findAll()).thenReturn(six);
        List<GroupResponse> responses = List.of(
                response(sam, "£500 to £999", "Any", 4, 3, 3, 3, 3, 3),
                response(jo, "£500 to £999", "Any", 4, 3, 3, 3, 3, 3));

        assertThat(resultsService.rank(responses)).hasSize(5);
    }

    @Test
    void noAnswersMeansNoResults() {
        assertThat(resultsService.rank(List.of())).isEmpty();
    }

    // ---------- activeResponses ----------

    @Test
    void ignoresAnswersFromPeopleWhoLeft() {
        GroupMember samMember = new GroupMember();
        samMember.setUser(sam);
        when(groupService.getActiveMembers(summerFun)).thenReturn(List.of(samMember));

        GroupResponse samAnswer = response(sam, "£500 to £999", "Any", 4, 3, 3, 3, 3, 3);
        GroupResponse joAnswer = response(jo, "£500 to £999", "Any", 4, 3, 3, 3, 3, 3);
        when(responseRepository.findByGroup(summerFun)).thenReturn(List.of(samAnswer, joAnswer));

        assertThat(resultsService.activeResponses(summerFun)).containsExactly(samAnswer);
    }

    // ---------- helpers ----------

    private GroupResponse response(User user, String budget, String weather, int hours,
                                   int beach, int city, int outdoors, int culture, int wellness) {
        GroupResponse r = new GroupResponse();
        r.setGroup(summerFun);
        r.setUser(user);
        r.setBudget(budget);
        r.setWeather(weather);
        r.setTravelHours(hours);
        r.setTravelMonth(6);
        r.setBeach(beach);
        r.setCity(city);
        r.setOutdoors(outdoors);
        r.setCulture(culture);
        r.setWellness(wellness);
        return r;
    }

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
    void singleMemberGetsTheirOwnScore() {
        when(destinationRepository.findAll()).thenReturn(List.of(lisbon));
        List<GroupResponse> responses = List.of(
                response(sam, "£500 to £999", "Any", 4, 4, 4, 3, 5, 3));

        GroupRecommendation result = resultsService.rank(responses).getFirst();

        // average 100, lowest 100 -> 100
        assertThat(result.groupScore()).isEqualTo(100);
        assertThat(result.goodMatchCount()).isEqualTo(1);
    }

    @Test
    void summaryCountsAnsweredOutOfMembers() {
        GroupMember samMember = new GroupMember();
        samMember.setUser(sam);
        GroupMember joMember = new GroupMember();
        joMember.setUser(jo);
        when(groupService.getActiveMembers(summerFun)).thenReturn(List.of(samMember, joMember));
        when(responseRepository.findByGroup(summerFun))
                .thenReturn(List.of(response(sam, "£500 to £999", "Any", 4, 3, 3, 3, 3, 3)));
        when(destinationRepository.findAll()).thenReturn(List.of(lisbon));

        GroupResultsSummary summary = resultsService.summarise(summerFun);

        assertThat(summary.answeredCount()).isEqualTo(1);
        assertThat(summary.memberCount()).isEqualTo(2);
        assertThat(summary.results()).hasSize(1);
    }

    @Test
    void countsMembersWhoRateIt60OrMore() {
        GroupRecommendation r = new GroupRecommendation(lisbon, 70,
                List.of(new MemberScore(sam, 90, true), new MemberScore(jo, 59, true)));
        assertThat(r.goodMatchCount()).isEqualTo(1);
    }
}