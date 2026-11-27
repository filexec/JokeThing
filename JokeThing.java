package filexec.jokething;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONException;
import org.json.JSONObject;


public class JokeThing {


	/**
	 * Makes a call to jokeapi.dev, only asks for two parameters.
	 * @param String category - A specific category that jokeapi.dev offers.
	 * @param String type - Whether the user wants a one or two part.
	 * @return The specific output that is given from a JSONObject. 
	 * @throws IOException, JSONException, InterruptedException 
	 */
	public static void displayJoke(String category, String type) throws IOException, JSONException, InterruptedException {
		String url = String.format("https://v2.jokeapi.dev/joke/%s?safe-mode&type=%s", category, type);
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.build();
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		
		if (response.statusCode() == 200) {
			JSONObject data = new JSONObject(response.body());
			// If we retrieved it successfully, print the category, type, setup, and delivery.
			System.out.println("Category: " + data.getString("category"));
			System.out.println("Type: " + data.getString("type"));
			System.out.println("Setup: " + data.getString("setup"));
			System.out.println("Delivery: " + data.getString("delivery"));
		} else {
			System.out.println("Request status: " + response.statusCode());
		}
	}
	
	/**
	 * Makes a call to jokeapi.dev, only asks for two parameters.
	 * @param String category - A specific category that jokeapi.dev offers.
	 * @param String type - Whether the user wants a one or two part.
	 * @return JSONObject of the response (assuming we get a return status of 200.
	 */
	public static JSONObject writeJoke(String category, String type) throws IOException, JSONException, InterruptedException {
		String url = String.format("https://v2.jokeapi.dev/joke/%s?safe-mode&type=%s", category, type);
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.build();
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		JSONObject data = new JSONObject(response.body());

		return data;
	}
	
	/**
	 * Create a file containing a name provided with supplied data from displayJoke. 
	 * @param String name - The name of the file.
	 * @return File of the specific name (and output from displayJoke). 
	 * @throws InterruptedException 
	 * @throws IOException 
	 * @throws JSONException 
	 */
	public static void createFile(String name, String category, String type) throws JSONException, IOException, InterruptedException {
		// Assume, by default, the file is txt.
		PrintStream out = new PrintStream(new FileOutputStream(name + ".txt", true));
		JSONObject retrieve = writeJoke(category, type);
		// Match type to either single or twopart, adjust output accordingly.
		if (type.toLowerCase().contains("single")) {
			out.println("Category: " + retrieve.getString("category"));
			out.println("Joke: " + retrieve.getString("joke"));
			out.close();
		} else if (type.toLowerCase().contains("twopart")) {
			out.println("Category: " + retrieve.getString("category"));
			out.println("Setup: " + retrieve.getString("setup"));
			out.println("Delivery: " + retrieve.getString("delivery"));
			out.close();
		}
	}
	
	public static void main(String[] args) throws JSONException, IOException, InterruptedException {
		/* 
		 * TODO: Get user input for both the category and type.
		 * TODO: If the user does not give a correct category, default to Programming.
		 * TODO: If the user tries to type an iteration of onepart or twopart, default it to either.
		 * TODO: If time permits, ask the user if they want it in a file, create it: or, ignore them and make it.	
		 */
		//displayJoke("Programming", "twopart");
		createFile("joke", "Programming", "single");
	}

}
