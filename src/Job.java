import java.util.List;

public class Job {
    public String id;
    public String title;
    public String absolute_url;
    public Location location;
    public List<Metadata> metadata;

    public boolean isInternship() {
        if (title.toLowerCase().contains("intern")) {
            return true;
        }
        if (metadata != null) {
            for (Metadata m : metadata) {
                if ("Employment Type".equals(m.name)
                        && String.valueOf(m.value).toLowerCase().contains("intern")) {
                    return true;
                }
            }
        }
        return false;
    }
}