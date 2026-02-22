import java.io.*;
import java.util.*;

public class Main {


    static class ConfigurationManager {
        private static volatile ConfigurationManager instance;
        private Map<String, String> settings = new HashMap<>();

        private ConfigurationManager() {}

        public static ConfigurationManager getInstance() {
            if (instance == null) {
                synchronized (ConfigurationManager.class) {
                    if (instance == null) {
                        instance = new ConfigurationManager();
                    }
                }
            }
            return instance;
        }

        public void set(String key, String value) {
            settings.put(key, value);
        }

        public String get(String key) {
            if (!settings.containsKey(key))
                throw new RuntimeException("Setting not found: " + key);
            return settings.get(key);
        }

        public void saveToFile(String file) throws IOException {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                for (var e : settings.entrySet()) {
                    writer.write(e.getKey() + "=" + e.getValue());
                    writer.newLine();
                }
            }
        }

        public void loadFromFile(String file) throws IOException {
            settings.clear();
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("=");
                    settings.put(parts[0], parts[1]);
                }
            }
        }
    }


    static class Report {
        private String header;
        private String content;
        private String footer;

        public void setHeader(String header) { this.header = header; }
        public void setContent(String content) { this.content = content; }
        public void setFooter(String footer) { this.footer = footer; }

        public void show() {
            System.out.println(header);
            System.out.println(content);
            System.out.println(footer);
            System.out.println("----------------------");
        }
    }

    interface IReportBuilder {
        void setHeader(String header);
        void setContent(String content);
        void setFooter(String footer);
        Report getReport();
    }

    static class TextReportBuilder implements IReportBuilder {
        private Report report = new Report();

        public void setHeader(String header) { report.setHeader("TEXT HEADER: " + header); }
        public void setContent(String content) { report.setContent("TEXT CONTENT: " + content); }
        public void setFooter(String footer) { report.setFooter("TEXT FOOTER: " + footer); }

        public Report getReport() { return report; }
    }

    static class HtmlReportBuilder implements IReportBuilder {
        private Report report = new Report();

        public void setHeader(String header) { report.setHeader("<h1>" + header + "</h1>"); }
        public void setContent(String content) { report.setContent("<p>" + content + "</p>"); }
        public void setFooter(String footer) { report.setFooter("<footer>" + footer + "</footer>"); }

        public Report getReport() { return report; }
    }

    static class ReportDirector {
        public void construct(IReportBuilder builder) {
            builder.setHeader("Report Title");
            builder.setContent("Report Content");
            builder.setFooter("Report Footer");
        }
    }


    static class Product implements Cloneable {
        String name;
        double price;
        int quantity;

        public Product(String name, double price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public Product clone() {
            return new Product(name, price, quantity);
        }
    }

    static class Discount implements Cloneable {
        String type;
        double value;

        public Discount(String type, double value) {
            this.type = type;
            this.value = value;
        }

        public Discount clone() {
            return new Discount(type, value);
        }
    }

    static class Order implements Cloneable {
        List<Product> products = new ArrayList<>();
        double deliveryCost;
        Discount discount;
        String paymentMethod;

        public Order clone() {
            Order cloned = new Order();

            for (Product p : products) {
                cloned.products.add(p.clone());
            }

            cloned.deliveryCost = deliveryCost;
            cloned.discount = discount.clone();
            cloned.paymentMethod = paymentMethod;

            return cloned;
        }

        public void show() {
            System.out.println("Order:");
            for (Product p : products) {
                System.out.println(p.name + " x" + p.quantity + " $" + p.price);
            }
            System.out.println("Delivery: " + deliveryCost);
            System.out.println("Discount: " + discount.type + " " + discount.value);
            System.out.println("Payment: " + paymentMethod);
            System.out.println("======================");
        }
    }


    public static void main(String[] args) throws Exception {


        System.out.println("SINGLETON TEST");
        ConfigurationManager config1 = ConfigurationManager.getInstance();
        ConfigurationManager config2 = ConfigurationManager.getInstance();

        config1.set("theme", "dark");
        System.out.println("Config2 theme: " + config2.get("theme"));


        System.out.println("\nBUILDER TEST");
        ReportDirector director = new ReportDirector();

        IReportBuilder textBuilder = new TextReportBuilder();
        director.construct(textBuilder);
        Report textReport = textBuilder.getReport();
        textReport.show();

        IReportBuilder htmlBuilder = new HtmlReportBuilder();
        director.construct(htmlBuilder);
        Report htmlReport = htmlBuilder.getReport();
        htmlReport.show();


        System.out.println("PROTOTYPE TEST");
        Order order1 = new Order();
        order1.products.add(new Product("Laptop", 1000, 1));
        order1.deliveryCost = 50;
        order1.discount = new Discount("New Year", 10);
        order1.paymentMethod = "VISA";

        Order order2 = order1.clone();
        order2.products.get(0).name = "Gaming Laptop";

        order1.show();
        order2.show();
    }
}
