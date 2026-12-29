package com.moein.plantcare.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.moein.plantcare.model.Plant;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

public class PlantMongoRepositoryTest {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private MongoClient mongoClient;
	private PlantMongoRepository plantRepository;
	private MongoCollection<Document> plantCollection;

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
		MongoDatabase database = mongoClient.getDatabase(PlantMongoRepository.PLANT_CARE_DB_NAME);
		database.drop();
		plantRepository = new PlantMongoRepository(mongoClient, PlantMongoRepository.PLANT_CARE_DB_NAME,
				PlantMongoRepository.PLANT_COLLECTION_NAME);
		plantCollection = database.getCollection(PlantMongoRepository.PLANT_COLLECTION_NAME);
	}

	@After
	public void tearDown() {
		mongoClient.close();
	}

	@Test
	public void testFindAllWhenDatabaseIsEmpty() {
		assertThat(plantRepository.findAll()).isEmpty();
	}

	@Test
	public void testFindAllWhenDatabaseIsNotEmpty() {
		addTestPlantToDatabase("1", "rose", "kitchen", 3, "2026-12-20");
		addTestPlantToDatabase("2", "cactus", "balcony", 7, "2026-12-21");
		assertThat(plantRepository.findAll()).containsExactly(
				new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20)),
				new Plant("2", "cactus", "balcony", 7, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testFindByIdNotFound() {
		assertThat(plantRepository.findById("1")).isNull();
	}

	@Test
	public void testFindByIdFound() {
		addTestPlantToDatabase("1", "rose", "kitchen", 3, "2026-12-20");
		addTestPlantToDatabase("2", "cactus", "balcony", 7, "2026-12-21");
		assertThat(plantRepository.findById("2"))
				.isEqualTo(new Plant("2", "cactus", "balcony", 7, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testSave() {
		plantRepository.save(new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20)));
		assertThat(readAllPlantsFromDatabase())
				.containsExactly(new Plant("1", "rose", "kitchen", 3, LocalDate.of(2026, 12, 20)));
	}

	@Test
	public void testSaveExistingPlant() {
		addTestPlantToDatabase("1", "rose", "kitchen", 3, "2026-12-20");
		plantRepository.save(new Plant("1", "cactus", "balcony", 7, LocalDate.of(2026, 12, 22)));
		assertThat(readAllPlantsFromDatabase())
				.containsExactly(new Plant("1", "cactus", "balcony", 7, LocalDate.of(2026, 12, 22)));
	}

	@Test
	public void testDelete() {
		addTestPlantToDatabase("1", "rose", "kitchen", 3, "2026-12-20");
		addTestPlantToDatabase("2", "cactus", "balcony", 7, "2026-12-21");
		plantRepository.delete("1");
		assertThat(readAllPlantsFromDatabase())
				.containsExactly(new Plant("2", "cactus", "balcony", 7, LocalDate.of(2026, 12, 21)));
	}

	@Test
	public void testDuplicateIdIsRejected() {
		addTestPlantToDatabase("1", "rose", "kitchen", 3, "2026-12-20");
		assertThatThrownBy(() -> addTestPlantToDatabase("1", "cactus", "balcony", 7, "2026-12-21"))
				.isInstanceOf(MongoWriteException.class);
	}

	private void addTestPlantToDatabase(String id, String name, String location, int wateringIntervalDays,
			String lastWateredDate) {
		plantCollection.insertOne(new Document().append("id", id).append("name", name).append("location", location)
				.append("wateringIntervalDays", wateringIntervalDays).append("lastWateredDate", lastWateredDate));
	}

	private List<Plant> readAllPlantsFromDatabase() {
		return StreamSupport.stream(plantCollection.find().spliterator(), false)
				.map(d -> new Plant("" + d.get("id"), "" + d.get("name"), "" + d.get("location"),
						d.getInteger("wateringIntervalDays"), LocalDate.parse("" + d.get("lastWateredDate"))))
				.collect(Collectors.toList());
	}

}