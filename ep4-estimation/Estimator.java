/**
 * Episode 4 - Back-of-the-envelope estimation worksheet.
 * Every line prints two answers: the 10-second "mental" answer (rounded powers of ten)
 * and the exact one, so you can see that rounding barely changes the design decision.
 * All inputs are ASSUMPTIONS - say them out loud in an interview.
 */
public class Estimator {

    static final double DAY = 86_400, DAY_MENTAL = 100_000;          // ~10^5 s
    static final double MONTH = 30 * DAY, MONTH_MENTAL = 2_500_000;   // ~2.5 x 10^6 s

    static String human(double n) {
        String[] u = {"", " thousand", " million", " billion", " trillion"};
        int i = 0; while (Math.abs(n) >= 1000 && i < u.length - 1) { n /= 1000; i++; }
        return (n >= 100 ? String.format("%.0f", n) : String.format("%.1f", n)) + u[i];
    }
    static String bytes(double b) {
        String[] u = {"B", "KB", "MB", "GB", "TB", "PB"};
        int i = 0; while (b >= 1000 && i < u.length - 1) { b /= 1000; i++; }
        return (b >= 100 ? String.format("%.0f", b) : String.format("%.1f", b)) + " " + u[i];
    }
    static void line(String what, String mental, String exact) {
        System.out.printf("  %-34s mental: %-16s exact: %s%n", what, mental, exact);
    }

    public static void main(String[] args) {
        System.out.println("\n=== 1. ShopEasy flash sale (from Episode 3) ===");
        System.out.println("  Assume: 10M users, 5 requests each, first 5 minutes, peak x3,");
        System.out.println("          1 of 5 requests is Buy, page 500 KB, 1 KB per order, 2,000 req/s per server\n");
        double req = 10e6 * 5, window = 300;
        double avg = req / window;
        line("Total requests", "5 x 10^7", human(req));
        line("Average req/s", "~1.7 lakh", human(avg) + "/s");
        line("Peak req/s (x3)", "~5 lakh", human(avg * 3) + "/s");
        double buyPeak = (10e6 / window) * 3;
        line("Buy clicks at peak", "~1 lakh/s", human(buyPeak) + "/s");
        line("Sale servers for Buy path", "10^5/2x10^3 = 50", (int) Math.ceil(buyPeak / 2000) + " servers");
        double pageBytes = 40e6 * 500e3;
        line("Page traffic, no CDN", "20 TB", bytes(pageBytes));
        line("  ...as bandwidth", "~500 Gbit/s", String.format("%.0f Gbit/s", pageBytes * 8 / window / 1e9));
        line("Orders stored (x3 replicas)", "30 MB", bytes(10_000 * 1e3 * 3));
        line("Access logs (500 B/request)", "25 GB", bytes(req * 500));

        System.out.println("\n=== 2. URL shortener (preview of Episode 15) ===");
        System.out.println("  Assume: 100M new links/month, 100 reads per write, 500 B per link,");
        System.out.println("          keep 5 years, 3 replicas, peak x2, cache 20% of a day's reads\n");
        double writes = 100e6 / MONTH, writesM = 100e6 / MONTH_MENTAL;
        line("New links per second", String.format("~%.0f/s", writesM), String.format("%.1f/s", writes));
        line("Redirects per second", String.format("~%s/s", human(writesM * 100)), human(writes * 100) + "/s");
        line("Peak redirects (x2)", String.format("~%s/s", human(writesM * 200)), human(writes * 200) + "/s");
        line("App servers (2,000 req/s each)", "4 (+1 spare)", (int) Math.ceil(writes * 200 / 2000) + " (+1 spare)");
        double links = 100e6 * 12 * 5;
        line("Links in 5 years", "6 billion", human(links));
        line("Storage", "3 TB", bytes(links * 500));
        line("Storage with 3 replicas", "9 TB", bytes(links * 500 * 3));
        double dayReadsM = writesM * 100 * DAY_MENTAL, dayReads = writes * 100 * DAY;
        line("Redirects per day", human(dayReadsM), human(dayReads));
        line("Cache (20% x 500 B)", bytes(dayReadsM * 0.2 * 500), bytes(dayReads * 0.2 * 500));
        System.out.println();
    }
}
