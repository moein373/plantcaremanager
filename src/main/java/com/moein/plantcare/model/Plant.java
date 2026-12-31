package com.moein.plantcare.model;

import java.time.LocalDate;
import java.util.Objects;

public class Plant {

	private String id;
	private String name;
	private String location;
	private int wateringIntervalDays;
	private LocalDate lastWateredDate;

	public Plant(String id, String name, String location, int wateringIntervalDays, LocalDate lastWateredDate) {
		this.id = id;
		this.name = name;
		this.location = location;
		this.wateringIntervalDays = wateringIntervalDays;
		this.lastWateredDate = lastWateredDate;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getLocation() {
		return location;
	}

	public int getWateringIntervalDays() {
		return wateringIntervalDays;
	}

	public LocalDate getLastWateredDate() {
		return lastWateredDate;
	}

	public void setLastWateredDate(LocalDate lastWateredDate) {
		this.lastWateredDate = lastWateredDate;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name, location, wateringIntervalDays, lastWateredDate);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Plant other = (Plant) obj;
		return Objects.equals(id, other.id) && Objects.equals(name, other.name)
				&& Objects.equals(location, other.location) && wateringIntervalDays == other.wateringIntervalDays
				&& Objects.equals(lastWateredDate, other.lastWateredDate);
	}

	@Override
	public String toString() {
		return "Plant [id=" + id + ", name=" + name + ", location=" + location + ", wateringIntervalDays="
				+ wateringIntervalDays + ", lastWateredDate=" + lastWateredDate + "]";
	}

}