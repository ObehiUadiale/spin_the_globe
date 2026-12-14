package com.makers.spintheglobe.controller;

import com.makers.spintheglobe.model.DestinationSubmission;
import com.makers.spintheglobe.repository.DestinationSubmissionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LandingPageController {
	private final DestinationSubmissionRepository submissions;

	public LandingPageController(DestinationSubmissionRepository submissions) {
		this.submissions = submissions;
	}

	@GetMapping("/")
	public String showForm(Model model) {
		model.addAttribute("submission", new DestinationSubmission());
		return "ResultsPage";
	}

	@PostMapping("/destinations")
	public String saveSubmission(@ModelAttribute("submission") DestinationSubmission submission,
			RedirectAttributes redirectAttributes) {
		submissions.save(submission);
		redirectAttributes.addFlashAttribute("saved", true);
		return "redirect:/";
	}
}
