package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.Destination;
import com.makers.spintheglobe.model.Saves;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.DestinationRepository;
import com.makers.spintheglobe.repository.SavesRepository;
import com.makers.spintheglobe.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class SavesController {

    private final SavesRepository savesRepository;
    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;

    public SavesController(SavesRepository savesRepository,
                              UserRepository userRepository,
                              DestinationRepository destinationRepository) {
        this.savesRepository = savesRepository;
        this.userRepository = userRepository;
        this.destinationRepository = destinationRepository;
    }

    @GetMapping("/passport")
    public ModelAndView passport(){
        return new ModelAndView("passport");
    }

    @GetMapping("/passport/pages")
    public ModelAndView pages(@AuthenticationPrincipal OAuth2User principal){
        ModelAndView modelAndView = new ModelAndView("passportPages");
        modelAndView.addObject("entries", savesRepository.findByUserIdOrderByCreatedAtDescIdDesc(currentUser(principal).getId()));
        return modelAndView;
        }

    @PostMapping("/passport/add")
    public String add(@AuthenticationPrincipal OAuth2User principal,
                      @RequestParam Long destinationId,
                      @RequestParam int matchPercentage) {
        Destination destination = destinationRepository.findById(destinationId).orElseThrow();
        Saves save = new Saves();
        save.setUserId(currentUser(principal).getId());
        save.setDestination(destination);
        save.setMatchPercentage(matchPercentage);
        save.setWeather(destination.getWeather());
        save.setFlightDuration(destination.getTravelHours() + " hours");
        savesRepository.save(save);

        return "redirect:/passport/pages";
    }

    @PostMapping("passport/{id}/remove")
    public String remove(@AuthenticationPrincipal OAuth2User principal,
                         @PathVariable Long id) {
        savesRepository.findByIdAndUserId(id, currentUser(principal).getId())
                .ifPresent(savesRepository::delete);
        return "redirect:/passport/pages";
    }


        private User currentUser(OAuth2User principal) {
        String email = principal.getAttribute("email");
        return userRepository.findUserByUsername(email)
                .orElseGet(() -> userRepository.save(new User(email, true)));
    }

    }




