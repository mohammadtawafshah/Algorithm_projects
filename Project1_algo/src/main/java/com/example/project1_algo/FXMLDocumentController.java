package com.example.project1_algo;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import javax.swing.JOptionPane;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class FXMLDocumentController {

    @FXML
    private TextField tin, mxx;
    @FXML
    private Button play, cf, input;
    @FXML
    private ListView<String> lsoutput, lsinput;

    private int n;
    private int[] led;
    private FileChooser chooser = new FileChooser();
    boolean is = true;
    int[] sol;
    int[] dp;

    @FXML
    private void open_file(ActionEvent event) throws FileNotFoundException {
        chooser.setTitle("Open File");
        File file = chooser.showOpenDialog(null);
        if (file == null) {
            JOptionPane.showMessageDialog(null, "PLEASE ENTER FILE ");
            return;
        }
        Scanner br = new Scanner(file);
        if (chooser != null) {
            n = br.nextInt();
            led = new int[n];
            List<String> lst = new ArrayList<String>();
            for (int i = 0; i < n; i++) {
                led[i] = br.nextInt();
                lst.add(led[i] + "");
            }
            ObservableList<String> items = FXCollections.observableList(lst);
            lsinput.setItems(items);
            is = false;
        } else {
            System.out.println("error");
        }
        br.close();
    }

    @FXML
    private void handleButtonAction(ActionEvent event) {
        if (is) { // if the input come from the file
            if (tin.getText() == "") {
                JOptionPane.showMessageDialog(null, "PLEASE ENTER NUMBER IN TEXT FILED ");
                return;
            }
            n = Integer.parseInt(tin.getText());
            led = new int[n];
            for (int i = 1; i <= n; i++) {
                led[i - 1] = i;
            }
            shuffleArray(led);
            List<String> lst = new ArrayList<String>();
            for (int i = 0; i < n; i++) {
                lst.add(led[i] + "");
            }
            ObservableList<String> items = FXCollections.observableList(lst);
            lsinput.setItems(items);
        }
        Max_Light m = new Max_Light(n, led);
        mxx.setText(m.get_Max_light() + "");
        sol = new int[n];
        sol = m.get_sol();
        dp = m.Getdp();
        List<String> lst = new ArrayList<String>();
        for (int i = 0; i < sol.length; i++) {
            if (sol[i] != 0) {
                lst.add(sol[i] + "");
            }

        }
        ObservableList<String> items = FXCollections.observableList(lst);
        lsoutput.setItems(items);

    }

    @FXML
    void Show_table(ActionEvent event) {
        try {
            List<Integer> result = new ArrayList<>();
            for (int i = 0; i < sol.length; i++) {
                if (sol[i] != 0) result.add(sol[i]);
            }

            ObservableList<String[]> rows = FXCollections.observableArrayList();
            for (int i = 0; i < n; i++) {
                String r = (i < result.size()) ? result.get(i) + "" : "";
                rows.add(new String[]{String.valueOf(led[i]), String.valueOf(dp[i]), r});
            }

            TableView<String[]> table = new TableView<>(rows);
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            TableColumn<String[], String> col1 = new TableColumn<>("Input");
            col1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[0]));

            TableColumn<String[], String> col2 = new TableColumn<>("DP Table");
            col2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[1]));

            TableColumn<String[], String> col3 = new TableColumn<>("Result LEDs");
            col3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()[2]));

            table.getColumns().addAll(col1, col2, col3);

            Stage stage = new Stage();
            stage.setTitle("DP Table");
            stage.setScene(new Scene(table, 400, 400));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void res(ActionEvent event) {
        try {
            mxx.clear();
            tin.clear();
            lsinput.getItems().clear();
            lsoutput.getItems().clear();
            is = true;
        } catch (Exception e) {
            // TODO: handle exception
        }

    }

    private static void shuffleArray(int[] array) { // shuffle the array randomly
        int index, temp;
        Random random = new Random();
        for (int i = array.length - 1; i >= 0; i--) {
            index = random.nextInt(i + 1);
            temp = array[index];
            array[index] = array[i];
            array[i] = temp;
        }
    }

}
