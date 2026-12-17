package com.makers.spintheglobe.controller.passport;

import com.makers.spintheglobe.model.Saves;
import com.makers.spintheglobe.model.User;
import com.makers.spintheglobe.repository.DestinationRepository;
import com.makers.spintheglobe.repository.SavesRepository;
import com.makers.spintheglobe.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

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

    // route for the passport pages
    @GetMapping({"/passport", "/passport/pages"})
    public ModelAndView pages(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Long destinationId) {
        ModelAndView modelAndView = new ModelAndView("passportPages");

        // retrieving all of the users saved desitnations
        List<Saves> entries = savesRepository
                .findByUserIdOrderByCreatedAtDescIdDesc(
                        currentUser(principal).getId());

        // calculating the page size
        int pageSize = 1;
        // finding the passport page for a selected destination
        if (destinationId != null) {
            List<Long> destinationIds = entries.stream()
                    .map(save -> save.getDestination().getId())
                    .toList();
            int position = destinationIds.indexOf(destinationId);
            if (position == -1) {
                return new ModelAndView("redirect:/passport/globe");
            }
            page = position / pageSize;
        }
        int totalPages = (int) Math.ceil((double) entries.size() / pageSize);
        page = Math.max(0, Math.min(page, totalPages - 1));
        int start = page * pageSize;
        int end = Math.min(start + pageSize, entries.size());

        // parsing information to the template
        modelAndView.addObject("entries", entries.subList(start, end));
        modelAndView.addObject("currentPage", page);
        modelAndView.addObject("totalPages", totalPages);
        modelAndView.addObject("hasPrevious", page > 0);
        modelAndView.addObject("hasNext", page < totalPages - 1);

        return modelAndView;
    }

    // route for when adding a new destination to the apssport
    @PostMapping("/passport/add")
    public String add(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam Long destinationId,
            HttpSession session) {

        // retrieving the saves that have been parsed in the session
        Map<?, ?> pendingSaves =
                (Map<?, ?>) session.getAttribute("pendingPassportSave");
        if (pendingSaves == null) {
            return "redirect:/holidayPicker";
        }

        // retrieving the correct save with the destination id
        Saves save = (Saves) pendingSaves.get(destinationId);

        // checking whether the destianton exists
        if (save == null) {
            return "redirect:/holidayPicker";
        }

        // checking belongs to the current suer
        if (!save.getUserId().equals(currentUser(principal).getId())) {
            return "redirect:/holidayPicker";
        }

        // preventing duplicate saves
        if (!savesRepository.existsByUserIdAndDestination_Id(
                save.getUserId(), destinationId)) {
            savesRepository.save(save);
        }

        // removing the pending save as no longer pending
        pendingSaves.remove(destinationId);

        return "redirect:/passport/pages";
    }

    // route for removing a save from the passport when remove button is clciekd
    @PostMapping("passport/{id}/remove")
    public String remove(@AuthenticationPrincipal OAuth2User principal,
                         @PathVariable Long id) {
        // safe deletion of the save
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




