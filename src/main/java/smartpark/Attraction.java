package smartpark;

public class Attraction {

    public String name;
    public int intensity;      // 1-10
    public int waitTime;       // minuti
    public String weather;     // Sole, Coperto, Indifferente
    public String target;      // Bambini, Ragazzi, Adulti

    public Attraction(String name, int intensity, int waitTime, String weather, String target) {
        this.name = name;
        this.intensity = intensity;
        this.waitTime = waitTime;
        this.weather = weather;
        this.target = target;
    }
}