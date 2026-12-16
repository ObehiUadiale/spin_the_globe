package com.makers.spintheglobe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ResultsPageController {

    @GetMapping("/results_page")
    public String resultsPage() {

        return "redirect:/holidayPicker";
    }

}
