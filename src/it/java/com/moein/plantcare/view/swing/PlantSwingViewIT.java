package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.net.InetSocketAddress;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.repository.mongo.PlantMongoRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

@RunWith(GUITestRunner.class)
public class PlantSwingViewIT extends AssertJSwingJUnitTestCase {

	private static MongoServer server;
	private static InetSocketAddress serverAddress;

	private FrameFixture window;
	private PlantSwingView plantSwingView;
	private PlantMongoRepository plantRepository;
	private PlantController plantController;
	private MongoClient mongoClient;

	@BeforeClass
	public static void setupServer() {
		server = new MongoServer(new MemoryBackend());
		serverAddress = server.bind();
	}

	@AfterClass
	public static void shutdownServer() {
		server.shutdown();
	}

	@Override
	protected void onSetUp() {
		mongoClient = MongoClients.create("mongodb://" + serverAddress.getHostName() + ":" + serverAddress.getPort());
		mongoClient.getDatabase(PlantMongoRepository.PLANT_CARE_DB_NAME).drop();
		plantRepository = new PlantMongoRepository(mongoClient, PlantMongoRepository.PLANT_CARE_DB_NAME,
				PlantMongoRepository.PLANT_COLLECTION_NAME);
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
	public void testAllPlants() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant1);
		plantRepository.save(plant2);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant1.toString(),
				plant2.toString()));
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		enterPlantFields("1", "test1", "kitchen", "7", "2026-12-30");
		window.button(JButtonMatcher.withText("Add")).click();
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		await().untilAsserted(() -> {
			assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
			assertThat(plantRepository.findAll()).containsExactly(plant);
		});
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		enterPlantFields("1", "test1", "kitchen", "7", "2026-12-30");
		window.button(JButtonMatcher.withText("Add")).click();
		await().untilAsserted(() -> {
			window.label("errorMessageLabel").requireText("Already existing plant with id 1: " + plant);
			assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
		});
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().untilAsserted(() -> {
			assertThat(window.list("plantList").contents()).isEmpty();
			assertThat(plantRepository.findAll()).isEmpty();
		});
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantSwingView.showAllPlants(Collections.singletonList(plant));
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().untilAsserted(() -> {
			window.label("errorMessageLabel").requireText("No existing plant with id 1: " + plant);
			assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
		});
	}

	@Test
	@GUITest
	public void testWaterButtonSuccess() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		Plant wateredPlant = new Plant("1", "test1", "kitchen", 7, LocalDate.now());
		await().untilAsserted(() -> assertThat(plantRepository.findAll()).containsExactly(wateredPlant));
	}

	@Test
	@GUITest
	public void testWaterButtonError() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantSwingView.showAllPlants(Collections.singletonList(plant));
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().untilAsserted(
				() -> window.label("errorMessageLabel").requireText("No existing plant with id 1: " + plant));
	}

	@Test
	@GUITest
	public void testUpdateButtonSuccess() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantRepository.save(plant);
		plantController.allPlants();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.textBox("nameTextBox").setText("updated");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		Plant updatedPlant = new Plant("1", "updated", "kitchen", 7, LocalDate.of(2026, 12, 30));
		await().untilAsserted(() -> {
			assertThat(window.list("plantList").contents()).containsExactly(updatedPlant.toString());
			assertThat(plantRepository.findAll()).containsExactly(updatedPlant);
		});
	}

	@Test
	@GUITest
	public void testUpdateButtonError() {
		Plant plant = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		plantSwingView.showAllPlants(Arrays.asList(plant));
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).containsExactly(plant.toString()));
		window.list("plantList").selectItem(0);
		window.textBox("nameTextBox").setText("updated");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		Plant updatedPlant = new Plant("1", "updated", "kitchen", 7, LocalDate.of(2026, 12, 30));
		await().untilAsserted(() -> {
			window.label("errorMessageLabel").requireText("No existing plant with id 1: " + updatedPlant);
			assertThat(window.list("plantList").contents()).containsExactly(plant.toString());
		});
	}

	private void enterPlantFields(String id, String name, String location, String wateringIntervalDays,
			String lastWateredDate) {
		window.textBox("idTextBox").enterText(id);
		window.textBox("nameTextBox").enterText(name);
		window.textBox("locationTextBox").enterText(location);
		window.textBox("wateringIntervalDaysTextBox").enterText(wateringIntervalDays);
		window.textBox("lastWateredDateTextBox").enterText(lastWateredDate);
	}

}