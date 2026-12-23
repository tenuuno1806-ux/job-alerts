import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.util.*;
import com.google.gson.Gson;

public class App {
    public static void main(String[] args) throws Exception {
        String[] companies = {"drweng", "fiveringsllc", "pdtpartners", "janestreet"};
        HttpClient client = HttpClient.newHttpClient();

        Path file = Path.of("seen.txt");
        Set<String> seen = new HashSet<>();
        if (Files.exists(file)) {
            seen.addAll(Files.readAllLines(file));
        }
        int newCount = 0;
        for (String company : companies) {
            String url = "https://boards-api.greenhouse.io/v1/boards/" + company + "/jobs";
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).build();
            HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.out.println(company + " didn't work: " + response.statusCode());
                continue;
            }

            JobList list = new Gson().fromJson(response.body(), JobList.class);
            System.out.println(company + ": " + list.jobs.size() + " jobs");

            for (Job job : list.jobs) {
                if (job.isInternship() && !seen.contains(job.id)) {                    
                    System.out.println(job.title);
                    System.out.println(job.location.name);
                    System.out.println(job.absolute_url);
                    System.out.println();
                    seen.add(job.id);
                    newCount++;
                }
            }
        }
        Files.write(file, seen);
        if (newCount > 0) {
            String message = newCount + " new internships";
            new ProcessBuilder("osascript", "-e",
             "display notification \"" + message + "\" with title \"Job Alerts\"").start().waitFor();
        }
    }
}