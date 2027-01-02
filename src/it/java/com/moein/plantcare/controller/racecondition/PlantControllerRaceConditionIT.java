package com.moein.plantcare.controller.racecondition;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_COLLECTION_NAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.GenericContainer;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

public class PlantControllerRaceConditionIT {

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
	public void testNewPlantRaceCondition() throws InterruptedException {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		int numberOfThreads = 10;
		ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
		CountDownLatch startLatch = new CountDownLatch(1);
		CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);
		for (int i = 0; i < numberOfThreads; i++) {
			executorService.execute(() -> {
				try {
					startLatch.await();
					plantController.newPlant(plant);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				} finally {
					doneLatch.countDown();
				}
			});
		}
		startLatch.countDown();
		assertThat(doneLatch.await(10, TimeUnit.SECONDS)).isTrue();
		executorService.shutdown();
		assertThat(plantRepository.findAll()).containsExactly(plant);
		verify(plantView, times(1)).plantAdded(plant);
	}

}