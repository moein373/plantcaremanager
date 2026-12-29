package com.moein.plantcare.controller;

import static java.util.Arrays.asList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.moein.plantcare.view.PlantView;

public class PlantControllerTest {

	@Mock
	private PlantRepository plantRepository;

	@Mock
	private PlantView plantView;

	@InjectMocks
	private PlantController plantController;

	private AutoCloseable closeable;

	@Before
	public void setUp() {
		closeable = MockitoAnnotations.openMocks(this);
	}

	@After
	public void tearDown() throws Exception {
		closeable.close();
	}

	@Test
	public void testAllPlants() {
		Plant plant1 = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant plant2 = new Plant("2", "cactus", "balcony", 7, LocalDate.of(2026, 12, 21));
		List<Plant> plants = asList(plant1, plant2);
		when(plantRepository.findAll()).thenReturn(plants);
		plantController.allPlants();
		verify(plantView).showAllPlants(plants);
	}

}