package smartpark;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

import java.util.List;

public class NovaTextClient {

    private final BedrockRuntimeClient client = BedrockClientFactory.create();
    private final ObjectMapper mapper = new ObjectMapper();

    //ANALISI UTENTE
    public JsonNode analyze(String input) {

        String prompt = """
Analizza la richiesta e restituisci SOLO JSON:

{
 "mood":"evitare_stress | divertimento | adrenalina",
 "priority":"famiglia | efficienza | esperienza",
 "weather_sensitivity":"low | medium | high",
 "max_wait_threshold": number
}
Input:
""" + input;

        String res = invoke(prompt);

        if (res == null || res.isBlank()) return fallback();

        try {
            res = clean(res);
            JsonNode j = mapper.readTree(res);

            String mood = normalizeMood(input); // ✅ FIX IMPORTANTE
            String priority = normalizePriority(get(j,"priority","esperienza"));
            String weather = get(j,"weather_sensitivity","medium");
            int wait = getInt(j,"max_wait_threshold",40);

            return mapper.readTree("""
            {"mood":"%s","priority":"%s","weather_sensitivity":"%s","max_wait_threshold":%d}
            """.formatted(mood,priority,weather,wait));

        } catch(Exception e){
            return fallback();
        }
    }


    //EVALUATE (AI + FALLBACK)
    public JsonNode evaluate(JsonNode user, List<Attraction> attractions){

        try{
            StringBuilder sb = new StringBuilder("[");

            for(Attraction a:attractions){
                sb.append("""
                {"name":"%s","intensity":%d,"wait":%d,"weather":"%s","target":"%s"},
                """.formatted(a.name,a.intensity,a.waitTime,a.weather,a.target));
            }
            sb.append("]");

            String prompt = """
Valuta ogni attrazione.

Restituisci SOLO JSON:
[
 {"name":"...","similarity":0.0,"weight":0.0}
]

Regole:
- relax → penalizza intensità alta
- attesa lunga → penalizza
- meteo incompatibile → penalizza forte

Utente:
%s
Attrazioni:
%s
""".formatted(user.toPrettyString(),sb);

            return mapper.readTree(clean(invoke(prompt)));

        }catch(Exception e){
            System.out.println("⚠️ fallback evaluation");
            return fallbackEvaluation(user, attractions);
        }
    }


    //FALLBACK
    private JsonNode fallbackEvaluation(JsonNode user,List<Attraction> attractions){

        var arr = mapper.createArrayNode();

        for(Attraction a:attractions){

            double sim=0.5;
            double weight=0.5;

            if(user.get("mood").asText().equals("evitare_stress") && a.intensity>5){
                sim-=0.3; weight-=0.3;
            }

            if(a.waitTime<user.get("max_wait_threshold").asInt()){
                weight+=0.2;
            }

            sim=Math.max(0,Math.min(1,sim));
            weight=Math.max(0,Math.min(1,weight));

            var obj=mapper.createObjectNode();
            obj.put("name",a.name);
            obj.put("similarity",sim);
            obj.put("weight",weight);

            arr.add(obj);
        }

        return arr;
    }


    private String invoke(String prompt){

        String body = """
        {"messages":[{"role":"user","content":[{"text":"%s"}]}]}
        """.formatted(prompt.replace("\"","'").replace("\n"," "));

        try{
            InvokeModelResponse r = client.invokeModel(
                    InvokeModelRequest.builder()
                            .modelId("us.amazon.nova-lite-v1:0")
                            .body(SdkBytes.fromUtf8String(body))
                            .build());

            JsonNode root = mapper.readTree(r.body().asUtf8String());

            return root.get("output").get("message").get("content").get(0).get("text").asText();

        }catch(Exception e){
            return "";
        }
    }

    private String clean(String s){
        return s.replace("```json","").replace("```","").trim();
    }

    private String get(JsonNode j,String f,String d){
        return j.has(f)?j.get(f).asText():d;
    }

    private int getInt(JsonNode j,String f,int d){
        return j.has(f)?j.get(f).asInt():d;
    }

    //FIX DETERMINISTICO
    private String normalizeMood(String input){

        input=input.toLowerCase();

        if(input.contains("rilass")||input.contains("relax")||input.contains("tranquill"))
            return "evitare_stress";

        if(input.contains("adren")||input.contains("estrem"))
            return "adrenalina";

        return "divertimento";
    }

    private String normalizePriority(String p){
        p=p.toLowerCase();
        if(p.contains("fam")) return "famiglia";
        return "esperienza";
    }

    private JsonNode fallback(){
        try{
            return mapper.readTree("""
            {"mood":"evitare_stress","priority":"esperienza","weather_sensitivity":"medium","max_wait_threshold":40}
            """);
        }catch(Exception e){throw new RuntimeException(e);}
    }

    public void close(){client.close();}
}