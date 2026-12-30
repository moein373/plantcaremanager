package com.moein.plantcare.view.swing;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.moein.plantcare.model.Plant;
import com.moein.plantcare.view.PlantView;

public class PlantSwingView extends JFrame implements PlantView {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;

	public PlantSwingView() {
		setTitle("Plant View");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 400);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
	}

	@Override
	public void showAllPlants(List<Plant> plants) {
	}

	@Override
	public void showError(String message, Plant plant) {
	}

	@Override
	public void plantAdded(Plant plant) {
	}

	@Override
	public void plantRemoved(Plant plant) {
	}

	@Override
	public void plantUpdated(Plant plant) {
	}

}