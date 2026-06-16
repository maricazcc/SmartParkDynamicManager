package smartpark;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.Scanner;

public class SmartPark {

    public static void main(String[] args){

        Scanner sc = new Scanner(System.in);
        NovaTextClient ai = new NovaTextClient();

        System.out.println("Descrivi la tua situazione:");
        String input = sc.nextLine();

        JsonNode analysis = ai.analyze(input);

        System.out.println("\nANALISI:");
        System.out.println(analysis.toPrettyString());

        List<Attraction> attractions = ParkData.getAttractions();

        List<Attraction> result =
                RecommendationEngine.recommend(analysis, attractions, ai);

        System.out.println("\n--- CONSIGLI ---");

        result.forEach(a -> System.out.println("- "+a.name));

        ai.close();
        sc.close();
    }
}