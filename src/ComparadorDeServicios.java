import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Scanner;

public class ComparadorDeServicios {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);


        System.out.print("Introduce la primera URL (ej. https://www.google.com): ");
        String url1 = sc.nextLine().trim();

        String url2;
        do {
            System.out.print("Introduce la segunda URL (distinta a la primera): ");
            url2 = sc.nextLine().trim();
            if (url1.equalsIgnoreCase(url2)) {
                System.out.println("Error: las URLs deben ser distintas. Inténtalo de nuevo.");
            }
        } while (url1.equalsIgnoreCase(url2));
        sc.close();

        HttpClient cliente = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();


        long[] res1 = probarWeb(cliente, url1);
        long[] res2 = probarWeb(cliente, url2);

        System.out.println("\n--- RESULTADOS ---");


        if (res1 == null && res2 == null) {
            System.out.println("Ninguna de las dos webs respondió. No se puede comparar.");
        } else if (res1 == null) {
            System.out.println("No se tendrá en cuenta " + url1 + " porque no respondió.");
            System.out.println("La web más rápida ha sido: " + url2 + " con una media de " + res2[0] + " ms");
            System.out.println("La web con más contenido ha sido: " + url2 + " con " + res2[1] + " caracteres");
        } else if (res2 == null) {
            System.out.println("No se tendrá en cuenta " + url2 + " porque no respondió.");
            System.out.println("La web más rápida ha sido: " + url1 + " con una media de " + res1[0] + " ms");
            System.out.println("La web con más contenido ha sido: " + url1 + " con " + res1[1] + " caracteres");
        } else {

            if (res1[0] <= res2[0]) {
                System.out.println("La web más rápida ha sido: " + url1 + " con una media de " + res1[0] + " ms");
            } else {
                System.out.println("La web más rápida ha sido: " + url2 + " con una media de " + res2[0] + " ms");
            }

            if (res1[1] >= res2[1]) {
                System.out.println("La web con más contenido ha sido: " + url1 + " con " + res1[1] + " caracteres");
            } else {
                System.out.println("La web con más contenido ha sido: " + url2 + " con " + res2[1] + " caracteres");
            }
        }
    }


    public static long[] probarWeb(HttpClient cliente, String url) {
        int numPeticiones = 3;
        long sumaTiemposMs = 0;
        long tamano = 0;

        try {
            HttpRequest peticion = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            for (int i = 1; i <= numPeticiones; i++) {
                long inicio = System.nanoTime();
                HttpResponse<String> r = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
                long fin = System.nanoTime();

                long ms = (fin - inicio) / 1_000_000;
                tamano = r.body().length();
                sumaTiemposMs += ms;

                System.out.println(url + " [Petición " + i + "/" + numPeticiones + "] -> "
                        + r.statusCode() + " en " + ms + " ms, " + tamano + " caracteres");
            }

            long tiempoMedioMs = sumaTiemposMs / numPeticiones;
            return new long[]{tiempoMedioMs, tamano};

        } catch (IllegalArgumentException e) {
            System.out.println("URL no válida (" + url + "): incluye http:// o https://");
            return null;
        } catch (IOException | InterruptedException e) {
            System.out.println("La web " + url + " no respondió.");
            return null;
        }
        }
}
