package smartpark;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.*;
import java.util.stream.Collectors;

public class RecommendationEngine {

    public static List<Attraction> recommend(JsonNode analysis,
                                             List<Attraction> attractions,
                                             NovaTextClient ai){

        JsonNode results = ai.evaluate(analysis,attractions);
        Map<String,Double> scores = new HashMap<>();

        System.out.println("\n--- DETTAGLIO PUNTEGGI ---");

        for(JsonNode n:results){

            String name=n.get("name").asText();
            double sim=n.get("similarity").asDouble();
            double weight=n.get("weight").asDouble();

            Attraction a=find(attractions,name);

            double wait = computeWait(a,analysis);

            double finalScore =
                    (sim*0.4)+(wait*0.3)+(weight*0.3);

            scores.put(name,finalScore);

            System.out.println("\n"+name);
            System.out.println(" similarity:"+sim);
            System.out.println(" wait:"+wait);
            System.out.println(" weight:"+weight);
            System.out.println(" FINAL:"+finalScore);
        }

        return attractions.stream()
                .sorted((a,b)->Double.compare(
                        scores.getOrDefault(b.name,0.0),
                        scores.getOrDefault(a.name,0.0)))
                .limit(3)
                .collect(Collectors.toList());
    }

    private static double computeWait(Attraction a,JsonNode j){

        int max=j.get("max_wait_threshold").asInt();

        if(a.waitTime<=max)return 1.0;

        return Math.max(0,1-((a.waitTime-max)/60.0));
    }

    private static Attraction find(List<Attraction> list,String name){
        return list.stream()
                .filter(a->a.name.equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }
}