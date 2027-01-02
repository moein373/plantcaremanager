package com.moein.plantcare.app.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.LocalDate;
import java.util.Collections;
import java.util.regex.Pattern;

import javax.swing.JFrame;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.launcher.ApplicationLauncher;
import org.bson.Document;
import org.junit.AfterClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.testcontainers.containers.GenericContainer;

import com.mongodb.MongoClientSettings;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.model.Filters;

@RunWith(GUITestRunner.class)
public class PlantSwingAppE2E extends AssertJSwingJUnitTestCase {

	private static final String DB_NAME = "test-db";
	private static final String COLLECTION_NAME = "test-collection";
	private static final String PLANT_FIXTURE_1_ID = "1";
	private static final String PLANT_FIXTURE_1_NAME = "test1";
	private static final String PLANT_FIXTURE_2_ID = "2";
	private static final String PLANT_FIXTURE_2_NAME = "test2";

	@ClassRule
	public static final GenericContainer<?> mongo = new GenericContainer<>("mongo:8.0");

	static {
		mongo.withExposedPorts(27017);
	}

	@AfterClass
	public static void tearDownClass() {
		mongo.close();
	}

	private MongoClient mongoClient;
	private FrameFixture window;

	@Override
	protected void onSetUp() {
		String containerHost = mongo.getHost();
		Integer mappedPort = mongo.getMappedPort(27017);
		mongoClient = MongoClients.create(MongoClientSettings.builder().applyToClusterSettings(
				builder -> builder.hosts(Collections.singletonList(new ServerAddress(containerHost, mappedPort))))
				.build());
		mongoClient.getDatabase(DB_NAME).drop();
		addTestPlantToDatabase(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME);
		addTestPlantToDatabase(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME);
		ApplicationLauncher.application("com.moein.plantcare.app.swing.PlantSwingApp")
				.withArgs("--mongo-host=" + containerHost, "--mongo-port=" + mappedPort.toString(),
						"--db-name=" + DB_NAME, "--db-collection=" + COLLECTION_NAME)
				.start();
		window = WindowFinder.findFrame(new GenericTypeMatcher<JFrame>(JFrame.class) {
			@Override
			protected boolean isMatching(JFrame frame) {
				return "Plant View".equals(frame.getTitle()) && frame.isShowing();
			}
		}).using(robot());
		await().untilAsserted(() -> assertThat(window.list("plantList").contents()).hasSize(2));
	}

	@Override
	protected void onTearDown() {
		mongoClient.close();
	}

	private void addTestPlantToDatabase(String id, String name) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME)
				.insertOne(new Document().append("id", id).append("name", name).append("location", "kitchen")
						.append("wateringIntervalDays", 7).append("lastWateredDate", "2026-12-30"));
	}

	private void removeTestPlantFromDatabase(String id) {
		mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME).deleteOne(Filters.eq("id", id));
	}

	private void enterPlantFields(String id, String name) {
		window.textBox("idTextBox").enterText(id);
		window.textBox("nameTextBox").enterText(name);
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
	}

	@Test
	@GUITest
	public void testOnStartAllDatabaseElementsAreShown() {
		assertThat(window.list("plantList").contents())
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_1_ID, PLANT_FIXTURE_1_NAME))
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_2_ID, PLANT_FIXTURE_2_NAME));
	}

	@Test
	@GUITest
	public void testAddButtonSuccess() {
		enterPlantFields("10", "new plant");
		window.button(JButtonMatcher.withText("Add")).click();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents())
				.anySatisfy(e -> assertThat(e).contains("10", "new plant")));
	}

	@Test
	@GUITest
	public void testAddButtonError() {
		enterPlantFields(PLANT_FIXTURE_1_ID, "new one");
		window.button(JButtonMatcher.withText("Add")).click();
		await().untilAsserted(() -> assertThat(window.label("errorMessageLabel").text()).contains(PLANT_FIXTURE_1_ID,
				PLANT_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testDeleteButtonSuccess() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().untilAsserted(
				() -> assertThat(window.list("plantList").contents()).noneMatch(e -> e.contains(PLANT_FIXTURE_1_NAME)));
	}

	@Test
	@GUITest
	public void testDeleteButtonError() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		await().untilAsserted(() -> assertThat(window.label("errorMessageLabel").text()).contains(PLANT_FIXTURE_1_ID,
				PLANT_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testWaterButtonSuccess() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().untilAsserted(() -> assertThat(mongoClient.getDatabase(DB_NAME).getCollection(COLLECTION_NAME)
				.find(Filters.eq("id", PLANT_FIXTURE_1_ID)).first().getString("lastWateredDate"))
				.isEqualTo(LocalDate.now().toString()));
	}

	@Test
	@GUITest
	public void testWaterButtonError() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		await().untilAsserted(() -> assertThat(window.label("errorMessageLabel").text()).contains(PLANT_FIXTURE_1_ID,
				PLANT_FIXTURE_1_NAME));
	}

	@Test
	@GUITest
	public void testUpdateButtonSuccess() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		window.textBox("nameTextBox").setText("updated");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		await().untilAsserted(() -> assertThat(window.list("plantList").contents())
				.anySatisfy(e -> assertThat(e).contains(PLANT_FIXTURE_1_ID, "updated")));
	}

	@Test
	@GUITest
	public void testUpdateButtonError() {
		window.list("plantList").selectItem(Pattern.compile(".*" + PLANT_FIXTURE_1_NAME + ".*"));
		removeTestPlantFromDatabase(PLANT_FIXTURE_1_ID);
		window.textBox("nameTextBox").setText("updated");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		await().untilAsserted(
				() -> assertThat(window.label("errorMessageLabel").text()).contains(PLANT_FIXTURE_1_ID, "updated"));
	}

}