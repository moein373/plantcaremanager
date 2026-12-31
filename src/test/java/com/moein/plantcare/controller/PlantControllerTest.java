package com.moein.plantcare.controller;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.ignoreStubs;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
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

	@Test
	public void testNewPlantWhenPlantDoesNotAlreadyExist() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);
		plantController.newPlant(plant);
		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).save(plant);
		inOrder.verify(plantView).plantAdded(plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testNewPlantWhenPlantAlreadyExists() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant existingPlant = new Plant("1", "existing", "balcony", 7, LocalDate.of(2026, 12, 21));
		when(plantRepository.findById("1")).thenReturn(existingPlant);
		plantController.newPlant(plant);
		verify(plantView).showError("Already existing plant with id 1", existingPlant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testDeletePlantWhenPlantExists() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(plant);
		plantController.deletePlant(plant);
		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).delete("1");
		inOrder.verify(plantView).plantRemoved(plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testDeletePlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);
		plantController.deletePlant(plant);
		verify(plantView).showError("No existing plant with id 1", plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testWaterPlantWhenPlantExists() {
		Plant stalePlant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant existingPlant = new Plant("1", "cactus", "balcony", 7, LocalDate.of(2026, 12, 21));
		when(plantRepository.findById("1")).thenReturn(existingPlant);
		when(plantRepository.findAll()).thenReturn(asList(existingPlant));
		plantController.waterPlant(stalePlant);
		assertThat(existingPlant.getName()).isEqualTo("cactus");
		assertThat(existingPlant.getLocation()).isEqualTo("balcony");
		assertThat(existingPlant.getLastWateredDate()).isEqualTo(LocalDate.now());
		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).save(existingPlant);
		inOrder.verify(plantView).showAllPlants(asList(existingPlant));
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testWaterPlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);
		plantController.waterPlant(plant);
		verify(plantView).showError("No existing plant with id 1", plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testUpdatePlantWhenPlantExists() {
		Plant existingPlant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		Plant updatedPlant = new Plant("1", "cactus", "balcony", 7, LocalDate.of(2026, 12, 22));
		when(plantRepository.findById("1")).thenReturn(existingPlant);
		plantController.updatePlant(updatedPlant);
		InOrder inOrder = inOrder(plantRepository, plantView);
		inOrder.verify(plantRepository).save(updatedPlant);
		inOrder.verify(plantView).plantUpdated(updatedPlant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

	@Test
	public void testUpdatePlantWhenPlantDoesNotExist() {
		Plant plant = new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20));
		when(plantRepository.findById("1")).thenReturn(null);
		plantController.updatePlant(plant);
		verify(plantView).showError("No existing plant with id 1", plant);
		verifyNoMoreInteractions(ignoreStubs(plantRepository, plantView));
	}

}