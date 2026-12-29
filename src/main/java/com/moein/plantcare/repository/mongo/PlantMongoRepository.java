package com.moein.plantcare.repository.mongo;

import java.util.List;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class PlantMongoRepository implements PlantRepository {

	public static final String PLANT_CARE_DB_NAME = "plantcare";
	public static final String PLANT_COLLECTION_NAME = "plant";

	private MongoCollection<Document> plantCollection;

	public PlantMongoRepository(MongoClient mongoClient, String databaseName, String collectionName) {
		MongoDatabase database = mongoClient.getDatabase(databaseName);
		plantCollection = database.getCollection(collectionName);
	}

	@Override
	public List<Plant> findAll() {
		return null;
	}

	@Override
	public Plant findById(String id) {
		return null;
	}

	@Override
	public void save(Plant plant) {
	}

	@Override
	public void delete(String id) {
	}

}