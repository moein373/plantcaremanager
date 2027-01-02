package com.moein.plantcare.repository.mongo;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_COLLECTION_NAME;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Collections;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.testcontainers.containers.GenericContainer;

import com.moein.plantcare.model.Plant;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class PlantMongoRepositoryTestcontainersIT {

	@ClassRule
	public static final GenericContainer<?> mongo = new GenericContainer<>("mongo:8.0");

	static {
		mongo.withExposedPorts(27017);
	}

	private MongoClient client;
	private PlantMongoRepository plantRepository;
	private MongoCollection<Document> plantCollection;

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
		MongoDatabase database = client.getDatabase(PLANT_CARE_DB_NAME);
		database.drop();
		plantCollection = database.getCollection(PLANT_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		client.close();
	}

	@Test
	public void testFindAll() {
		addTestPlantToDatabase("1", "test1");
		addTestPlantToDatabase("2", "test2");
		assertThat(plantRepository.findAll()).containsExactly(
				new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30)),
				new Plant("2", "test2", "kitchen", 7, LocalDate.of(2026, 12, 30)));
	}

	@Test
	public void testFindById() {
		addTestPlantToDatabase("1", "test1");
		addTestPlantToDatabase("2", "test2");
		assertThat(plantRepository.findById("2"))
				.isEqualTo(new Plant("2", "test2", "kitchen", 7, LocalDate.of(2026, 12, 30)));
	}

	@Test
	public void testSave() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		assertThat(plantRepository.findAll()).containsExactly(plant);
	}

	@Test
	public void testDelete() {
		addTestPlantToDatabase("1", "test1");
		addTestPlantToDatabase("2", "test2");
		plantRepository.delete("1");
		assertThat(plantRepository.findAll())
				.containsExactly(new Plant("2", "test2", "kitchen", 7, LocalDate.of(2026, 12, 30)));
	}

	private void addTestPlantToDatabase(String id, String name) {
		plantCollection.insertOne(new Document().append("id", id).append("name", name).append("location", "kitchen")
				.append("wateringIntervalDays", 7).append("lastWateredDate", "2026-12-30"));
	}

}