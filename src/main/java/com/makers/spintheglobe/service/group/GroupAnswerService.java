package com.makers.spintheglobe.service;

import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.model.group.GroupAnswerForm;
import com.makers.spintheglobe.model.group.GroupResponse;
import com.makers.spintheglobe.model.group.TripGroup;
import com.makers.spintheglobe.repository.group.GroupResponseRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupAnswerService {
    private static final List<String> BUDGETS =
            List.of("Under £500", "£500 to £999", "£1,000 to £1,999", "£2,000 or more");
    private static final List<String> WEATHER = List.of("Any", "Hot", "Cold");

    private final GroupResponseRepository responseRepository;

    public GroupAnswerService(GroupResponseRepository responseRepository) {
        this.responseRepository = responseRepository;
    }

    public GroupAnswerForm getForm(TripGroup group, User user) {
        GroupAnswerForm form = new GroupAnswerForm();
        responseRepository.findByGroupAndUser(group, user).ifPresent(r -> {
            form.setBudget(r.getBudget());
            form.setWeather(r.getWeather());
            form.setTravelHours(r.getTravelHours());
            form.setMonth(r.getTravelMonth());
            form.setBeach(r.getBeach());
            form.setCity(r.getCity());
            form.setOutdoors(r.getOutdoors());
            form.setCulture(r.getCulture());
            form.setWellness(r.getWellness());
        });
        return form;
    }

    public String validate(GroupAnswerForm f) {
        if (!BUDGETS.contains(f.getBudget())) return "Choose a budget.";
        if (!WEATHER.contains(f.getWeather())) return "Choose your ideal weather.";
        if (f.getTravelHours() == null || f.getTravelHours() < 1 || f.getTravelHours() > 24)
            return "Enter a maximum travel time between 1 and 24 hours.";
        if (f.getMonth() == null || f.getMonth() < 1 || f.getMonth() > 12) return "Choose a month.";
        for (Integer rating : List.of(f.getBeach(), f.getCity(), f.getOutdoors(), f.getCulture(), f.getWellness())) {
            if (rating == null || rating < 1 || rating > 5) return "Rate each preference from 1 to 5.";
        }
        return null;
    }

    @Transactional
    public void saveAnswers(TripGroup group, User user, GroupAnswerForm f) {
        GroupResponse r = responseRepository.findByGroupAndUser(group, user)
                .orElseGet(GroupResponse::new);
        r.setGroup(group);
        r.setUser(user);
        r.setBudget(f.getBudget());
        r.setWeather(f.getWeather());
        r.setTravelHours(f.getTravelHours());
        r.setTravelMonth(f.getMonth());
        r.setBeach(f.getBeach());
        r.setCity(f.getCity());
        r.setOutdoors(f.getOutdoors());
        r.setCulture(f.getCulture());
        r.setWellness(f.getWellness());
        r.setUpdatedAt(LocalDateTime.now());
        responseRepository.save(r);
    }

    public Set<Long> getAnsweredUserIds(TripGroup group) {
        return responseRepository.findByGroup(group).stream()
                .map(r -> r.getUser().getId())
                .collect(Collectors.toSet());
    }
}