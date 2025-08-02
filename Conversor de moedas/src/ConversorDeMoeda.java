import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

import org.json.JSONObject; // Requer biblioteca org.json (ver instruções abaixo)

public class ConversorDeMoeda {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Double> taxas = obterTaxas();

        if (taxas == null) {
            System.out.println("Erro ao obter as taxas de câmbio. Encerrando...");
            return;
        }

        int opcao;
        System.out.println("Seja bem-vindo ao conversor de moeda!");

        do {
            System.out.println("\nEscolha uma opção:");
            System.out.println("1) Dólar =>> Peso argentino");
            System.out.println("2) Peso argentino =>> Dólar");
            System.out.println("3) Dólar =>> Real brasileiro");
            System.out.println("4) Real brasileiro =>> Dólar");
            System.out.println("5) Dólar =>> Peso colombiano");
            System.out.println("6) Peso colombiano =>> Dólar");
            System.out.println("7) Dólar =>> Euro");
            System.out.println("8) Euro =>> Dólar");
            System.out.println("9) Sair");

            System.out.print("Opção: ");
            opcao = scanner.nextInt();

            if (opcao >= 1 && opcao <= 8) {
                System.out.print("Digite o valor a converter: ");
                double valor = scanner.nextDouble();

                switch (opcao) {
                    case 1: converter("USD", "ARS", valor, taxas); break;
                    case 2: converter("ARS", "USD", valor, taxas); break;
                    case 3: converter("USD", "BRL", valor, taxas); break;
                    case 4: converter("BRL", "USD", valor, taxas); break;
                    case 5: converter("USD", "COP", valor, taxas); break;
                    case 6: converter("COP", "USD", valor, taxas); break;
                    case 7: converter("USD", "EUR", valor, taxas); break;
                    case 8: converter("EUR", "USD", valor, taxas); break;
                }

            } else if (opcao == 9) {
                System.out.println("Encerrando o programa...");
            } else {
                System.out.println("Opção inválida.");
            }

        } while (opcao != 9);

        scanner.close();
    }

    // Faz a requisição à API e retorna um mapa com as taxas de câmbio
    public static Map<String, Double> obterTaxas() {
        String url = "https://v6.exchangerate-api.com/v6/21d448d1d31dc0d5501b14cb/latest/USD";
        Map<String, Double> taxas = new HashMap<>();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject json = new JSONObject(response.body());

            if (!json.getString("result").equals("success")) {
                return null;
            }

            JSONObject rates = json.getJSONObject("conversion_rates");
            for (String key : rates.keySet()) {
                taxas.put(key, rates.getDouble(key));
            }

        } catch (Exception e) {
            System.out.println("Erro ao acessar a API: " + e.getMessage());
            return null;
        }

        return taxas;
    }

    // Faz a conversão com base nas taxas armazenadas
    public static void converter(String de, String para, double valor, Map<String, Double> taxas) {
        if (!taxas.containsKey(de) || !taxas.containsKey(para)) {
            System.out.println("Moeda não suportada.");
            return;
        }

        double usdBase = valor / taxas.get(de); // converte para USD
        double resultado = usdBase * taxas.get(para); // de USD para destino

        System.out.printf("Resultado: %.2f %s%n", resultado, para);
    }
}
