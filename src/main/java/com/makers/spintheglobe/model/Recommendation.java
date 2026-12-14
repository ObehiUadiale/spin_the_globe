package com.makers.spintheglobe.model;

public class Recommendation {
	private final Destination destination;
	private final int matchPercentage;
	private final boolean fallback;

	public Recommendation(Destination destination, int matchPercentage, boolean fallback) {
		this.destination = destination;
		this.matchPercentage = matchPercentage;
		this.fallback = fallback;
	}

	public Destination getDestination() {
		return destination;
	}

	public int getMatchPercentage() {
		return matchPercentage;
	}

	public boolean isFallback() {
		return fallback;
	}
}