package com.example;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.genai.types.GenerateContentConfig;
import java.util.*;

public class App {

    // Configuració
    private static final String MODEL = "gemini-2.5-flash";
    private static final String SYSTEM_ROLE = "Ets una eina que només genera llistes Java vàlides " + "(ex: [1, 2, 3] o [\"text\", \"text\"]). " + "No expliquis res. No afegeixis text extra.";

    private static final Map<String, List<String>> datasets = new HashMap<>();
    private static final Scanner scanner = new Scanner(System.in);
    private static Client client;

    public static void main(String[] args) {

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("Error: GEMINI_API_KEY no definida");
            return;
        }

        client = Client.builder().apiKey(apiKey).build();
        boolean running = true;
        do {
            mostrarMenu();
            String opcio = scanner.nextLine();

            switch (opcio) {
                case "1":
                    generarSet();
                    break;
                case "2":
                    visualitzarSets();
                    break;
                case "3":
                    esborrarSets();
                    break;
                case "4":
                    System.out.println("Tancant el programa. Fins aviat!");
                    return;
                default:
                    System.out.println("Opció no vàlida. Torna-ho a intentar.");
            }
        } while(running);
    }

    // Menu
    private static void mostrarMenu() {
        System.out.println("\n------------------------------");
        System.out.println(" Generador de Sets de Dades");
        System.out.println("------------------------------");
        System.out.println("1. Generar un nou set de dades");
        System.out.println("2. Visualitzar un o tots els sets");
        System.out.println("3. Esborrar un o tots els sets");
        System.out.println("4. Sortir");
        System.out.print("Tria una opció: ");
    }

    // Generar set
    private static void generarSet() {
        System.out.print("Nom del set: ");
        String nom = scanner.nextLine();

        if (datasets.containsKey(nom)) {
            System.out.println("Ja existeix un set amb aquest nom");
            return;
        }

        System.out.println("Tipus de dada:");
        System.out.println("1 - Enters");
        System.out.println("2 - Decimals");
        System.out.println("3 - Text");
        System.out.print("Opció: ");

        int tipus;
        int quantitat;

        try {
            tipus = Integer.parseInt(scanner.nextLine());
            System.out.print("Quants elements vols? ");
            quantitat = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Entrada no vàlida");
            return;
        }

        System.out.println("Descripció de les dades:");
        System.out.print("> ");
        String descripcio = scanner.nextLine();

        String prompt = construirPrompt(tipus, quantitat, descripcio);

        System.out.println("\nGenerant dades...\n");

        try {
            String resposta = cridarGemini(prompt);
            List<String> llista = parseLlista(resposta);

            if (llista == null) {
                System.out.println("Resposta de la IA no vàlida");
                return;
            }

            datasets.put(nom, llista);
            System.out.println("Set \"" + nom + "\" guardat correctament!");

        } catch (Exception e) {
            System.out.println("Error de connexió amb Gemini");
        }
    }

    // El prompt
    private static String construirPrompt(int tipus, int quantitat, String desc) {
        String tipusText;
        switch (tipus) {
            case 1:
                tipusText = "números enters";
                break;
            case 2:
                tipusText = "números decimals";
                break;
            case 3:
                tipusText = "cadenes de text";
                break;
            default:
                tipusText = "dades";
        }
        return "Genera exactament " + quantitat + " " + tipusText + ".\n" + "Descripció: " + desc + ".\n" + "Retorna només una llista Java vàlida, EXACTAMENT amb el format [elem1, elem2, ...], sense explicacions ni text addicional.";
    }

    // Gemini
    private static String cridarGemini(String prompt) {
        List<Content> contents = List.of(Content.builder().role("model").parts(List.of(Part.fromText(SYSTEM_ROLE))).build(), Content.builder().role("user").parts(List.of(Part.fromText(prompt))).build());
        GenerateContentConfig config = GenerateContentConfig.builder().build();
        GenerateContentResponse response = client.models.generateContent(MODEL, contents, config);
        return response.text().trim();
    }


    // Validació sets
    private static List<String> parseLlista(String text) {
        if (!text.startsWith("[") || !text.endsWith("]")) return null;

        text = text.substring(1, text.length() - 1).trim();
        if (text.isEmpty()) return new ArrayList<>();

        String[] parts = text.split(",");
        List<String> resultat = new ArrayList<>();

        for (String p : parts) {
            resultat.add(p.trim());
        }
        return resultat;
    }

    // Visualitzar sets
    private static void visualitzarSets() {
        if (datasets.isEmpty()) {
            System.out.println("No hi ha cap set guardat");
            return;
        }

        System.out.println("1 - Visualitzar un set");
        System.out.println("2 - Visualitzar tots");
        System.out.print("Opció: ");
        String opcio = scanner.nextLine();

        if (opcio.equals("1")) {
            datasets.keySet().forEach(k -> System.out.println("- " + k));
            System.out.print("Quin vols? ");
            String nom = scanner.nextLine();

            if (datasets.containsKey(nom)) {
                System.out.println("Set: " + nom);
                System.out.println("Dades: " + datasets.get(nom));
                System.out.println("Nombre d’elements: " + datasets.get(nom).size());
            } else {
                System.out.println("Set no trobat");
            }
        } 
        else if (opcio.equals("2")) {
            datasets.forEach((k, v) -> {
                System.out.println("\nSet: " + k);
                System.out.println("Dades: " + v);
                System.out.println("Nombre d’elements: " + v.size());
            }
            );
        } 
        else {
            System.out.println("Opció no vàlida");
        }
    }

    // Borrar sets
    private static void esborrarSets() {
        if (datasets.isEmpty()) {
            System.out.println("No hi ha cap set guardat");
            return;
        }

        System.out.println("1 - Esborrar un set");
        System.out.println("2 - Esborrar tots");
        System.out.print("Opció: ");
        String opcio = scanner.nextLine();

        if (opcio.equals("1")) {
            datasets.keySet().forEach(k -> System.out.println("- " + k));
            System.out.print("Quin vols esborrar? ");
            String nom = scanner.nextLine();
            datasets.remove(nom);
            System.out.println("Set eliminat");
        } 
        else if (opcio.equals("2")) {
            datasets.clear();
            System.out.println("Tots els sets eliminats");
        } 
        else {
            System.out.println("Opció no vàlida");
        }
    }
}
