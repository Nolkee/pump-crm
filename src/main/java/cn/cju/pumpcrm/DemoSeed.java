package cn.cju.pumpcrm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

@Component
@org.springframework.core.annotation.Order(10)
class DemoSeed implements ApplicationRunner {
    private final ObjectMapper json;
    private final RegionRepository regions;
    private final EmployeeRepository employees;
    private final CustomerRepository customers;
    private final ContactRepository contacts;
    private final ProductRepository products;
    private final PriceRepository prices;
    private final ReferenceRepository references;
    private final ItineraryRepository itineraries;
    private final WeeklyRepository reports;
    private final boolean sampleData;

    DemoSeed(ObjectMapper json, RegionRepository regions, EmployeeRepository employees, CustomerRepository customers,
             ContactRepository contacts, ProductRepository products, PriceRepository prices, ReferenceRepository references,
             ItineraryRepository itineraries, WeeklyRepository reports, @Value("${app.seed}") boolean sampleData) {
        this.json = json;
        this.regions = regions;
        this.employees = employees;
        this.customers = customers;
        this.contacts = contacts;
        this.products = products;
        this.prices = prices;
        this.references = references;
        this.itineraries = itineraries;
        this.reports = reports;
        this.sampleData = sampleData;
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(ApplicationArguments args) throws IOException {
        if (employees.findByCode("M001").isPresent()) {
            return;
        }

        Map<String, List<JsonNode>> fixture;
        try (var stream = new ClassPathResource("demo-data.json").getInputStream()) {
            fixture = json.readValue(stream, new TypeReference<>() {});
        }
        var territories = regions.saveAll(read(fixture, "regions", Region.class));
        var people = read(fixture, "employees", Employee.class);
        people.forEach(e -> e.regionId = territories.get(e.regionId.intValue()).id);
        employees.saveAll(people);
        if (!sampleData) {
            return;
        }

        var accounts = read(fixture, "customers", Customer.class);
        accounts.forEach(c -> c.regionId = territories.get(c.regionId.intValue()).id);
        customers.saveAll(accounts);

        var contactsToSave = read(fixture, "contacts", Contact.class);
        contactsToSave.forEach(c -> c.customerId = accounts.get(c.customerId.intValue()).id);
        contacts.saveAll(contactsToSave);

        var catalog = products.saveAll(read(fixture, "products", Product.class));
        var priceBook = read(fixture, "prices", PriceEntry.class);
        priceBook.forEach(p -> p.productId = catalog.get(p.productId.intValue()).id);
        prices.saveAll(priceBook);

        var related = read(fixture, "references", CustomerReference.class);
        related.forEach(r -> r.customerId = accounts.get(r.customerId.intValue()).id);
        references.saveAll(related);

        LocalDate monday = LocalDate.now(ZoneId.of("Asia/Shanghai"))
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var schedule = read(fixture, "itineraries", Itinerary.class);
        schedule.forEach(i -> {
            i.employeeId = people.get(i.employeeId.intValue()).id;
            i.workDate = monday.plusDays(i.workDate.getDayOfMonth() - 1L);
        });
        itineraries.saveAll(schedule);

        var previous = read(fixture, "reports", WeeklyReport.class);
        previous.forEach(r -> {
            r.employeeId = people.get(r.employeeId.intValue()).id;
            r.weekStart = monday.minusWeeks(1);
        });
        reports.saveAll(previous);
    }

    private <T> List<T> read(Map<String, List<JsonNode>> fixture, String key, Class<T> type) {
        return fixture.get(key).stream().map(node -> json.convertValue(node, type)).toList();
    }
}
