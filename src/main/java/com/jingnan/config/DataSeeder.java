package com.jingnan.config;

import com.jingnan.common.OrderStatus;
import com.jingnan.dao.CategoryDao;
import com.jingnan.dao.CustomerLogDao;
import com.jingnan.dao.OrderDao;
import com.jingnan.dao.ProductDao;
import com.jingnan.dao.UserDao;
import com.jingnan.domain.Category;
import com.jingnan.domain.CustomerLog;
import com.jingnan.domain.Order;
import com.jingnan.domain.OrderItem;
import com.jingnan.domain.Product;
import com.jingnan.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 初始化演示数据：管理员、测试顾客、分类、商品与历史订单。
 * 仅在对应表为空时执行，重复启动不会产生重复数据。
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final JdbcTemplate jdbc;
    private final UserDao userDao;
    private final CategoryDao categoryDao;
    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final CustomerLogDao customerLogDao;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(JdbcTemplate jdbc, UserDao userDao, CategoryDao categoryDao,
                      ProductDao productDao, OrderDao orderDao, CustomerLogDao customerLogDao,
                      PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.userDao = userDao;
        this.categoryDao = categoryDao;
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.customerLogDao = customerLogDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        if (count("categories") == 0) {
            seedCategories();
        }
        if (count("products") == 0) {
            seedProducts();
        }
        if (count("orders") == 0) {
            seedDemoOrders();
        } else if (count("customer_logs") == 0) {
            seedLogsForExistingOrders();
        }

        log.info("演示数据检查完成：用户 {} 个，商品 {} 件", count("users"), count("products"));
    }

    private long count(String table) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
        return n == null ? 0 : n;
    }

    private void seedUsers() {
        if (userDao.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setNickname("店铺管理员");
            admin.setEmail("admin@jingnan.store");
            admin.setPhone("13800138000");
            admin.setRole("ADMIN");
            userDao.insert(admin);
            log.info("已创建后台管理员账号：admin/admin123");
        }
        if (userDao.findByUsername("demo").isEmpty()) {
            User customer = new User();
            customer.setUsername("demo");
            customer.setPassword(passwordEncoder.encode("123456"));
            customer.setNickname("小满");
            customer.setEmail("demo@example.com");
            customer.setPhone("13800138000");
            customer.setRole("CUSTOMER");
            userDao.insert(customer);
            log.info("已创建测试账号：demo/123456");
        }
    }

    private void seedCategories() {
        insertCategory("家居器物", "home", 1);
        insertCategory("数码周边", "digital", 2);
        insertCategory("文具纸品", "stationery", 3);
        insertCategory("服饰配件", "apparel", 4);
        insertCategory("厨房食器", "kitchen", 5);
        insertCategory("户外出行", "outdoor", 6);
    }

    private void insertCategory(String name, String slug, int sort) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setSortOrder(sort);
        categoryDao.insert(c);
    }

    private void seedProducts() {
        List<Category> categories = categoryDao.findAll();
        long home = idOf(categories, "home");
        long digital = idOf(categories, "digital");
        long stationery = idOf(categories, "stationery");
        long apparel = idOf(categories, "apparel");
        long kitchen = idOf(categories, "kitchen");
        long outdoor = idOf(categories, "outdoor");

        insertProduct(home, "折光 · 玻璃冷水壶",
                "耐热高硼硅玻璃，壶身一道折光",
                "壶身由高硼硅玻璃手工吹制，壶壁上一道浅浅的折光，倒水时会在桌面投下细碎的光斑。容量 1.2L，可承受 -20℃ 至 120℃ 温差，冷泡茶、柠檬水都合适。",
                "129.00", "169.00", 36, "新品", "/images/products/carafe.jpg");

        insertProduct(home, "山影 · 粗陶茶具六件套",
                "一壶四杯一公道，手作粗陶",
                "取山峦起伏之意，釉色在窑变中自然晕开，每一套的纹理都不完全相同。包含茶壶、公道杯与四只品茗杯，适合两三人对坐慢饮。",
                "268.00", "328.00", 18, "热销", "/images/products/teaset.jpg");

        insertProduct(home, "静默 · 雪松香薰蜡烛",
                "雪松与佛手柑，燃烧约 40 小时",
                "大豆蜡基底，加入雪松、佛手柑与一点岩兰草。点燃后气味干净克制，适合阅读或独处时使用。玻璃杯身可洗净后作笔筒。",
                "89.00", null, 60, null, "/images/products/candle.jpg");

        insertProduct(home, "秩序 · 胡桃木收纳盘",
                "把钥匙、手表和耳机放回原处",
                "整块胡桃木铣削成型，底部植绒防滑。三个深浅不同的凹槽，分别放钥匙、手表与零钱，玄关因此清爽一些。",
                "159.00", null, 42, null, "/images/products/tray.jpg");

        insertProduct(home, "微光 · 床头阅读灯",
                "三档暖光，触摸调光",
                "灯罩为磨砂亚克力，光线柔和不刺眼；底座内置 4000mAh 电池，充满后可持续使用约 20 小时。三档色温，长按无级调光。",
                "229.00", "269.00", 9, "新品", "/images/products/lamp.jpg");

        insertProduct(digital, "轻屿 · 便携蓝牙音箱",
                "手掌大小，续航 18 小时",
                "铝合金一体外壳，织物网罩。双单元立体声，低频有弹性而不轰头。IPX5 防水，浴室、阳台、露营都能带上。",
                "399.00", "459.00", 24, "新品", "/images/products/speaker.jpg");

        insertProduct(digital, "墨点 · 磁吸无线充电座",
                "15W 快充，可折叠支架",
                "铝合金支架可折叠成 15° 与 60° 两个角度，横放竖放都稳。支持 15W 磁吸快充，夜间充电时指示灯会自动熄灭。",
                "159.00", null, 41, null, "/images/products/charger.jpg");

        insertProduct(digital, "回声 · 开放式蓝牙耳机",
                "不入耳，听得到环境音",
                "耳挂式设计，长时间佩戴耳道不闷。定向传声，通勤时仍能听到报站声。单次续航 8 小时，充电盒可再充 3 次。",
                "299.00", null, 33, null, "/images/products/earphones.jpg");

        insertProduct(stationery, "素页 · 布面笔记本",
                "100g 米白纸，180° 平摊",
                "布面精装，书脊可以完全摊平。内页为 100g 米白道林纸，钢笔书写不洇墨。共 160 页，横线间距 7mm。",
                "45.00", "88.00", 88, "热销", "/images/products/notebook.jpg");

        insertProduct(stationery, "晨间 · 黄铜书签",
                "越用越亮的黄铜小物",
                "0.8mm 黄铜薄片，激光切割成细长条形，边缘手工打磨。使用久了会自然氧化，再擦亮，留下自己的使用痕迹。",
                "29.00", null, 120, null, "/images/products/bookmark.jpg");

        insertProduct(stationery, "纸间 · 活页手账本",
                "可替换内芯，六孔金属夹",
                "金属六孔夹配合可替换内芯，写完只需换纸。附赠月计划、方格、空白三种内芯，自由组合。",
                "59.00", null, 64, null, "/images/products/journal.jpg");

        insertProduct(apparel, "雾灰 · 亚麻围巾",
                "水洗亚麻，越洗越软",
                "选用 100% 亚麻，经过三次水洗，初上手就有旧物的柔软。宽度 70cm，可绕两圈，也可当披肩。",
                "189.00", null, 27, null, "/images/products/scarf.jpg");

        insertProduct(apparel, "本白 · 棉质托特包",
                "12 安帆布，可装下 14 寸电脑",
                "12 安重磅帆布，包口内嵌磁扣，内侧两个小口袋。肩带加宽，装满书也不硌肩。",
                "109.00", null, 51, null, "/images/products/tote.jpg");

        insertProduct(kitchen, "粗陶 · 手冲咖啡杯",
                "杯口微撇，聚香",
                "杯壁略厚，握在手里有分量；杯口微微外撇，香气更容易聚拢。内壁施透明釉，外壁保留粗陶颗粒感。",
                "68.00", null, 76, null, "/images/products/cup.jpg");

        insertProduct(kitchen, "榉木 · 整木砧板",
                "整木无拼接，两面可用",
                "整块榉木加工，无胶水拼接。一面开导水槽切水果，一面平整切面包。使用后擦干立放即可。",
                "119.00", null, 22, null, "/images/products/board.jpg");

        insertProduct(outdoor, "行者 · 真空保温杯",
                "316 不锈钢，保温 12 小时",
                "316 食品级不锈钢内胆，抽真空双层结构，热水 12 小时后仍有 55℃。杯盖可拆洗，杯身哑光喷涂不易留指纹。",
                "99.00", null, 45, null, "/images/products/bottle.jpg");

        insertProduct(outdoor, "野径 · 轻量折叠椅",
                "1.9kg，承重 120kg",
                "铝合金骨架，600D 牛津布座面，收起来只有一把雨伞大小。适合露营、野餐，也适合放在阳台。",
                "219.00", "259.00", 12, "新品", "/images/products/chair.jpg");
    }

    private void insertProduct(long categoryId, String name, String subtitle, String description,
                               String price, String originalPrice, int stock, String badge, String imageUrl) {
        Product p = new Product();
        p.setCategoryId(categoryId);
        p.setName(name);
        p.setSubtitle(subtitle);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setOriginalPrice(originalPrice == null ? null : new BigDecimal(originalPrice));
        p.setStock(stock);
        p.setSales(0);
        p.setBadge(badge);
        p.setImageUrl(imageUrl);
        p.setStatus(com.jingnan.common.ProductStatus.ON_SALE);
        productDao.insert(p);
    }

    private static long idOf(List<Category> categories, String slug) {
        return categories.stream().filter(c -> slug.equals(c.getSlug())).findFirst()
                .map(Category::getId).orElseThrow();
    }

    /**
     * 历史订单（演示数据）：覆盖已完成 / 已发货 / 待发货 / 待付款 / 已取消，
     * 让经营概览与销售报表在首次运行时就有内容可看。
     */
    private void seedDemoOrders() {
        User customer = userDao.findByUsername("demo").orElse(null);
        if (customer == null) {
            return;
        }
        List<Product> products = productDao.findAllForAdmin(null);
        if (products.size() < 15) {
            return;
        }
        products.sort(Comparator.comparing(Product::getId));
        LocalDateTime now = LocalDateTime.now();

        createDemoOrder(customer, products, now.minusDays(13), OrderStatus.COMPLETED, "顺丰速运 SF1234567890",
                new int[]{0, 8}, new int[]{1, 2});
        createDemoOrder(customer, products, now.minusDays(11), OrderStatus.COMPLETED, "中通快递 7812345678",
                new int[]{1}, new int[]{1});
        createDemoOrder(customer, products, now.minusDays(9), OrderStatus.COMPLETED, "顺丰速运 SF2234567890",
                new int[]{5, 6}, new int[]{1, 1});
        createDemoOrder(customer, products, now.minusDays(6), OrderStatus.COMPLETED, "圆通速递 YT99887766",
                new int[]{13, 14}, new int[]{2, 1});
        createDemoOrder(customer, products, now.minusDays(4), OrderStatus.COMPLETED, "顺丰速运 SF3234567890",
                new int[]{11, 12}, new int[]{1, 1});
        createDemoOrder(customer, products, now.minusDays(2), OrderStatus.SHIPPED, "京东物流 JD55667788",
                new int[]{16, 15}, new int[]{1, 2});
        createDemoOrder(customer, products, now.minusDays(1), OrderStatus.PAID, null,
                new int[]{7}, new int[]{1});
        createDemoOrder(customer, products, now.minusHours(3), OrderStatus.PENDING_PAYMENT, null,
                new int[]{2, 9}, new int[]{2, 1});
        createDemoOrder(customer, products, now.minusDays(3), OrderStatus.CANCELLED, null,
                new int[]{4}, new int[]{1});

        seedBrowseLogs(customer, products, now);
    }

    /** 演示用的浏览记录：覆盖近期浏览过的商品，时间从两周前到两小时前 */
    private void seedBrowseLogs(User customer, List<Product> products, LocalDateTime now) {
        int[] browsed = {0, 1, 2, 5, 7, 8, 11, 13, 15, 16};
        LocalDateTime[] times = {
                now.minusDays(14), now.minusDays(12), now.minusDays(10), now.minusDays(8), now.minusDays(7),
                now.minusDays(5), now.minusDays(3), now.minusDays(2), now.minusDays(1), now.minusHours(2)
        };
        for (int i = 0; i < browsed.length; i++) {
            if (browsed[i] >= products.size()) {
                continue;   // 旧库商品较少时跳过
            }
            insertLog(customer.getId(), CustomerLog.TYPE_BROWSE, products.get(browsed[i]).getId(), null,
                    "浏览商品详情", times[i]);
        }
    }

    /** 旧库升级：订单已存在但还没有日志时，为演示客户补齐浏览与购买日志 */
    private void seedLogsForExistingOrders() {
        User customer = userDao.findByUsername("demo").orElse(null);
        if (customer == null) {
            return;
        }
        List<Product> products = productDao.findAllForAdmin(null);
        products.sort(Comparator.comparing(Product::getId));
        seedBrowseLogs(customer, products, LocalDateTime.now());

        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT o.id AS order_id, o.paid_at AS paid_at, COALESCE(SUM(oi.quantity), 0) AS qty "
                        + "FROM orders o LEFT JOIN order_items oi ON oi.order_id = o.id "
                        + "WHERE o.user_id = ? AND o.status IN ('PAID','SHIPPED','COMPLETED') "
                        + "GROUP BY o.id, o.paid_at ORDER BY o.id", customer.getId());
        for (Map<String, Object> row : rows) {
            long orderId = ((Number) row.get("order_id")).longValue();
            int quantity = ((Number) row.get("qty")).intValue();
            insertLog(customer.getId(), CustomerLog.TYPE_PURCHASE, null, orderId,
                    "支付成功，共 " + quantity + " 件商品", toLocalDateTime(row.get("paid_at")));
        }
        log.info("已为演示客户补充浏览日志与 {} 条购买日志", rows.size());
    }

    /** 驱动可能把 DATETIME 返回为 Timestamp 或 LocalDateTime，这里统一转换 */
    private LocalDateTime toLocalDateTime(Object value) {
        if (value instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        return LocalDateTime.now();
    }

    private void insertLog(long userId, String type, Long productId, Long orderId, String detail,
                           LocalDateTime createdAt) {
        CustomerLog log = new CustomerLog();
        log.setUserId(userId);
        log.setType(type);
        log.setProductId(productId);
        log.setOrderId(orderId);
        log.setDetail(detail);
        log.setCreatedAt(createdAt);
        customerLogDao.insert(log);
    }

    private void createDemoOrder(User user, List<Product> all, LocalDateTime createdAt, OrderStatus status,
                                 String trackingNo, int[] productIndexes, int[] quantities) {
        BigDecimal total = BigDecimal.ZERO;
        Order order = new Order();
        order.setOrderNo("JN" + createdAt.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", createdAt.getDayOfMonth()));
        order.setUserId(user.getId());
        order.setStatus(status);
        order.setReceiverName(user.getNickname());
        order.setReceiverPhone(user.getPhone());
        order.setReceiverAddress("广东省广州市天河区五山路 88 号 3 栋 502 室");
        order.setTrackingNo(trackingNo);
        order.setCreatedAt(createdAt);
        if (status != OrderStatus.PENDING_PAYMENT && status != OrderStatus.CANCELLED) {
            order.setPaidAt(createdAt.plusMinutes(3));
        }
        if (status == OrderStatus.SHIPPED || status == OrderStatus.COMPLETED) {
            order.setShippedAt(createdAt.plusHours(20));
        }
        if (status == OrderStatus.COMPLETED) {
            order.setCompletedAt(createdAt.plusDays(3));
        }
        if (status == OrderStatus.CANCELLED) {
            order.setCancelledAt(createdAt.plusHours(2));
        }

        // 与真实下单流程一致：创建订单即预占库存，已取消的订单相当于库存已回补
        boolean reserve = status != OrderStatus.CANCELLED;
        // 只有已付款的订单才写购买日志
        boolean paid = status != OrderStatus.PENDING_PAYMENT && status != OrderStatus.CANCELLED;
        for (int i = 0; i < productIndexes.length; i++) {
            Product p = all.get(productIndexes[i]);
            OrderItem item = new OrderItem();
            item.setProductId(p.getId());
            item.setProductName(p.getName());
            item.setProductImage(p.getImageUrl());
            item.setPrice(p.getPrice());
            item.setQuantity(quantities[i]);
            item.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(quantities[i])));
            total = total.add(item.getSubtotal());
            order.getItems().add(item);
            if (reserve) {
                productDao.decreaseStock(p.getId(), quantities[i]);
            }
        }
        order.setTotalAmount(total);
        long orderId = orderDao.insert(order);
        for (OrderItem item : order.getItems()) {
            item.setOrderId(orderId);
            orderDao.insertItem(item);
        }
        if (paid) {
            insertLog(user.getId(), CustomerLog.TYPE_PURCHASE, null, orderId,
                    "支付成功，共 " + order.getTotalQuantity() + " 件商品", order.getPaidAt());
        }
    }
}

