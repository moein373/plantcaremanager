package com.moein.plantcare.controller;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_COLLECTION_NAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.GenericContainer;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class PlantControllerIT {

	@ClassRule
	public static final GenericContainer<?> mongo = new GenericContainer<>("mongo:8.0");

	static {
		mongo.withExposedPorts(27017);
	}

	private MongoClient client;
	private PlantMongoRepository plantRepository;
	private PlantView plantView;
	private PlantController plantController;

	@AfterClass
	public static void tearDownClass() {
		mongo.close();
	}

	@Before
	public void setup() {
		client = MongoClients.create(MongoClientSettings.builder()
				.applyToClusterSettings(builder -> builder.hosts(
						Collections.singletonList(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)))))
				.build());
		plantRepository = new PlantMongoRepository(client, PLANT_CARE_DB_NAME, PLANT_COLLECTION_NAME);
		client.getDatabase(PLANT_CARE_DB_NAME).drop();
		plantRepository = new PlantMongoRepository(client, PLANT_CARE_DB_NAME, PLANT_COLLECTION_NAME);
		plantView = mock(PlantView.class);
		plantController = new PlantController(plantView, plantRepository);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testAllPlants() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant1);
		plantRepository.save(plant2);
		plantController.allPlants();
		verify(plantView).showAllPlants(Arrays.asList(plant1, plant2));
	}

	@Test
	public void testNewPlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantController.newPlant(plant);
		verify(plantView).plantAdded(plant);
		assertThat(plantRepository.findAll()).containsExactly(plant);
	}

	@Test
	public void testDeletePlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.deletePlant(plant);
		verify(plantView).plantRemoved(plant);
		assertThat(plantRepository.findAll()).isEmpty();
	}

	@Test
	public void testWaterPlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.waterPlant(plant);
		Plant wateredPlant = new Plant("1", "test1", "kitchen", 7, LocalDate.now());
		verify(plantView).showAllPlants(Collections.singletonList(wateredPlant));
		assertThat(plantRepository.findAll()).containsExactly(wateredPlant);
	}

	@Test
	public void testUpdatePlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		Plant updatedPlant = new Plant("1", "updated", "balcony", 3, LocalDate.of(2026, 12, 31));
		plantController.updatePlant(updatedPlant);
		verify(plantView).plantUpdated(updatedPlant);
		assertThat(plantRepository.findAll()).containsExactly(updatedPlant);
	}

}