package com.makers.spintheglobe.model.group;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GroupAnswerForm {
    private String budget;
    private String weather = "Any";
    private Integer travelHours;
    private Integer month;
    private Integer beach = 3;
    private Integer city = 3;
    private Integer outdoors = 3;
    private Integer culture = 3;
    private Integer wellness = 3;
}