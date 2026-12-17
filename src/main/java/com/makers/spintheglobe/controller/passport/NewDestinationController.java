package com.makers.spintheglobe.controller.passport;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.repository.DestinationRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
public class NewDestinationController {
    private final DestinationRepository destinationRepository;

    public NewDestinationController(DestinationRepository destinationRepository){
        this.destinationRepository = destinationRepository;
    }


    @GetMapping("/all")
    public ModelAndView allDestinations(@AuthenticationPrincipal OAuth2User principal,
                                        @RequestParam(required = false) Integer maxHours,
                                        @RequestParam(required = false) String weather)
    {
        ModelAndView modelAndView = new ModelAndView("allDestinations");
        List<Destination> destinations = new ArrayList<>();
        for (Destination destination : destinationRepository.findAll()) {
            boolean hoursMatch = maxHours == null || destination.getTravelHours() <= maxHours;
            boolean weatherMatch = weather == null || weather.isEmpty()
                    || weather.equalsIgnoreCase(String.valueOf(destination.getWeather()));
            if (hoursMatch && weatherMatch) {
                destinations.add(destination);
            }
        }

        destinations.sort(Comparator.comparing(Destination::getTravelHours));
        modelAndView.addObject("filteredDestinations", destinations);
        modelAndView.addObject("selectedWeather", weather);
        modelAndView.addObject("selectedHours", maxHours);
        return modelAndView;
    }
}
