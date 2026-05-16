/*
 * JavaFX application entry point that loads the main FXML layout.
 */
package com.electricbill;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

	@Override
	public void start(Stage stage) throws Exception {
		FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/electricbill/Main.fxml"));
		Scene scene = new Scene(loader.load());
		stage.setTitle("Electric Bill Generator");
		stage.setScene(scene);
		stage.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
