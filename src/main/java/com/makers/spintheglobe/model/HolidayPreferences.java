package com.makers.spintheglobe.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class HolidayPreferences {
	private List<Integer> months = new ArrayList<>();
	private Integer startMonth;
	private Integer endMonth;
	private String budget;
	private BigDecimal travelHours;
	private String weather = "Any";
	private Integer beach = 3;
	private Integer city = 3;
	private Integer outdoors = 3;
	private Integer cultureHistory = 3;
	private Integer wellnessRelax = 3;

	public List<Integer> getMonths() {
		return months;
	}

	public void setMonths(List<Integer> months) {
		this.months = months;
	}

	public Integer getStartMonth() {
		return startMonth;
	}

	@SuppressWarnings("unused")
	public void setStartMonth(Integer startMonth) {
		this.startMonth = startMonth;
	}

	public Integer getEndMonth() {
		return endMonth;
	}

	@SuppressWarnings("unused")
	public void setEndMonth(Integer endMonth) {
		this.endMonth = endMonth;
	}

	public String getBudget() {
		return budget;
	}

	public void setBudget(String budget) {
		this.budget = budget;
	}

	public BigDecimal getTravelHours() {
		return travelHours;
	}

	public void setTravelHours(BigDecimal travelHours) {
		this.travelHours = travelHours;
	}

	public String getWeather() {
		return weather;
	}

	public void setWeather(String weather) {
		this.weather = weather;
	}

	public Integer getBeach() {
		return beach;
	}

	public void setBeach(Integer beach) {
		this.beach = beach;
	}

	public Integer getCity() {
		return city;
	}

	public void setCity(Integer city) {
		this.city = city;
	}

	public Integer getOutdoors() {
		return outdoors;
	}

	public void setOutdoors(Integer outdoors) {
		this.outdoors = outdoors;
	}

	public Integer getCultureHistory() {
		return cultureHistory;
	}

	public void setCultureHistory(Integer cultureHistory) {
		this.cultureHistory = cultureHistory;
	}

	public Integer getWellnessRelax() {
		return wellnessRelax;
	}

	public void setWellnessRelax(Integer wellnessRelax) {
		this.wellnessRelax = wellnessRelax;
	}
}