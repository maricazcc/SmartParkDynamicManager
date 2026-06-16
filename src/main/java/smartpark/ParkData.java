
package smartpark;

import java.util.List;

public class ParkData {

    public static List<Attraction> getAttractions() {
        return List.of(
                new Attraction("Rollercoaster Adrenalina", 9, 50, "Sole", "Ragazzi"),
                new Attraction("Lazy River", 2, 15, "Indifferente", "Bambini"),
                new Attraction("Castello Incantato", 3, 10, "Coperto", "Bambini"),
                new Attraction("Casa Fantasma", 6, 25, "Coperto", "Ragazzi"),
                new Attraction("Ruota Panoramica", 4, 20, "Indifferente", "Adulti"),
                new Attraction("Splash Ride", 7, 35, "Sole", "Adulti")
        );
    }
}
