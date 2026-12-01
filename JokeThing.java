package filexec.jokething;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Scanner;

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
	 * Checks if a category is valid, meant to be used in the main() function. 
	 * Otherwise, choose Programming.
	 * @param String category
	 * @return String 
	 */
	public static String matchCategory(String category) {
		ArrayList<String> categories = new ArrayList<>() {
			{
				add("Programming");
				add("Misc");
				add("Dark");
				add("Pun");
				add("Spooky");
				add("Christmas");
				
			}
		};
		if (categories.contains(category)) {
			return category;
		} else {
			return "Programming";
		}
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
		
		Scanner in = new Scanner(System.in);
		System.out.println("Please give the file a name:");
		String fn = in.nextLine();
		System.out.println("Please select from the following categories:");
		System.out.println("Programming, Misc, Dark, Pun, Spooky, Christmas");
		String category = matchCategory(in.nextLine());
		System.out.println(category);
		System.out.println("Please select either a single or twopart joke.");
		String type = in.nextLine();
		createFile(fn, category, type);
		
		Scanner out = new Scanner(new File(fn + ".txt"));
		System.out.println();
		System.out.println("Here's what was written:");
		System.out.println(fn + ".txt");
		while (out.hasNextLine()) {
			System.out.println(out.nextLine());
		}

		out.close();
		in.close();
		
	}

}