package com.moein.plantcare.repository.mongo;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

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
	private MongoCollection<org.bson.Document> plantCollection;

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
		plantRepository = new PlantMongoRepository(mongoClient, PlantMongoRepository.PLANT_CARE_DB_NAME,
				PlantMongoRepository.PLANT_COLLECTION_NAME);
		MongoDatabase database = mongoClient.getDatabase(PlantMongoRepository.PLANT_CARE_DB_NAME);
		database.drop();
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

}