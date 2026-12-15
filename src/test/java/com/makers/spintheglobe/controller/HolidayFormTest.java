package com.makers.spintheglobe.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
class HolidayFormTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void showsHolidayPicker() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(get("/details"))
                .andExpect(status().isOk())
                .andExpect(view().name("ResultsPage"))
                .andExpect(content().string(containsString("Find your holiday")))
                .andExpect(content().string(containsString("Maximum travel time from London (hours)")))
                .andExpect(content().string(containsString("matched using their estimated travel time from London")))
                .andExpect(content().string(containsString("name=\"startMonth\"")))
                .andExpect(content().string(containsString("name=\"endMonth\"")));
    }

    @Test
    void recommendsDestinationsFromSubmittedPreferences() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/recommendations")
                        .param("startMonth", "5")
                        .param("endMonth", "6")
                        .param("budget", "Under £500")
                        .param("weather", "Hot")
                        .param("travelHours", "4.5")
                        .param("beach", "1")
                        .param("city", "5")
                        .param("outdoors", "1")
                        .param("cultureHistory", "5")
                        .param("wellnessRelax", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Your best-fit destinations")))
                .andExpect(content().string(containsString("Estimated travel time from London: 2.5 hours")))
                .andExpect(content().string(containsString("Rome")));
    }

    @Test
    void recommendsDestinationsForMonthRangeAcrossYearEnd() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/recommendations")
                        .param("startMonth", "11")
                        .param("endMonth", "2")
                        .param("budget", "Under £500")
                        .param("weather", "Cold")
                        .param("travelHours", "4.5")
                        .param("beach", "1")
                        .param("city", "5")
                        .param("outdoors", "1")
                        .param("cultureHistory", "5")
                        .param("wellnessRelax", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Krakow")));
    }

    @Test
    void rejectsInvalidMonthRange() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/recommendations")
                        .param("startMonth", "5")
                        .param("endMonth", "13"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Choose at least one valid travel month.")));
    }

    @Test
    void showsClosestDestinationAndGuidanceWhenNoDestinationMatchesEveryChoice() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        mockMvc.perform(post("/recommendations")
                        .param("startMonth", "7")
                        .param("endMonth", "7")
                        .param("budget", "Under £500")
                        .param("weather", "Cold")
                        .param("travelHours", "1")
                        .param("beach", "3")
                        .param("city", "3")
                        .param("outdoors", "3")
                        .param("cultureHistory", "3")
                        .param("wellnessRelax", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No destination matches every choice")))
                .andExpect(content().string(containsString("Change some choices to find more options.")))
                .andExpect(content().string(containsString("Spain")))
                .andExpect(content().string(containsString("% preference match")));
    }
}