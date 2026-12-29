package com.moein.plantcare.controller;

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

	public void allPlants() {
		plantView.showAllPlants(plantRepository.findAll());
	}

	public void newPlant(Plant plant) {
		plantRepository.save(plant);
		plantView.plantAdded(plant);
	}

}