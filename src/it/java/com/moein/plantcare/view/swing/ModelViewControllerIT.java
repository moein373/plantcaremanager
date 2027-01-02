package com.moein.plantcare.view.swing;

import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_CARE_DB_NAME;
import static com.moein.plantcare.repository.mongo.PlantMongoRepository.PLANT_COLLECTION_NAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.Collections;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.AfterClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.GenericContainer;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

@RunWith(GUITestRunner.class)
public class ModelViewControllerIT extends AssertJSwingJUnitTestCase {

	@ClassRule
	public static final GenericContainer<?> mongo = new GenericContainer<>("mongo:8.0");

	static {
		mongo.withExposedPorts(27017);
	}

	private FrameFixture window;
	private PlantSwingView plantSwingView;
	private PlantMongoRepository plantRepository;
	private PlantController plantController;
	private MongoClient mongoClient;

	@AfterClass
	public static void tearDownClass() {
		mongo.close();
	}

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create(MongoClientSettings.builder()
				.applyToClusterSettings(builder -> builder.hosts(
						Collections.singletonList(new ServerAddress(mongo.getHost(), mongo.getMappedPort(27017)))))
				.build());
		mongoClient.getDatabase(PLANT_CARE_DB_NAME).drop();
		plantRepository = new PlantMongoRepository(mongoClient, PLANT_CARE_DB_NAME, PLANT_COLLECTION_NAME);
		plantSwingView = GuiActionRunner.execute(() -> new PlantSwingView());
		plantController = new PlantController(plantSwingView, plantRepository);
		plantSwingView.setPlantController(plantController);
		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	@Test
	@GUITest
	public void testAddPlant() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test1");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
		window.button(JButtonMatcher.withText("Add")).click();
		await().untilAsserted(() -> assertThat(plantRepository.findAll())
				.containsExactly(new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30))));
	}

	@Test
	@GUITest
	public void testDeletePlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().untilAsserted(() -> assertThat(plantRepository.findAll()).isEmpty());
	}

	@Test
	@GUITest
	public void testWaterPlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().untilAsserted(() -> assertThat(plantRepository.findAll())
				.containsExactly(new Plant("1", "test1", "kitchen", 7, LocalDate.now())));
	}

	@Test
	@GUITest
	public void testUpdatePlant() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.textBox("nameTextBox").setText("updated");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		await().untilAsserted(() -> assertThat(plantRepository.findAll())
				.containsExactly(new Plant("1", "updated", "kitchen", 7, LocalDate.of(2026, 12, 30))));
	}

}