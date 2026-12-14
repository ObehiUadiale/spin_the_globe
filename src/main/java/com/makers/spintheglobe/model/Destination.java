package com.makers.spintheglobe.model;

public class Destination {
	private final String name;
	private final String country;
	private final String budget;
	private final int monthFrom;
	private final int monthTo;
	private final double travelHoursFromLondon;
	private final String weather;
	private final int beach;
	private final int city;
	private final int outdoors;
	private final int cultureHistory;
	private final int wellnessRelax;

	public Destination(String name, String country, String budget, int monthFrom, int monthTo, double travelHoursFromLondon,
			String weather, int beach, int city, int outdoors, int cultureHistory, int wellnessRelax) {
		this.name = name;
		this.country = country;
		this.budget = budget;
		this.monthFrom = monthFrom;
		this.monthTo = monthTo;
		this.travelHoursFromLondon = travelHoursFromLondon;
		this.weather = weather;
		this.beach = beach;
		this.city = city;
		this.outdoors = outdoors;
		this.cultureHistory = cultureHistory;
		this.wellnessRelax = wellnessRelax;
	}

	public String getName() {
		return name;
	}

	public String getCountry() {
		return country;
	}

	public String getBudget() {
		return budget;
	}

	public int getMonthFrom() {
		return monthFrom;
	}

	public int getMonthTo() {
		return monthTo;
	}

	public double getTravelHoursFromLondon() {
		return travelHoursFromLondon;
	}

	public String getWeather() {
		return weather;
	}

	public int getBeach() {
		return beach;
	}

	public int getCity() {
		return city;
	}

	public int getOutdoors() {
		return outdoors;
	}

	public int getCultureHistory() {
		return cultureHistory;
	}

	public int getWellnessRelax() {
		return wellnessRelax;
	}
}