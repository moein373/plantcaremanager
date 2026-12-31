package com.moein.plantcare.view.swing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;
import java.util.Arrays;

import javax.swing.JButton;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.fixture.JTextComponentFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;

@RunWith(GUITestRunner.class)
public class PlantSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;

	private PlantSwingView plantSwingView;

	private PlantController plantController;

	@Override
	protected void onSetUp() {
		plantController = mock(PlantController.class);
		plantSwingView = GuiActionRunner.execute(() -> new PlantSwingView());
		plantSwingView.setPlantController(plantController);
		window = new FrameFixture(robot(), plantSwingView);
		window.show();
	}

	@Test
	@GUITest
	public void testControlsInitialStates() {
		window.label(JLabelMatcher.withText("id"));
		window.textBox("idTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("name"));
		window.textBox("nameTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("location"));
		window.textBox("locationTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("watering interval days"));
		window.textBox("wateringIntervalDaysTextBox").requireEnabled();
		window.label(JLabelMatcher.withText("last watered date"));
		window.textBox("lastWateredDateTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.list("plantList");
		window.button(JButtonMatcher.withText("Delete Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Water Selected")).requireDisabled();
		window.button(JButtonMatcher.withText("Update Selected")).requireDisabled();
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testWhenAllFieldsAreNonEmptyThenAddButtonShouldBeEnabled() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
		window.button(JButtonMatcher.withText("Add")).requireEnabled();
	}

	@Test
	@GUITest
	public void testWhenAnyFieldIsBlankThenAddButtonShouldBeDisabled() {
		JTextComponentFixture[] textBoxes = { window.textBox("idTextBox"), window.textBox("nameTextBox"),
				window.textBox("locationTextBox"), window.textBox("wateringIntervalDaysTextBox"),
				window.textBox("lastWateredDateTextBox") };
		String[] values = { "1", "test", "kitchen", "7", "2026-12-30" };
		for (int blankIndex = 0; blankIndex < textBoxes.length; blankIndex++) {
			for (JTextComponentFixture textBox : textBoxes) {
				textBox.setText("");
			}
			for (int i = 0; i < textBoxes.length; i++) {
				textBoxes[i].enterText(i == blankIndex ? " " : values[i]);
			}
			window.button(JButtonMatcher.withText("Add")).requireDisabled();
		}
	}

	@Test
	@GUITest
	public void testSelectionButtonsShouldBeEnabledOnlyWhenAPlantIsSelected() {
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel()
				.addElement(new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30))));
		window.list("plantList").selectItem(0);
		JButtonFixture deleteButton = window.button(JButtonMatcher.withText("Delete Selected"));
		JButtonFixture waterButton = window.button(JButtonMatcher.withText("Water Selected"));
		JButtonFixture updateButton = window.button(JButtonMatcher.withText("Update Selected"));
		deleteButton.requireEnabled();
		waterButton.requireEnabled();
		updateButton.requireEnabled();
		window.list("plantList").clearSelection();
		deleteButton.requireDisabled();
		waterButton.requireDisabled();
		updateButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testWhenWateringIntervalDaysIsNotANumberThenAddButtonShouldBeDisabled() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").enterText("abc");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
	}

	@Test
	@GUITest
	public void testWhenWateringIntervalDaysIsNotPositiveThenAddButtonShouldBeDisabled() {
		String[] invalidIntervals = { "0", "-1" };
		for (String invalidInterval : invalidIntervals) {
			window.textBox("idTextBox").setText("");
			window.textBox("nameTextBox").setText("");
			window.textBox("locationTextBox").setText("");
			window.textBox("wateringIntervalDaysTextBox").setText("");
			window.textBox("lastWateredDateTextBox").setText("");
			window.textBox("idTextBox").enterText("1");
			window.textBox("nameTextBox").enterText("test");
			window.textBox("locationTextBox").enterText("kitchen");
			window.textBox("wateringIntervalDaysTextBox").enterText(invalidInterval);
			window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
			window.button(JButtonMatcher.withText("Add")).requireDisabled();
		}
	}

	@Test
	@GUITest
	public void testWhenLastWateredDateIsInvalidThenAddButtonShouldBeDisabled() {
		String[] invalidDates = { "abc", "2026-13-01" };
		for (String invalidDate : invalidDates) {
			window.textBox("idTextBox").setText("");
			window.textBox("nameTextBox").setText("");
			window.textBox("locationTextBox").setText("");
			window.textBox("wateringIntervalDaysTextBox").setText("");
			window.textBox("lastWateredDateTextBox").setText("");
			window.textBox("idTextBox").enterText("1");
			window.textBox("nameTextBox").enterText("test");
			window.textBox("locationTextBox").enterText("kitchen");
			window.textBox("wateringIntervalDaysTextBox").enterText("7");
			window.textBox("lastWateredDateTextBox").enterText(invalidDate);
			window.button(JButtonMatcher.withText("Add")).requireDisabled();
		}
	}

	@Test
	@GUITest
	public void testSelectingPlantShouldFillTextFieldsAndDisableIdAndAddButton() {
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel()
				.addElement(new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30))));
		window.list("plantList").selectItem(0);
		window.textBox("idTextBox").requireText("1").requireDisabled();
		window.textBox("nameTextBox").requireText("test");
		window.textBox("locationTextBox").requireText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").requireText("7");
		window.textBox("lastWateredDateTextBox").requireText("2026-12-30");
		window.button(JButtonMatcher.withText("Add")).requireDisabled();
		window.list("plantList").clearSelection();
		window.textBox("idTextBox").requireEnabled();
		window.button(JButtonMatcher.withText("Add")).requireEnabled();
	}

	@Test
	@GUITest
	public void testUpdateButtonShouldBeEnabledOnlyWhenSelectedPlantFieldsAreValid() {
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel()
				.addElement(new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30))));
		window.list("plantList").selectItem(0);
		JButtonFixture updateButton = window.button(JButtonMatcher.withText("Update Selected"));
		updateButton.requireEnabled();
		window.textBox("nameTextBox").selectAll().enterText(" ");
		updateButton.requireDisabled();
		window.button(JButtonMatcher.withText("Delete Selected")).requireEnabled();
		window.button(JButtonMatcher.withText("Water Selected")).requireEnabled();
		window.textBox("nameTextBox").selectAll().enterText("test");
		updateButton.requireEnabled();
		window.textBox("wateringIntervalDaysTextBox").selectAll().enterText("abc");
		updateButton.requireDisabled();
		window.textBox("wateringIntervalDaysTextBox").selectAll().enterText("7");
		updateButton.requireEnabled();
		window.textBox("lastWateredDateTextBox").selectAll().enterText("abc");
		updateButton.requireDisabled();
	}

	@Test
	@GUITest
	public void testShowAllPlantsShouldAddPlantDescriptionsToTheList() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "balcony", 3, LocalDate.of(2026, 12, 29));
		GuiActionRunner.execute(() -> plantSwingView.showAllPlants(Arrays.asList(plant1, plant2)));
		String[] listContents = window.list("plantList").contents();
		assertThat(listContents).containsExactly(plant1.toString(), plant2.toString());
	}

	@Test
	@GUITest
	public void testShowErrorShouldShowTheMessageInTheErrorLabel() {
		Plant plant = new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30));
		GuiActionRunner.execute(() -> plantSwingView.showError("error message", plant));
		window.label("errorMessageLabel").requireVisible().requireText("error message: " + plant);
		assertThat(GuiActionRunner.execute(() -> window.label("errorMessageLabel").target().getHeight()))
				.isGreaterThan(0);
	}

	@Test
	@GUITest
	public void testPlantAddedShouldAddThePlantToTheListAndResetTheErrorLabel() {
		Plant plant = new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30));
		GuiActionRunner.execute(() -> plantSwingView.showError("error message", plant));
		GuiActionRunner.execute(() -> plantSwingView.plantAdded(plant));
		String[] listContents = window.list("plantList").contents();
		assertThat(listContents).containsExactly(plant.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testPlantRemovedShouldRemoveThePlantFromTheListAndResetTheErrorLabel() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "balcony", 3, LocalDate.of(2026, 12, 29));
		GuiActionRunner.execute(() -> plantSwingView.showAllPlants(Arrays.asList(plant1, plant2)));
		GuiActionRunner.execute(() -> plantSwingView.showError("error message", plant1));
		GuiActionRunner.execute(
				() -> plantSwingView.plantRemoved(new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30))));
		String[] listContents = window.list("plantList").contents();
		assertThat(listContents).containsExactly(plant2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testPlantUpdatedShouldReplaceThePlantInTheListAndResetTheErrorLabel() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "balcony", 3, LocalDate.of(2026, 12, 29));
		Plant updatedPlant = new Plant("1", "updated", "garden", 5, LocalDate.of(2026, 12, 31));
		GuiActionRunner.execute(() -> plantSwingView.showAllPlants(Arrays.asList(plant1, plant2)));
		GuiActionRunner.execute(() -> plantSwingView.showError("error message", plant1));
		GuiActionRunner.execute(() -> plantSwingView.plantUpdated(updatedPlant));
		String[] listContents = window.list("plantList").contents();
		assertThat(listContents).containsExactly(updatedPlant.toString(), plant2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testPlantUpdatedShouldDoNothingWhenPlantIsNotInTheList() {
		Plant plant1 = new Plant("1", "test1", "kitchen", 7, LocalDate.of(2026, 12, 30));
		Plant plant2 = new Plant("2", "test2", "balcony", 3, LocalDate.of(2026, 12, 29));
		Plant updatedPlant = new Plant("3", "updated", "garden", 5, LocalDate.of(2026, 12, 31));
		GuiActionRunner.execute(() -> plantSwingView.showAllPlants(Arrays.asList(plant1, plant2)));
		GuiActionRunner.execute(() -> plantSwingView.showError("error message", plant1));
		GuiActionRunner.execute(() -> plantSwingView.plantUpdated(updatedPlant));
		String[] listContents = window.list("plantList").contents();
		assertThat(listContents).containsExactly(plant1.toString(), plant2.toString());
		window.label("errorMessageLabel").requireText(" ");
	}

	@Test
	@GUITest
	public void testAddButtonShouldDelegateToPlantControllerNewPlant() {
		window.textBox("idTextBox").enterText("1");
		window.textBox("nameTextBox").enterText("test");
		window.textBox("locationTextBox").enterText("kitchen");
		window.textBox("wateringIntervalDaysTextBox").enterText("7");
		window.textBox("lastWateredDateTextBox").enterText("2026-12-30");
		window.button(JButtonMatcher.withText("Add")).click();
		verify(plantController).newPlant(new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30)));
	}

	@Test
	@GUITest
	public void testDeleteButtonShouldDelegateToPlantControllerDeletePlant() {
		Plant plant = new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Delete Selected")).click();
		verify(plantController).deletePlant(plant);
	}

	@Test
	@GUITest
	public void testWaterButtonShouldDelegateToPlantControllerWaterPlant() {
		Plant plant = new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.button(JButtonMatcher.withText("Water Selected")).click();
		verify(plantController).waterPlant(plant);
	}

	@Test
	@GUITest
	public void testUpdateButtonShouldDelegateToPlantControllerUpdatePlant() {
		Plant plant = new Plant("1", "test", "kitchen", 7, LocalDate.of(2026, 12, 30));
		GuiActionRunner.execute(() -> plantSwingView.getListPlantsModel().addElement(plant));
		window.list("plantList").selectItem(0);
		window.textBox("nameTextBox").selectAll().enterText("updated");
		window.textBox("locationTextBox").selectAll().enterText("garden");
		window.textBox("wateringIntervalDaysTextBox").selectAll().enterText("5");
		window.textBox("lastWateredDateTextBox").selectAll().enterText("2026-12-31");
		window.button(JButtonMatcher.withText("Update Selected")).click();
		verify(plantController).updatePlant(new Plant("1", "updated", "garden", 5, LocalDate.of(2026, 12, 31)));
	}

}