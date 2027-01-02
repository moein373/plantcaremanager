package com.moein.plantcare.app.swing;

import java.awt.EventQueue;
import java.util.Collections;
import java.util.concurrent.Callable;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.moein.plantcare.view.swing.PlantSwingView;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClients;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class PlantSwingApp implements Callable<Void> {

	@Option(names = { "--mongo-host" }, description = "MongoDB host address")
	private String mongoHost = "localhost";

	@Option(names = { "--mongo-port" }, description = "MongoDB host port")
	private int mongoPort = 27017;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = PlantMongoRepository.PLANT_CARE_DB_NAME;

	@Option(names = { "--db-collection" }, description = "Collection name")
	private String collectionName = PlantMongoRepository.PLANT_COLLECTION_NAME;

	public static void main(String[] args) {
		new CommandLine(new PlantSwingApp()).execute(args);
	}

	@Override
	public Void call() throws Exception {
		EventQueue.invokeLater(() -> {
			PlantMongoRepository plantRepository = new PlantMongoRepository(MongoClients.create(MongoClientSettings
					.builder()
					.applyToClusterSettings(builder -> builder
							.hosts(Collections.singletonList(new ServerAddress(mongoHost, mongoPort))))
					.build()), databaseName, collectionName);
			PlantSwingView plantView = new PlantSwingView();
			PlantController plantController = new PlantController(plantView, plantRepository);
			plantView.setPlantController(plantController);
			plantView.setVisible(true);
			plantController.allPlants();
		});
		return null;
	}

}