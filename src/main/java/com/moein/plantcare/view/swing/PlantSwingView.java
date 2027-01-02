package com.moein.plantcare.view.swing;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.moein.plantcare.controller.PlantController;
import com.moein.plantcare.model.Plant;
import com.moein.plantcare.view.PlantView;

public class PlantSwingView extends JFrame implements PlantView {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JTextField txtId;
	private JTextField txtName;
	private JTextField txtLocation;
	private JTextField txtWateringIntervalDays;
	private JTextField txtLastWateredDate;
	private JButton btnAdd;
	private JScrollPane scrollPane;
	private JList<Plant> listPlants;
	private DefaultListModel<Plant> listPlantsModel = new DefaultListModel<>();
	private JButton btnDeleteSelected;
	private JButton btnWaterSelected;
	private JButton btnUpdateSelected;
	private JLabel lblErrorMessage;
	private PlantController plantController;

	public PlantSwingView() {
		setTitle("Plant View");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 400);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		GridBagLayout gbl_contentPane = new GridBagLayout();
		gbl_contentPane.columnWidths = new int[] { 0, 0, 0, 0 };
		gbl_contentPane.rowHeights = new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
		gbl_contentPane.columnWeights = new double[] { 1.0, 0.0, 1.0, Double.MIN_VALUE };
		gbl_contentPane.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0.0, Double.MIN_VALUE };
		contentPane.setLayout(gbl_contentPane);

		JLabel lblId = new JLabel("id");
		GridBagConstraints gbc_lblId = new GridBagConstraints();
		gbc_lblId.insets = new Insets(0, 0, 5, 5);
		gbc_lblId.gridx = 0;
		gbc_lblId.gridy = 0;
		contentPane.add(lblId, gbc_lblId);

		txtId = new JTextField();
		txtId.setName("idTextBox");
		GridBagConstraints gbc_txtId = new GridBagConstraints();
		gbc_txtId.insets = new Insets(0, 0, 5, 5);
		gbc_txtId.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtId.gridx = 1;
		gbc_txtId.gridy = 0;
		contentPane.add(txtId, gbc_txtId);
		txtId.setColumns(10);

		JLabel lblName = new JLabel("name");
		GridBagConstraints gbc_lblName = new GridBagConstraints();
		gbc_lblName.insets = new Insets(0, 0, 5, 5);
		gbc_lblName.gridx = 0;
		gbc_lblName.gridy = 1;
		contentPane.add(lblName, gbc_lblName);

		txtName = new JTextField();
		txtName.setName("nameTextBox");
		GridBagConstraints gbc_txtName = new GridBagConstraints();
		gbc_txtName.insets = new Insets(0, 0, 5, 5);
		gbc_txtName.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtName.gridx = 1;
		gbc_txtName.gridy = 1;
		contentPane.add(txtName, gbc_txtName);
		txtName.setColumns(10);

		JLabel lblLocation = new JLabel("location");
		GridBagConstraints gbc_lblLocation = new GridBagConstraints();
		gbc_lblLocation.insets = new Insets(0, 0, 5, 5);
		gbc_lblLocation.gridx = 0;
		gbc_lblLocation.gridy = 2;
		contentPane.add(lblLocation, gbc_lblLocation);

		txtLocation = new JTextField();
		txtLocation.setName("locationTextBox");
		GridBagConstraints gbc_txtLocation = new GridBagConstraints();
		gbc_txtLocation.insets = new Insets(0, 0, 5, 5);
		gbc_txtLocation.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtLocation.gridx = 1;
		gbc_txtLocation.gridy = 2;
		contentPane.add(txtLocation, gbc_txtLocation);
		txtLocation.setColumns(10);

		JLabel lblWateringIntervalDays = new JLabel("watering interval days");
		GridBagConstraints gbc_lblWateringIntervalDays = new GridBagConstraints();
		gbc_lblWateringIntervalDays.insets = new Insets(0, 0, 5, 5);
		gbc_lblWateringIntervalDays.gridx = 0;
		gbc_lblWateringIntervalDays.gridy = 3;
		contentPane.add(lblWateringIntervalDays, gbc_lblWateringIntervalDays);

		txtWateringIntervalDays = new JTextField();
		txtWateringIntervalDays.setName("wateringIntervalDaysTextBox");
		GridBagConstraints gbc_txtWateringIntervalDays = new GridBagConstraints();
		gbc_txtWateringIntervalDays.insets = new Insets(0, 0, 5, 5);
		gbc_txtWateringIntervalDays.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtWateringIntervalDays.gridx = 1;
		gbc_txtWateringIntervalDays.gridy = 3;
		contentPane.add(txtWateringIntervalDays, gbc_txtWateringIntervalDays);
		txtWateringIntervalDays.setColumns(10);

		JLabel lblLastWateredDate = new JLabel("last watered date");
		GridBagConstraints gbc_lblLastWateredDate = new GridBagConstraints();
		gbc_lblLastWateredDate.insets = new Insets(0, 0, 5, 5);
		gbc_lblLastWateredDate.gridx = 0;
		gbc_lblLastWateredDate.gridy = 4;
		contentPane.add(lblLastWateredDate, gbc_lblLastWateredDate);

		txtLastWateredDate = new JTextField();
		txtLastWateredDate.setName("lastWateredDateTextBox");
		GridBagConstraints gbc_txtLastWateredDate = new GridBagConstraints();
		gbc_txtLastWateredDate.insets = new Insets(0, 0, 5, 5);
		gbc_txtLastWateredDate.fill = GridBagConstraints.HORIZONTAL;
		gbc_txtLastWateredDate.gridx = 1;
		gbc_txtLastWateredDate.gridy = 4;
		contentPane.add(txtLastWateredDate, gbc_txtLastWateredDate);
		txtLastWateredDate.setColumns(10);

		btnAdd = new JButton("Add");
		btnAdd.setName("addButton");
		btnAdd.setEnabled(false);
		GridBagConstraints gbc_btnAdd = new GridBagConstraints();
		gbc_btnAdd.insets = new Insets(0, 0, 5, 5);
		gbc_btnAdd.gridx = 1;
		gbc_btnAdd.gridy = 5;
		contentPane.add(btnAdd, gbc_btnAdd);

		scrollPane = new JScrollPane();
		GridBagConstraints gbc_scrollPane = new GridBagConstraints();
		gbc_scrollPane.weighty = 1.0;
		gbc_scrollPane.weightx = 1.0;
		gbc_scrollPane.gridwidth = 2;
		gbc_scrollPane.insets = new Insets(0, 0, 5, 5);
		gbc_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_scrollPane.gridx = 0;
		gbc_scrollPane.gridy = 6;
		contentPane.add(scrollPane, gbc_scrollPane);

		listPlants = new JList<>(listPlantsModel);
		listPlants.setName("plantList");
		listPlants.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		scrollPane.setViewportView(listPlants);

		btnDeleteSelected = new JButton("Delete Selected");
		btnDeleteSelected.setName("deleteSelectedButton");
		btnDeleteSelected.setEnabled(false);
		GridBagConstraints gbc_btnDeleteSelected = new GridBagConstraints();
		gbc_btnDeleteSelected.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnDeleteSelected.insets = new Insets(0, 0, 5, 5);
		gbc_btnDeleteSelected.gridx = 0;
		gbc_btnDeleteSelected.gridy = 7;
		contentPane.add(btnDeleteSelected, gbc_btnDeleteSelected);

		btnWaterSelected = new JButton("Water Selected");
		btnWaterSelected.setName("waterSelectedButton");
		btnWaterSelected.setEnabled(false);
		GridBagConstraints gbc_btnWaterSelected = new GridBagConstraints();
		gbc_btnWaterSelected.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnWaterSelected.insets = new Insets(0, 0, 5, 5);
		gbc_btnWaterSelected.gridx = 1;
		gbc_btnWaterSelected.gridy = 7;
		contentPane.add(btnWaterSelected, gbc_btnWaterSelected);

		btnUpdateSelected = new JButton("Update Selected");
		btnUpdateSelected.setName("updateSelectedButton");
		btnUpdateSelected.setEnabled(false);
		GridBagConstraints gbc_btnUpdateSelected = new GridBagConstraints();
		gbc_btnUpdateSelected.insets = new Insets(0, 0, 5, 0);
		gbc_btnUpdateSelected.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnUpdateSelected.gridx = 2;
		gbc_btnUpdateSelected.gridy = 7;
		contentPane.add(btnUpdateSelected, gbc_btnUpdateSelected);

		lblErrorMessage = new JLabel(" ");
		lblErrorMessage.setName("errorMessageLabel");
		GridBagConstraints gbc_lblErrorMessage = new GridBagConstraints();
		gbc_lblErrorMessage.fill = GridBagConstraints.HORIZONTAL;
		gbc_lblErrorMessage.gridwidth = 3;
		gbc_lblErrorMessage.insets = new Insets(0, 0, 0, 5);
		gbc_lblErrorMessage.gridx = 0;
		gbc_lblErrorMessage.gridy = 8;
		contentPane.add(lblErrorMessage, gbc_lblErrorMessage);

		KeyAdapter btnAddEnabler = new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) {
				updateButtonsState();
			}
		};
		txtId.addKeyListener(btnAddEnabler);
		txtName.addKeyListener(btnAddEnabler);
		txtLocation.addKeyListener(btnAddEnabler);
		txtWateringIntervalDays.addKeyListener(btnAddEnabler);
		txtLastWateredDate.addKeyListener(btnAddEnabler);

		listPlants.addListSelectionListener(e -> {
			Plant selectedPlant = listPlants.getSelectedValue();
			if (selectedPlant != null) {
				txtId.setText(selectedPlant.getId());
				txtName.setText(selectedPlant.getName());
				txtLocation.setText(selectedPlant.getLocation());
				txtWateringIntervalDays.setText(Integer.toString(selectedPlant.getWateringIntervalDays()));
				txtLastWateredDate.setText(selectedPlant.getLastWateredDate().toString());
			}
			updateButtonsState();
		});

		btnAdd.addActionListener(e -> {
			Plant plant = plantFromFields();
			new Thread(() -> plantController.newPlant(plant)).start();
		});

		btnDeleteSelected.addActionListener(e -> {
			Plant plant = listPlants.getSelectedValue();
			new Thread(() -> plantController.deletePlant(plant)).start();
		});

		btnWaterSelected.addActionListener(e -> {
			Plant plant = listPlants.getSelectedValue();
			new Thread(() -> plantController.waterPlant(plant)).start();
		});

		btnUpdateSelected.addActionListener(e -> {
			Plant plant = plantFromFields();
			new Thread(() -> plantController.updatePlant(plant)).start();
		});
	}

	public void setPlantController(PlantController plantController) {
		this.plantController = plantController;
	}

	private Plant plantFromFields() {
		return new Plant(txtId.getText().trim(), txtName.getText().trim(), txtLocation.getText().trim(),
				Integer.parseInt(txtWateringIntervalDays.getText().trim()),
				LocalDate.parse(txtLastWateredDate.getText().trim()));
	}

	private void updateButtonsState() {
		boolean plantSelected = listPlants.getSelectedIndex() != -1;
		boolean fieldsValid = areFieldsValid();
		txtId.setEnabled(!plantSelected);
		btnAdd.setEnabled(!plantSelected && fieldsValid);
		btnDeleteSelected.setEnabled(plantSelected);
		btnWaterSelected.setEnabled(plantSelected);
		btnUpdateSelected.setEnabled(plantSelected && fieldsValid);
	}

	private boolean areFieldsValid() {
		return !txtId.getText().trim().isEmpty() && !txtName.getText().trim().isEmpty()
				&& !txtLocation.getText().trim().isEmpty() && !txtWateringIntervalDays.getText().trim().isEmpty()
				&& !txtLastWateredDate.getText().trim().isEmpty() && isWateringIntervalDaysValid()
				&& isLastWateredDateValid();
	}

	private boolean isWateringIntervalDaysValid() {
		try {
			return Integer.parseInt(txtWateringIntervalDays.getText().trim()) > 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private boolean isLastWateredDateValid() {
		try {
			LocalDate.parse(txtLastWateredDate.getText().trim());
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}

	DefaultListModel<Plant> getListPlantsModel() {
		return listPlantsModel;
	}

	@Override
	public void showAllPlants(List<Plant> plants) {
		SwingUtilities.invokeLater(() -> plants.stream().forEach(listPlantsModel::addElement));
	}

	@Override
	public void showError(String message, Plant plant) {
		SwingUtilities.invokeLater(() -> lblErrorMessage.setText(message + ": " + plant));
	}

	@Override
	public void plantAdded(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.addElement(plant);
			resetErrorLabel();
		});
	}

	@Override
	public void plantRemoved(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			listPlantsModel.removeElement(plant);
			resetErrorLabel();
		});
	}

	@Override
	public void plantUpdated(Plant plant) {
		SwingUtilities.invokeLater(() -> {
			for (int i = 0; i < listPlantsModel.size(); i++) {
				if (listPlantsModel.getElementAt(i).getId().equals(plant.getId())) {
					listPlantsModel.setElementAt(plant, i);
					break;
				}
			}
			resetErrorLabel();
		});
	}

	private void resetErrorLabel() {
		lblErrorMessage.setText(" ");
	}
}