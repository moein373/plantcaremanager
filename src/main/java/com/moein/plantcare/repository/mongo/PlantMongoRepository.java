package com.moein.plantcare.repository.mongo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.bson.Document;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.PlantRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;

public class PlantMongoRepository implements PlantRepository {

	public static final String PLANT_CARE_DB_NAME = "plantcare";
	public static final String PLANT_COLLECTION_NAME = "plant";

	private MongoCollection<Document> plantCollection;

	public PlantMongoRepository(MongoClient mongoClient, String databaseName, String collectionName) {
		MongoDatabase database = mongoClient.getDatabase(databaseName);
		plantCollection = database.getCollection(collectionName);
		plantCollection.createIndex(Indexes.ascending("id"), new IndexOptions().unique(true));
	}

	@Override
	public List<Plant> findAll() {
		return StreamSupport.stream(plantCollection.find().spliterator(), false).map(this::fromDocumentToPlant)
				.collect(Collectors.toList());
	}

	private Plant fromDocumentToPlant(Document document) {
		return new Plant("" + document.get("id"), "" + document.get("name"), "" + document.get("location"),
				document.getInteger("wateringIntervalDays"), LocalDate.parse("" + document.get("lastWateredDate")));
	}

	@Override
	public Plant findById(String id) {
		Document document = plantCollection.find(Filters.eq("id", id)).first();
		if (document != null) {
			return fromDocumentToPlant(document);
		}
		return null;
	}

	@Override
	public void save(Plant plant) {
		plantCollection.replaceOne(Filters.eq("id", plant.getId()),
				new Document().append("id", plant.getId()).append("name", plant.getName())
						.append("location", plant.getLocation())
						.append("wateringIntervalDays", plant.getWateringIntervalDays()).append("lastWateredDate",
								plant.getLastWateredDate().toString()),
				new ReplaceOptions().upsert(true));
	}

	@Override
	public void delete(String id) {
		plantCollection.deleteOne(Filters.eq("id", id));
	}

}