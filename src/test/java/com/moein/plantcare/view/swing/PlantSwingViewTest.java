package com.moein.plantcare.view.swing;

import org.assertj.swing.annotation.GUITest;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.core.matcher.JLabelMatcher;
import org.assertj.swing.edt.GuiActionRunner;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.junit.runner.GUITestRunner;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(GUITestRunner.class)
public class PlantSwingViewTest extends AssertJSwingJUnitTestCase {

	private FrameFixture window;
	private PlantSwingView plantSwingView;

	@Override
	protected void onSetUp() {
		GuiActionRunner.execute(() -> {
			plantSwingView = new PlantSwingView();
			return plantSwingView;
		});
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

}