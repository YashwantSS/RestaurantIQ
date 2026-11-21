package com.restaurantiq.shared;

import com.restaurantiq.catalog.CategoryRepository;
import com.restaurantiq.catalog.MenuCategory;
import com.restaurantiq.catalog.MenuItem;
import com.restaurantiq.catalog.MenuItemRepository;
import com.restaurantiq.identity.AppUser;
import com.restaurantiq.identity.Branch;
import com.restaurantiq.identity.BranchRepository;
import com.restaurantiq.identity.Organization;
import com.restaurantiq.identity.OrganizationRepository;
import com.restaurantiq.identity.Role;
import com.restaurantiq.identity.UserRepository;
import com.restaurantiq.orders.OrderLine;
import com.restaurantiq.orders.OrderRepository;
import com.restaurantiq.orders.RestaurantOrder;
import com.restaurantiq.payments.Payment;
import com.restaurantiq.payments.PaymentMethod;
import com.restaurantiq.payments.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Adds repeatable sample records to one explicitly selected local workspace. */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class SampleDataSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SampleDataSeeder.class);
    private static final String SEED_USER_EMAIL = "demo.seed.cashier@restaurantiq.local";
    private static final BigDecimal TWO = new BigDecimal("2");
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final List<String> CATEGORY_NAMES = List.of(
            "Sample · Starters", "Sample · Mains", "Sample · Drinks", "Sample · Desserts");
    private static final List<ItemSpec> SAMPLE_ITEMS = List.of(
            new ItemSpec(0, "Crispy Corn Bites", "Golden corn with herbs", "5.50"),
            new ItemSpec(0, "Garden Soup", "Seasonal vegetables", "4.75"),
            new ItemSpec(0, "Paneer Tikka", "Char-grilled paneer and peppers", "7.25"),
            new ItemSpec(0, "Garlic Bread", "Toasted bread with garlic butter", "3.50"),
            new ItemSpec(1, "Classic Burger", "House burger with lettuce and tomato", "12.50"),
            new ItemSpec(1, "Grilled Chicken Bowl", "Rice, greens and grilled chicken", "13.75"),
            new ItemSpec(1, "Margherita Pizza", "Tomato, mozzarella and basil", "11.00"),
            new ItemSpec(1, "Roasted Veggie Pasta", "Penne with seasonal vegetables", "10.50"),
            new ItemSpec(1, "Paneer Rice Plate", "Spiced paneer served with rice", "12.00"),
            new ItemSpec(1, "Crispy Fish Tacos", "Two tacos with lime slaw", "14.25"),
            new ItemSpec(2, "Fresh Lime Soda", "Sparkling lime, sweet or salted", "3.00"),
            new ItemSpec(2, "Iced Coffee", "Chilled coffee with milk", "4.25"),
            new ItemSpec(2, "Mango Lassi", "Yogurt blended with mango", "4.00"),
            new ItemSpec(2, "Masala Chai", "Tea brewed with warming spices", "2.75"),
            new ItemSpec(3, "Chocolate Brownie", "Warm brownie with cocoa", "5.25"),
            new ItemSpec(3, "Vanilla Cheesecake", "Creamy cheesecake slice", "6.00"),
            new ItemSpec(3, "Mango Kulfi", "Traditional frozen mango dessert", "4.50"),
            new ItemSpec(3, "Fruit and Cream", "Fresh fruit with lightly whipped cream", "5.00")
    );

    private final OrganizationRepository organizations;
    private final BranchRepository branches;
    private final UserRepository users;
    private final CategoryRepository categories;
    private final MenuItemRepository menuItems;
    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final PasswordEncoder passwordEncoder;
    private final String organizationId;
    private final String branchId;
    private final int orderCount;

    public SampleDataSeeder(
            OrganizationRepository organizations,
            BranchRepository branches,
            UserRepository users,
            CategoryRepository categories,
            MenuItemRepository menuItems,
            OrderRepository orders,
            PaymentRepository payments,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo-organization-id:}") String organizationId,
            @Value("${app.demo-branch-id:}") String branchId,
            @Value("${app.demo-order-count:30}") int orderCount) {
        this.organizations = organizations;
        this.branches = branches;
        this.users = users;
        this.categories = categories;
        this.menuItems = menuItems;
        this.orders = orders;
        this.payments = payments;
        this.passwordEncoder = passwordEncoder;
        this.organizationId = organizationId;
        this.branchId = branchId;
        this.orderCount = orderCount;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (organizationId.isBlank() || branchId.isBlank()) {
            log.info("Bulk sample data is off. Set DEMO_ORGANIZATION_ID and DEMO_BRANCH_ID to seed an existing workspace.");
            return;
        }
        if (orderCount < 1 || orderCount > 500) {
            throw new IllegalArgumentException("DEMO_ORDER_COUNT must be between 1 and 500");
        }

        UUID orgId = UUID.fromString(organizationId);
        UUID selectedBranchId = UUID.fromString(branchId);
        Organization organization = organizations.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("DEMO_ORGANIZATION_ID was not found"));
        Branch branch = branches.findByIdAndOrganization_Id(selectedBranchId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("DEMO_BRANCH_ID does not belong to DEMO_ORGANIZATION_ID"));

        Map<String, MenuCategory> categoryByName = seedCategories(branch, orgId);
        List<MenuItem> sampleItems = seedItems(branch, orgId, categoryByName);
        AppUser seedUser = findOrCreateSeedUser(organization, branch);
        int generatedOrders = seedOrders(organization, branch, seedUser, sampleItems);

        log.info("Local sample data ready for branch '{}': {} sample menu items, {} sample orders total ({} new this run).",
                branch.getName(), sampleItems.size(), orderCount, generatedOrders);
    }

    private Map<String, MenuCategory> seedCategories(Branch branch, UUID orgId) {
        Map<String, MenuCategory> byName = new LinkedHashMap<>();
        categories.findByBranch_IdAndBranch_Organization_IdOrderBySortOrder(branch.getId(), orgId)
                .forEach(category -> byName.put(category.getName(), category));

        int sortOrder = 100;
        for (String name : CATEGORY_NAMES) {
            if (!byName.containsKey(name)) {
                MenuCategory category = categories.save(new MenuCategory(branch, name, sortOrder));
                byName.put(name, category);
            }
            sortOrder += 1;
        }
        return byName;
    }

    private List<MenuItem> seedItems(Branch branch, UUID orgId, Map<String, MenuCategory> categoryByName) {
        List<MenuItem> existing = menuItems.findByCategory_Branch_IdAndCategory_Branch_Organization_Id(branch.getId(), orgId);
        Map<String, MenuItem> byCategoryAndName = new LinkedHashMap<>();
        existing.forEach(item -> byCategoryAndName.put(key(item.getCategory().getId(), item.getName()), item));

        List<MenuItem> result = new ArrayList<>();
        for (ItemSpec spec : SAMPLE_ITEMS) {
            MenuCategory category = categoryByName.get(CATEGORY_NAMES.get(spec.categoryIndex()));
            String itemKey = key(category.getId(), spec.name());
            MenuItem item = byCategoryAndName.get(itemKey);
            if (item == null) {
                item = menuItems.save(new MenuItem(category, spec.name(), spec.description(), new BigDecimal(spec.price())));
                byCategoryAndName.put(itemKey, item);
            }
            result.add(item);
        }
        return result;
    }

    private AppUser findOrCreateSeedUser(Organization organization, Branch branch) {
        AppUser user = users.findByOrganization_IdAndEmail(organization.getId(), SEED_USER_EMAIL).orElse(null);
        if (user != null) {
            if (!user.getBranch().getId().equals(branch.getId())) {
                throw new IllegalStateException("The local sample-data user exists on a different branch; choose that branch or change the seed-user email.");
            }
            return user;
        }
        String unreachablePassword = UUID.randomUUID() + UUID.randomUUID().toString();
        return users.save(new AppUser(organization, branch, "Local Sample Data", SEED_USER_EMAIL,
                passwordEncoder.encode(unreachablePassword), Role.CASHIER));
    }

    private int seedOrders(Organization organization, Branch branch, AppUser seedUser, List<MenuItem> sampleItems) {
        List<RestaurantOrder> existing = orders.findByOrganization_IdAndBranch_IdAndCreatedBy_IdOrderByCreatedAtDesc(
                organization.getId(), branch.getId(), seedUser.getId());
        int created = 0;
        for (int index = existing.size(); index < orderCount; index++) {
            createSampleOrder(organization, branch, seedUser, sampleItems, index);
            created += 1;
        }
        return created;
    }

    private void createSampleOrder(Organization organization, Branch branch, AppUser seedUser,
                                   List<MenuItem> sampleItems, int index) {
        Random random = new Random(72_019L + index);
        Instant createdAt = Instant.now()
                .minus(random.nextInt(30), ChronoUnit.DAYS)
                .minus(random.nextInt(14), ChronoUnit.HOURS);
        int lineCount = 1 + random.nextInt(4);
        List<OrderLine> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int line = 0; line < lineCount; line++) {
            MenuItem item = sampleItems.get(random.nextInt(sampleItems.size()));
            int quantity = 1 + random.nextInt(3);
            OrderLine orderLine = new OrderLine(item, quantity, item.getPrice());
            lines.add(orderLine);
            subtotal = subtotal.add(orderLine.getLineTotal());
        }

        BigDecimal taxRate = index % 3 == 0 ? new BigDecimal("5.00") : BigDecimal.ZERO;
        BigDecimal tax = subtotal.multiply(taxRate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax);
        RestaurantOrder order = new RestaurantOrder(organization, branch, seedUser, branch.getCurrency(),
                subtotal, tax, total, createdAt);
        lines.forEach(order::addLine);
        orders.save(order);

        if (index % 5 == 0) {
            return; // Leave some unpaid orders for the open-order view.
        }
        if (index % 5 == 1) {
            BigDecimal partial = total.divide(TWO, 2, RoundingMode.DOWN);
            savePayment(organization, branch, order, partial, index, 0, createdAt);
            return; // Leave some partially paid orders open.
        }
        if (index % 4 == 0) {
            BigDecimal firstPart = total.divide(TWO, 2, RoundingMode.DOWN);
            savePayment(organization, branch, order, firstPart, index, 0, createdAt);
            savePayment(organization, branch, order, total.subtract(firstPart), index, 1, createdAt);
        } else {
            savePayment(organization, branch, order, total, index, 0, createdAt);
        }
        order.markPaid();
    }

    private void savePayment(Organization organization, Branch branch, RestaurantOrder order,
                             BigDecimal amount, int orderIndex, int paymentIndex, Instant paidAt) {
        PaymentMethod method = PaymentMethod.values()[(orderIndex + paymentIndex) % PaymentMethod.values().length];
        String reference = "LOCAL-SEED-" + (orderIndex + 1) + "-" + (paymentIndex + 1);
        payments.save(new Payment(organization, branch, order, amount, method, reference, paidAt));
    }

    private String key(UUID categoryId, String itemName) {
        return categoryId + ":" + itemName;
    }

    private record ItemSpec(int categoryIndex, String name, String description, String price) { }
}
