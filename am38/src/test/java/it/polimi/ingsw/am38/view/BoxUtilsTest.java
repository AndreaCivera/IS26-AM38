package it.polimi.ingsw.am38.view;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BoxUtilsTest {

    /*
    @Test
    void getStringBox() {

        Map<String, String> dati1 = new LinkedHashMap<>();
        dati1.put("ID", "SHAMAN_E1_STAR_1");
        dati1.put("Era", "1");
        dati1.put("FoodPoints", "-2");
        dati1.put("PrestigePoints", "1");

        System.out.println(BoxUtils.getStringBox(dati1, "red"));


        Map<String, String> dati2 = new LinkedHashMap<>();
        dati2.put("ID", "BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3");
        dati2.put("Era", "2");
        dati2.put("FoodPoints", "-2");
        dati2.put("PrestigePoints", "3");
        System.out.println(BoxUtils.getStringBox(dati2, "red"));
    }
    */

    @Test
    void stampaOrizzontali(){
        // Definiamo i dati delle persone
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"Type: Builder", "Era: 2", "FP: -2", "PP: 3"});
        data.add(new String[]{"Type: Shaman", "Era: 2", "ReligionStar: 1"});
        data.add(new String[]{"Type: ShamanicRitual", "Era: 2", "PPB:10", "PPM: -5"});
        data.add(new String[]{"Type: BuildingDoubleBuilderPoints", "Era: 2","PP: 4","FP: 6"});
        data.add(new String[]{"Type: Hunter", "Era: 1", "ImmediateFood: false"});
        data.add(new String[]{"Type: Artist", "Era: 2"});
        data.add(new String[]{"Type: Picker", "Era: 2"});


        BoxUtils.printHorizontalBoxes(data);
    }

}