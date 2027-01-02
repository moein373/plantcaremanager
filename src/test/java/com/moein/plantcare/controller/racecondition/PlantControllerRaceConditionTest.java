package com.moein.plantcare.controller.racecondition;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.PlantView;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class PlantControllerRaceConditionTest {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;
	private PlantMongoRepository plantRepository;
	private PlantView plantView;
	private PlantController plantController;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Before
	public void setUp() {
		mongoClient = MongoClients.create("mongodb://" + serverAddress.getHostName() + ":" + serverAddress.getPort());
		mongoClient.getDatabase(PlantMongoRepository.PLANT_CARE_DB_NAME).drop();
		plantRepository = new PlantMongoRepository(mongoClient, PlantMongoRepository.PLANT_CARE_DB_NAME,
				PlantMongoRepository.PLANT_COLLECTION_NAME);
		plantView = mock(PlantView.class);
		plantController = new PlantController(plantView, plantRepository);
	}

	@After
	public void tearDown() {
		mongoClient.close();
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