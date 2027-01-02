package com.moein.plantcare.controller;

import java.time.LocalDate;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.view.PlantView;

public class PlantController {

	private PlantView plantView;
	private PlantRepository plantRepository;

	public PlantController(PlantView plantView, PlantRepository plantRepository) {
		this.plantView = plantView;
		this.plantRepository = plantRepository;
	}

	public synchronized void allPlants() {
		plantView.showAllPlants(plantRepository.findAll());
	}

	public synchronized void newPlant(Plant plant) {
		Plant existingPlant = plantRepository.findById(plant.getId());
		if (existingPlant != null) {
			plantView.showError("Already existing plant with id " + plant.getId(), existingPlant);
			return;
		}
		plantRepository.save(plant);
		plantView.plantAdded(plant);
	}

	public synchronized void deletePlant(Plant plant) {
		if (plantRepository.findById(plant.getId()) == null) {
			plantView.showError("No existing plant with id " + plant.getId(), plant);
			return;
		}
		plantRepository.delete(plant.getId());
		plantView.plantRemoved(plant);
	}

	public synchronized void waterPlant(Plant plant) {
		Plant existingPlant = plantRepository.findById(plant.getId());
		if (existingPlant == null) {
			plantView.showError("No existing plant with id " + plant.getId(), plant);
			return;
		}
		existingPlant.setLastWateredDate(LocalDate.now());
		plantRepository.save(existingPlant);
		plantView.showAllPlants(plantRepository.findAll());
	}

	public synchronized void updatePlant(Plant plant) {
		if (plantRepository.findById(plant.getId()) == null) {
			plantView.showError("No existing plant with id " + plant.getId(), plant);
			return;
		}
		plantRepository.save(plant);
		plantView.plantUpdated(plant);
	}

}